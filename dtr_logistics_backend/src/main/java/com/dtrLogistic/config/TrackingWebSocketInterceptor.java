package com.dtrLogistic.config;

import com.dtrLogistic.entity.Shipment;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.ShipmentRepository;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class TrackingWebSocketInterceptor implements ChannelInterceptor {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;

    public TrackingWebSocketInterceptor(
            ShipmentRepository shipmentRepository,
            UserRepository userRepository) {
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(message);

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {

            String destination = accessor.getDestination();

            if (destination != null
                    && destination.startsWith("/topic/tracking/")) {

                String shipmentIdText =
                        destination.substring("/topic/tracking/".length());

                Long shipmentId;

                try {
                    shipmentId = Long.parseLong(shipmentIdText);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Invalid shipment ID");
                }

                Authentication authentication =
                        (Authentication) accessor.getUser();

                if (authentication == null) {
                    throw new IllegalArgumentException(
                            "Authentication required");
                }

                User customer = userRepository
                        .findByEmailIgnoreCase(authentication.getName())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User not found"));

                Shipment shipment = shipmentRepository
                        .findByIdAndBookingCustomerEmail(
                                shipmentId,
                                customer.getEmail())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "You cannot access this shipment"));
            }
        }

        return message;
    }
}