package com.dtrLogistic.service.notificationservice;

import com.dtrLogistic.entity.NotificationPreference;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.notification.NotificationChannel;
import com.dtrLogistic.repository.NotificationPreferenceRepository;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.exception.ResourceNotFoundException;
import com.dtrLogistic.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationPreferenceService {

    private final NotificationPreferenceRepository notificationPreferenceRepository;
    private final UserRepository userRepository;

    @Transactional
    public NotificationPreference getOrCreatePreferences(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return notificationPreferenceRepository.findByUser(user)
                .orElseGet(() -> createDefaultPreferences(user));
    }

    @Transactional
    public NotificationPreference updatePreferredChannel(
            String email,
            NotificationChannel channel) {

        if (channel == null) {
            throw new BusinessException(
                    "Notification channel is required");
        }

        if (channel == NotificationChannel.IN_APP) {
            throw new BusinessException(
                    "In-App notifications cannot be disabled or selected as an external channel");
        }

        if (channel != NotificationChannel.EMAIL
                && channel != NotificationChannel.SMS
                && channel != NotificationChannel.WHATSAPP) {

            throw new BusinessException(
                    "Invalid notification channel");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        NotificationPreference preference =
                notificationPreferenceRepository.findByUser(user)
                        .orElseGet(() -> createDefaultPreferences(user));

        preference.setPreferredExternalChannel(channel);

        return notificationPreferenceRepository.save(preference);
    }

    private NotificationPreference createDefaultPreferences(User user) {

        NotificationPreference preference =
                NotificationPreference.builder()
                        .user(user)
                        .preferredExternalChannel(
                                NotificationChannel.EMAIL)
                        .build();

        return notificationPreferenceRepository.save(preference);
    }
}
