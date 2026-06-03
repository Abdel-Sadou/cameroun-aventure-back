package com.camerounaventure.module.booking.dto.response;

import com.camerounaventure.shared.enums.BookingStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BookingSummaryResponse {
    private String id;
    private String bookingReference;
    private BookingStatus status;
    private BigDecimal totalPrice;
    private BigDecimal depositAmount;
    private String circuitTitle;
    private LocalDate departureDate;
    private int participantsCount;
    private LocalDateTime createdAt;
}
