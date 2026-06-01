package com.camerounaventure.module.user.service;

import com.camerounaventure.module.user.dto.request.ChangePasswordRequest;
import com.camerounaventure.module.user.dto.request.UpdateProfileRequest;
import com.camerounaventure.module.user.dto.response.UserDetailResponse;
import com.camerounaventure.shared.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserDetailResponse getProfile(String userId);
    UserDetailResponse updateProfile(String userId, UpdateProfileRequest request);
    void changePassword(String userId, ChangePasswordRequest request);
    Page<UserDetailResponse> getAllUsers(Pageable pageable);
    UserDetailResponse getUserById(String id);
    UserDetailResponse toggleUserEnabled(String id);
    void changeUserRole(String id, RoleName newRole);
    Page<UserDetailResponse> getAllGuides(Pageable pageable);
}
