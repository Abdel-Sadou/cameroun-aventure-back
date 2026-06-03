package com.camerounaventure.module.departure.dto.request;

import com.camerounaventure.shared.enums.Season;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class DepartureDateCreateRequest {

    @NotNull(message = "La date de départ est obligatoire")
    private LocalDate departureDate;

    private LocalDate returnDate;
    private LocalDate registrationDeadline;

    @Min(value = 1, message = "Le minimum de participants doit être positif")
    private int minParticipants;

    @Min(value = 1, message = "Le maximum de participants doit être positif")
    private int maxParticipants;

    private BigDecimal priceOverride;

    private Season season = Season.NORMAL;

    @NotBlank(message = "L'identifiant du circuit est obligatoire")
    private String circuitId;
}
