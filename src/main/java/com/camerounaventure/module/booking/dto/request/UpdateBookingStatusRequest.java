package com.camerounaventure.module.booking.dto.request;

import com.camerounaventure.shared.enums.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBookingStatusRequest {

    @NotNull(message = "Le statut est obligatoire")
    private BookingStatus status;

    private String internalNotes;
}
