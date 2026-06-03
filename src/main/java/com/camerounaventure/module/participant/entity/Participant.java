package com.camerounaventure.module.participant.entity;

import com.camerounaventure.module.booking.entity.Booking;
import com.camerounaventure.shared.entity.BaseEntity;
import com.camerounaventure.shared.enums.RoomPreference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "participants")
@Getter
@Setter
@NoArgsConstructor
public class Participant extends BaseEntity {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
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

    @Enumerated(EnumType.STRING)
    private RoomPreference roomPreference = RoomPreference.NO_PREFERENCE;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;
}
