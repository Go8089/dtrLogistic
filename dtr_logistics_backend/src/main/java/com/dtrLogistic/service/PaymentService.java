package com.dtrLogistic.service;

import com.dtrLogistic.dto.payment.CreatePaymentRequest;
import com.dtrLogistic.dto.payment.PaymentResponse;
import com.dtrLogistic.dto.payment.VerifyPaymentRequest;
import com.dtrLogistic.entity.Booking;
import com.dtrLogistic.entity.BookingStatus;
import com.dtrLogistic.entity.Payment;
import com.dtrLogistic.entity.PaymentMethod;
import com.dtrLogistic.entity.PaymentStatus;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.payment.GatewayOrder;
import com.dtrLogistic.payment.GatewayPayment;
import com.dtrLogistic.payment.PaymentGateway;
import com.dtrLogistic.repository.BookingRepository;
import com.dtrLogistic.repository.PaymentRepository;
import com.dtrLogistic.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dtrLogistic.dto.payment.VerifyPaymentRequest;
import com.dtrLogistic.payment.GatewayPayment;
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PaymentGateway paymentGateway;
    private final ShipmentService shipmentService;
    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            PaymentGateway paymentGateway,
            ShipmentService shipmentService
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.paymentGateway = paymentGateway;
        this.shipmentService = shipmentService;
    }

    @Transactional
    public PaymentResponse createPayment(
            String email,
            Long bookingId,
            CreatePaymentRequest request
    ) {

        User customer = getCustomer(email);

        if (request == null ||
                request.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Payment method is required"
            );
        }

        Booking booking = bookingRepository
                .findByIdAndCustomer(bookingId, customer)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found"
                        ));

        /*
         * Payment is allowed only after booking creation
         * and before it has been paid.
         */
        if (booking.getStatus() == BookingStatus.CONFIRMED) {

        throw new IllegalArgumentException(
                "Booking has already been paid"
        );
    }

        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException(
                    "Booking is not available for payment"
            );
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
        throw new IllegalArgumentException(
                "Cancelled booking cannot be paid"
        );
    }

        if (booking.getAmount() == null ||
                booking.getAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking amount"
            );
        }

        /*
         * Prevent duplicate payment records.
         */
        Optional<Payment> activePayment = findActivePayment(booking);

if (activePayment.isPresent()) {
    throw new IllegalArgumentException(
            "An active payment attempt already exists for this booking"
    );
}

 if (booking.getAmount() == null ||
                booking.getAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking amount"
            );
        }

        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setCustomer(customer);
        payment.setPaymentMethod(
                request.getPaymentMethod()
        );
        payment.setAmount(booking.getAmount());
        payment.setCurrency("INR");

        /*
         * COD does not use the online gateway.
         */
        if (request.getPaymentMethod() == PaymentMethod.COD) {

    payment.setStatus(PaymentStatus.PENDING);

    payment = paymentRepository.save(payment);

    booking.setStatus(BookingStatus.COD_PENDING);
    bookingRepository.save(booking);

    return toResponse(payment);
}

        /*
         * ONLINE PAYMENT
         */

        payment.setStatus(PaymentStatus.CREATED);

        Payment savedPayment =
                paymentRepository.save(payment);

        /*
         * Amount comes ONLY from our database.
         *
         * The frontend never controls this value.
         */
        GatewayOrder gatewayOrder =
                paymentGateway.createOrder(
                        savedPayment.getId(),
                        savedPayment.getAmount(),
                        savedPayment.getCurrency()
                );

        if (gatewayOrder == null ||
                gatewayOrder.getOrderId() == null ||
                gatewayOrder.getOrderId().isBlank()) {

            throw new IllegalStateException(
                    "Payment gateway order creation failed"
            );
        }

        savedPayment.setGatewayOrderId(
                gatewayOrder.getOrderId()
        );

        savedPayment.setStatus(
                PaymentStatus.PENDING
        );

        paymentRepository.save(savedPayment);

        return toResponse(savedPayment);
    }

    private User getCustomer(String email) {

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"
                        ));

        if (user.getRole() == null ||
                !user.getRole().name().equals("CUSTOMER")) {

            throw new IllegalArgumentException(
                    "Only customers can make payments"
            );
        }

        return user;
    }

    private PaymentResponse toResponse(Payment payment) {

        PaymentResponse response =
                new PaymentResponse();

        response.setPaymentId(payment.getId());

        response.setBookingId(
                payment.getBooking().getId()
        );

        response.setAmount(
                payment.getAmount()
        );

        response.setCurrency(
                payment.getCurrency()
        );

        response.setPaymentMethod(
                payment.getPaymentMethod()
        );

        response.setStatus(
                payment.getStatus()
        );

        /*
         * Only the public key is returned.
         */
        if (payment.getPaymentMethod()
                == PaymentMethod.ONLINE) {

            response.setGatewayKeyId(
                    paymentGateway.getPublicKey()
            );

            response.setGatewayOrderId(
                    payment.getGatewayOrderId()
            );
        }

        return response;
    }

