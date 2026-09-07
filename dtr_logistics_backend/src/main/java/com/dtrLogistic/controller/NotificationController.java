package com.dtrLogistic.controller;

import com.dtrLogistic.service.notificationservice.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.dtrLogistic.dto.notification.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            Authentication authentication) {

        long unreadCount =
                notificationService.getUnreadCount(
                        authentication.getName()
                );

        return ResponseEntity.ok(
                Map.of("unreadCount", unreadCount)
        );
    }

    @GetMapping
public ResponseEntity<Page<NotificationResponse>> getNotifications(
        Authentication authentication,
        @PageableDefault(
                size = 20,
                sort = "createdAt",
                direction = Sort.Direction.DESC
        )
        Pageable pageable) {

    return ResponseEntity.ok(
            notificationService.getNotifications(
                    authentication.getName(),
                    pageable
            )
    );
}

@PutMapping("/{notificationId}/read")
public ResponseEntity<Void> markAsRead(
        @PathVariable Long notificationId,
        Authentication authentication) {

    notificationService.markAsRead(
            authentication.getName(),
            notificationId
    );

    return ResponseEntity.noContent().build();
}

@PutMapping("/read-all")
public ResponseEntity<Void> markAllAsRead(
        Authentication authentication) {

    notificationService.markAllAsRead(
            authentication.getName()
    );

    return ResponseEntity.noContent().build();
}
}