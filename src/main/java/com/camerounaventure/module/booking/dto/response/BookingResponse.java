package com.camerounaventure.module.booking.dto.response;

import com.camerounaventure.module.circuit.dto.response.CircuitSummaryResponse;
import com.camerounaventure.module.departure.dto.response.DepartureDateResponse;
import com.camerounaventure.module.participant.dto.response.ParticipantResponse;
import com.camerounaventure.shared.enums.BookingOption;
import com.camerounaventure.shared.enums.BookingStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class BookingResponse {
    private String id;
    private String bookingReference;
    private BookingStatus status;
    private DepartureDateResponse departureDate;
    private CircuitSummaryResponse circuit;
    private List<ParticipantResponse> participants;
    private List<PaymentSummaryResponse> payments;
    private BigDecimal totalPrice;
    private BigDecimal depositAmount;
    private BigDecimal remainingAmount;
    private BigDecimal discountAmount;
    private List<BookingOption> options;
    private String specialRequests;
    private LocalDateTime expiresAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
}
