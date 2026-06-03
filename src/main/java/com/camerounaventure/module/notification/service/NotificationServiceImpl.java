package com.camerounaventure.module.notification.service;

import com.camerounaventure.module.booking.entity.Booking;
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

    @Override
    public void notifyBookingCreated(Booking booking) {
        log.info("[NOTIFICATION] Réservation créée : {} pour {}",
                booking.getBookingReference(), booking.getUser().getEmail());
    }

    @Override
    public void notifyBookingCancelled(Booking booking) {
        log.info("[NOTIFICATION] Réservation annulée : {}", booking.getBookingReference());
    }

    @Override
    public void notifyBookingExpired(Booking booking) {
        log.info("[NOTIFICATION] Réservation expirée : {}", booking.getBookingReference());
    }

    @Override
    public void notifyBookingStatusChanged(Booking booking) {
        log.info("[NOTIFICATION] Statut réservation {} → {}",
                booking.getBookingReference(), booking.getStatus());
    }
}
