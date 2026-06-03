package com.camerounaventure.module.booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelBookingRequest {

    @NotBlank(message = "La raison d'annulation est obligatoire")
    private String reason;
}
