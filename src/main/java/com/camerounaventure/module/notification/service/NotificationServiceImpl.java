package com.camerounaventure.module.notification.service;

import com.camerounaventure.module.user.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    @Override
    public void sendEmailVerification(User user, String token) {
        log.info("[NOTIFICATION] Vérification email pour {} — token: {}", user.getEmail(), token);
    }

    @Override
    public void sendPasswordResetEmail(User user, String token) {
        log.info("[NOTIFICATION] Réinitialisation mot de passe pour {} — token: {}", user.getEmail(), token);
    }
}
