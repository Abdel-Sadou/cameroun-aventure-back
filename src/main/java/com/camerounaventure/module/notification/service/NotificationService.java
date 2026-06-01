package com.camerounaventure.module.notification.service;

import com.camerounaventure.module.user.entity.User;

public interface NotificationService {
    void sendEmailVerification(User user, String token);
    void sendPasswordResetEmail(User user, String token);
}