@Transactional
public PaymentResponse verifyPayment(
        String email,
        Long paymentId,
        VerifyPaymentRequest request
) {

    User customer = getCustomer(email);

    Payment payment =
            paymentRepository
                    .findByIdAndCustomer(
                            paymentId,
                            customer
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Payment not found"
                            ));

    /*
     * Idempotency.
     */
    if (payment.getStatus() == PaymentStatus.SUCCESS) {
        return toResponse(payment);
    }

    if (payment.getStatus() != PaymentStatus.PENDING) {
        throw new IllegalArgumentException(
                "Payment is not available for verification"
        );
    }

    /*
     * React's order ID must match OUR database.
     */
    if (payment.getGatewayOrderId() == null ||
            !payment.getGatewayOrderId()
                    .equals(request.getGatewayOrderId())) {

        throw new IllegalArgumentException(
                "Invalid gateway order ID"
        );
    }

    /*
     * Verify cryptographic payment signature.
     */
    boolean signatureValid =
            paymentGateway.verifyPayment(
                    payment.getGatewayOrderId(),
                    request.getGatewayPaymentId(),
                    request.getSignature()
            );

    if (!signatureValid) {
        throw new IllegalArgumentException(
                "Payment signature verification failed"
        );
    }

    /*
     * Now ask the gateway for the actual payment.
     */
    GatewayPayment gatewayPayment =
            paymentGateway.fetchPayment(
                    request.getGatewayPaymentId()
            );

    /*
     * Verify gateway payment ID.
     */
    if (!request.getGatewayPaymentId()
            .equals(gatewayPayment.getPaymentId())) {

        throw new IllegalArgumentException(
                "Gateway payment ID mismatch"
        );
    }

    /*
     * Verify gateway order ID.
     */
    if (!payment.getGatewayOrderId()
            .equals(gatewayPayment.getOrderId())) {

        throw new IllegalArgumentException(
                "Gateway order ID mismatch"
        );
    }

    /*
     * Verify amount against OUR database.
     */
    if (payment.getAmount()
            .compareTo(gatewayPayment.getAmount()) != 0) {

        throw new IllegalArgumentException(
                "Payment amount mismatch"
        );
    }

    /*
     * Verify currency.
     */
    if (!payment.getCurrency()
            .equalsIgnoreCase(
                    gatewayPayment.getCurrency()
            )) {

        throw new IllegalArgumentException(
                "Payment currency mismatch"
        );
    }

    /*
     * Verify gateway payment state.
     */
    if (!"captured".equalsIgnoreCase(
            gatewayPayment.getStatus()
    )) {

        throw new IllegalArgumentException(
                "Payment has not been captured"
        );
    }

    return markPaymentSuccessful(
            payment,
            gatewayPayment.getPaymentId()
    );
}   
@Transactional
public void processWebhook(
        String rawPayload,
        String signature
) {

    /*
     * First security boundary:
     * verify the webhook signature before trusting
     * anything inside the payload.
     */
    if (!paymentGateway.verifyWebhookSignature(
            rawPayload,
            signature
    )) {

        throw new IllegalArgumentException(
                "Invalid webhook signature"
        );
    }

    /*
     * Only after signature verification do we parse JSON.
     */
    JSONObject payload;

    try {
        payload = new JSONObject(rawPayload);
    } catch (Exception e) {
        throw new IllegalArgumentException(
                "Invalid webhook payload"
        );
    }

    String event = payload.optString(
            "event",
            ""
    );

    /*
     * We currently care about successful payment events.
     */
    if ("payment.captured".equals(event)) {

        processPaymentCaptured(payload);

        return;
    }

    /*
     * Other events can be handled later:
     *
     * payment.failed
     * refund.created
     * refund.processed
     * refund.failed
     *
     * For events we don't currently need, acknowledge them
     * rather than repeatedly retrying them.
     */
}

