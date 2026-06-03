package com.camerounaventure.module.booking.dto.request;

import com.camerounaventure.shared.enums.BookingOption;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BookingCreateRequest {

    @NotBlank(message = "L'identifiant de la date de départ est obligatoire")
    private String departureDateId;

    @NotEmpty(message = "La liste des participants est obligatoire")
    @Size(min = 1, message = "Au moins un participant est requis")
    @Valid
    private List<ParticipantRequest> participants;

    private List<BookingOption> options;
    private String promoCode;
    private String specialRequests;
}
