package com.camerounaventure.module.departure.dto.response;

import com.camerounaventure.shared.enums.DepartureDateStatus;
import com.camerounaventure.shared.enums.Season;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class DepartureDateResponse {
    private String id;
    private LocalDate departureDate;
    private LocalDate returnDate;
    private LocalDate registrationDeadline;
    private int minParticipants;
    private int maxParticipants;
    private int availableSpots;
    private BigDecimal priceOverride;
    private DepartureDateStatus status;
    private Season season;
    private String circuitId;
    private String circuitTitle;
    private String guideId;
    private String guideFirstName;
    private String guideLastName;
    private LocalDateTime createdAt;
}