private void processPaymentCaptured(
        JSONObject payload
) {

    JSONObject payloadObject =
            payload.optJSONObject("payload");

    if (payloadObject == null) {
        throw new IllegalArgumentException(
                "Webhook payload is missing payload object"
        );
    }

    JSONObject paymentObject =
            payloadObject.optJSONObject("payment");

    if (paymentObject == null) {
        throw new IllegalArgumentException(
                "Webhook payload is missing payment object"
        );
    }

    JSONObject paymentEntity =
            paymentObject.optJSONObject("entity");

    if (paymentEntity == null) {
        throw new IllegalArgumentException(
                "Webhook payload is missing payment entity"
        );
    }

    String gatewayPaymentId =
            paymentEntity.optString(
                    "id",
                    ""
            );

    String gatewayOrderId =
            paymentEntity.optString(
                    "order_id",
                    ""
            );

    long gatewayAmount =
            paymentEntity.optLong(
                    "amount",
                    -1
            );

    String gatewayCurrency =
            paymentEntity.optString(
                    "currency",
                    ""
            );

    if (gatewayPaymentId.isBlank() ||
            gatewayOrderId.isBlank()) {

        throw new IllegalArgumentException(
                "Webhook is missing payment identifiers"
        );
    }

    if (gatewayAmount < 0) {
        throw new IllegalArgumentException(
                "Webhook contains invalid amount"
        );
    }

    if (gatewayCurrency.isBlank()) {
        throw new IllegalArgumentException(
                "Webhook is missing currency"
        );
    }

    /*
     * Find our payment using the gateway ORDER ID.
     */
    Payment payment =
            paymentRepository
                    .findByGatewayOrderId(
                            gatewayOrderId
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Payment order not found"
                            ));

    /*
     * ID verification:
     *
     * The gateway payment must belong to the same
     * gateway order that we created.
     */
    if (payment.getGatewayOrderId() == null ||
            !payment.getGatewayOrderId()
                    .equals(gatewayOrderId)) {

        throw new IllegalArgumentException(
                "Gateway order ID mismatch"
        );
    }

    /*
     * Currency verification.
     */
    if (!payment.getCurrency()
            .equalsIgnoreCase(gatewayCurrency)) {

        throw new IllegalArgumentException(
                "Payment currency mismatch"
        );
    }

    /*
     * Amount verification.
     *
     * Our DB amount is rupees.
     * Gateway amount is paise.
     */
    long expectedAmount =
            payment.getAmount()
                    .movePointRight(2)
                    .longValueExact();

    if (gatewayAmount != expectedAmount) {

        throw new IllegalArgumentException(
                "Payment amount mismatch"
        );
    }

    /*
     * Idempotency:
     *
     * If we've already processed this payment,
     * do nothing.
     */
    if (payment.getStatus() == PaymentStatus.SUCCESS) {

        if (payment.getGatewayPaymentId() != null &&
                payment.getGatewayPaymentId()
                        .equals(gatewayPaymentId)) {

            return;
        }

        throw new IllegalArgumentException(
                "Payment already completed with another payment ID"
        );
    }

    /*
     * Duplicate gateway payment ID.
     */
    Payment existingPayment =
            paymentRepository
                    .findByGatewayPaymentId(
                            gatewayPaymentId
                    )
                    .orElse(null);

    if (existingPayment != null &&
            !existingPayment.getId()
                    .equals(payment.getId())) {

        throw new IllegalArgumentException(
                "Gateway payment already processed"
        );
    }

    /*
     * Only PENDING payments can transition to SUCCESS.
     */
    if (payment.getStatus() != PaymentStatus.PENDING) {

        throw new IllegalArgumentException(
                "Payment is not in a payable state"
        );
    }

    Booking booking = payment.getBooking();

    if (booking.getStatus() !=
            BookingStatus.PENDING_PAYMENT) {

        throw new IllegalArgumentException(
                "Booking is not awaiting payment"
        );
    }

    /*
     * Store only safe gateway identifiers.
     */
    payment.setGatewayPaymentId(
            gatewayPaymentId
    );

    payment.setStatus(
            PaymentStatus.SUCCESS
    );

    payment.setPaidAt(
            LocalDateTime.now()
    );

    paymentRepository.save(payment);

    /*
     * Payment verified successfully.
     */
    booking.setStatus(
            BookingStatus.CONFIRMED
    );

    bookingRepository.save(booking);
}
@Transactional
protected PaymentResponse markPaymentSuccessful(
        Payment payment,
        String gatewayPaymentId
) {

    /*
     * Idempotency protection.
     */
    if (payment.getStatus() == PaymentStatus.SUCCESS) {
        return toResponse(payment);
    }

    Booking booking = payment.getBooking();

    if (booking.getStatus() !=
            BookingStatus.PENDING_PAYMENT) {

        throw new IllegalArgumentException(
                "Booking is not awaiting payment"
        );
    }

    /*
     * Make sure this payment doesn't already belong
     * to another Payment record.
     */
    Payment existingPayment =
            paymentRepository
                    .findByGatewayPaymentId(
                            gatewayPaymentId
                    )
                    .orElse(null);

    if (existingPayment != null &&
            !existingPayment.getId()
                    .equals(payment.getId())) {

        throw new IllegalArgumentException(
                "Gateway payment has already been processed"
        );
    }

    payment.setGatewayPaymentId(
            gatewayPaymentId
    );

    payment.setStatus(
            PaymentStatus.SUCCESS
    );

    payment.setPaidAt(
            LocalDateTime.now()
    );

    paymentRepository.save(payment);

    booking.setStatus(BookingStatus.CONFIRMED);

    bookingRepository.save(booking);
    shipmentService.createForConfirmedBooking(booking.getId());

    return toResponse(payment);
}


