package com.camerounaventure.module.booking.dto.request;

import com.camerounaventure.shared.enums.RoomPreference;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ParticipantRequest {

    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    private String lastName;

    private String email;
    private String phone;
    private String nationality;
    private String passportNumber;
    private LocalDate passportExpiry;
    private LocalDate dateOfBirth;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String dietaryRestrictions;
    private String medicalNeeds;
    private RoomPreference roomPreference = RoomPreference.NO_PREFERENCE;
}
