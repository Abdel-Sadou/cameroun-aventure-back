package com.camerounaventure.module.auth.dto.response;

import com.camerounaventure.module.user.dto.response.UserSummaryResponse;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private UserSummaryResponse user;
}
