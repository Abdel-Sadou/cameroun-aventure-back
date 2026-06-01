package com.camerounaventure.module.user.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private String phone;
    private String whatsapp;
    private String bio;
    private String profilePhoto;
}
