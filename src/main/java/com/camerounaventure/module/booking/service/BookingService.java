package com.camerounaventure.module.booking.service;

import com.camerounaventure.module.booking.dto.request.BookingCreateRequest;
import com.camerounaventure.module.booking.dto.request.CancelBookingRequest;
import com.camerounaventure.module.booking.dto.request.UpdateBookingStatusRequest;
import com.camerounaventure.module.booking.dto.response.BookingResponse;
import com.camerounaventure.module.booking.dto.response.BookingSummaryResponse;
import com.camerounaventure.module.participant.dto.response.ParticipantResponse;
import com.camerounaventure.shared.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookingService {
    BookingResponse create(BookingCreateRequest request, String userId);
    Page<BookingSummaryResponse> getMyBookings(String userId, Pageable pageable);
    BookingResponse getByReference(String reference, String userId, boolean isAdmin);
    Page<BookingSummaryResponse> getAllBookings(Pageable pageable, BookingStatus status);
    void cancel(String bookingId, CancelBookingRequest request, String userId, boolean isAdmin);
    BookingResponse updateStatus(String id, UpdateBookingStatusRequest request);
    List<ParticipantResponse> getParticipants(String bookingId);
}
