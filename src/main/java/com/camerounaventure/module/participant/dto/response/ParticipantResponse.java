package com.camerounaventure.module.participant.dto.response;

import com.camerounaventure.shared.enums.RoomPreference;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ParticipantResponse {
    private String id;
    private String firstName;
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
    private RoomPreference roomPreference;
}
