package com.camerounaventure.module.departure.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignGuideRequest {

    @NotBlank(message = "L'identifiant du guide est obligatoire")
    private String guideId;
}
