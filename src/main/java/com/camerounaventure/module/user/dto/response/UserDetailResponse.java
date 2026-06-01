package com.camerounaventure.module.user.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserDetailResponse extends UserSummaryResponse {
    private String whatsapp;
    private String bio;
    private String languages;
    private String specialties;
    private boolean enabled;
    private boolean emailVerified;
    private LocalDateTime createdAt;
}