private void processPaymentFailed(JSONObject payloadJson) {

    JSONObject paymentEntity =
            payloadJson
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

    String gatewayPaymentId = paymentEntity.getString("id");
    String gatewayOrderId = paymentEntity.optString("order_id", null);
    String currency = paymentEntity.optString("currency", null);

    long amountInPaise = paymentEntity.getLong("amount");
    BigDecimal gatewayAmount =
            BigDecimal.valueOf(amountInPaise)
                    .movePointLeft(2)
                    .setScale(2);

    String gatewayStatus = paymentEntity.optString("status", null);

    if (gatewayOrderId == null || gatewayOrderId.isBlank()) {
        throw new IllegalArgumentException("Missing gateway order ID");
    }

    Payment payment = paymentRepository
            .findByGatewayOrderId(gatewayOrderId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Payment not found"));

    // Prevent a failed webhook from changing an already successful payment.
    if (payment.getStatus() == PaymentStatus.SUCCESS) {
        return;
    }

    // Gateway order must belong to this payment.
    if (!gatewayOrderId.equals(payment.getGatewayOrderId())) {
        throw new IllegalArgumentException("Gateway order mismatch");
    }

    // Verify amount.
    if (gatewayAmount.compareTo(payment.getAmount()) != 0) {
        throw new IllegalArgumentException("Payment amount mismatch");
    }

    // Verify currency.
    if (!payment.getCurrency().equalsIgnoreCase(currency)) {
        throw new IllegalArgumentException("Payment currency mismatch");
    }

    // A failed payment must actually be reported as failed.
    if (!"failed".equalsIgnoreCase(gatewayStatus)) {
        return;
    }

    // Duplicate failed webhook is harmless.
    if (payment.getStatus() == PaymentStatus.FAILED) {
        return;
    }

    // Only pending payment can transition to FAILED.
    if (payment.getStatus() != PaymentStatus.PENDING) {
        return;
    }

    payment.setGatewayPaymentId(gatewayPaymentId);
    payment.setStatus(PaymentStatus.FAILED);

    paymentRepository.save(payment);

    // IMPORTANT:
    // Booking remains PENDING_PAYMENT.
    // Customer can create a new payment attempt according
    // to the retry policy we implement next.
}

private Optional<Payment> findActivePayment(Booking booking) {

    return paymentRepository
            .findByBookingOrderByCreatedAtDesc(booking)
            .stream()
            .filter(payment ->
                    payment.getStatus() == PaymentStatus.CREATED
                            || payment.getStatus() == PaymentStatus.PENDING)
            .findFirst();
}

public List<PaymentResponse> getPaymentHistory(String email) {

    User customer = getCustomer(email);

    return paymentRepository
            .findByCustomerOrderByCreatedAtDesc(customer)
            .stream()
            .map(this::toResponse)
            .toList();
}

}