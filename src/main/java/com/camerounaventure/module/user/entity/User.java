package com.camerounaventure.module.user.entity;

import com.camerounaventure.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User extends BaseEntity {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String phone;
    private String whatsapp;
    private String profilePhoto;
    private String bio;
    private String languages;
    private String specialties;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    private boolean enabled = true;
    private boolean emailVerified = false;
    private String emailVerificationToken;
    private String resetPasswordToken;
    private LocalDateTime resetPasswordTokenExpiry;
    private int failedLoginAttempts = 0;
    private LocalDateTime lockedUntil;
}
