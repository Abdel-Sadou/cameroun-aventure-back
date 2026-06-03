package com.camerounaventure.module.notification.service;

import com.camerounaventure.module.booking.entity.Booking;
import com.camerounaventure.module.user.entity.User;

public interface NotificationService {
    void sendEmailVerification(User user, String token);
    void sendPasswordResetEmail(User user, String token);
    void notifyBookingCreated(Booking booking);
    void notifyBookingCancelled(Booking booking);
    void notifyBookingExpired(Booking booking);
    void notifyBookingStatusChanged(Booking booking);
}
