package com.dtrLogistic.controller;

import com.dtrLogistic.entity.NotificationPreference;
import com.dtrLogistic.notification.NotificationChannel;
import com.dtrLogistic.service.notificationservice.NotificationPreferenceService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications/preferences")
@RequiredArgsConstructor
public class NotificationPreferenceController {

    private final NotificationPreferenceService notificationPreferenceService;

    @GetMapping
    public ResponseEntity<NotificationPreference> getPreferences(
            Authentication authentication) {

        NotificationPreference preference =
                notificationPreferenceService.getOrCreatePreferences(
                        authentication.getName()
                );

        return ResponseEntity.ok(preference);
    }

    @PutMapping("/channel")
    public ResponseEntity<NotificationPreference> updatePreferredChannel(
            @RequestParam NotificationChannel channel,
            Authentication authentication) {

        NotificationPreference preference =
                notificationPreferenceService.updatePreferredChannel(
                        authentication.getName(),
                        channel
                );

        return ResponseEntity.ok(preference);
    }
}