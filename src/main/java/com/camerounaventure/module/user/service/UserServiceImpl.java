package com.camerounaventure.module.user.service;

import com.camerounaventure.module.auth.entity.Role;
import com.camerounaventure.module.auth.repository.RoleRepository;
import com.camerounaventure.module.user.dto.request.ChangePasswordRequest;
import com.camerounaventure.module.user.dto.request.UpdateProfileRequest;
import com.camerounaventure.module.user.dto.response.UserDetailResponse;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.module.user.mapper.UserMapper;
import com.camerounaventure.module.user.repository.UserRepository;
import com.camerounaventure.shared.enums.RoleName;
import com.camerounaventure.shared.exception.BusinessException;
import com.camerounaventure.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserDetailResponse getProfile(String userId) {
        return userMapper.toDetailResponse(findUserById(userId));
    }

    @Override
    public UserDetailResponse updateProfile(String userId, UpdateProfileRequest request) {
        User user = findUserById(userId);

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getWhatsapp() != null) user.setWhatsapp(request.getWhatsapp());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getProfilePhoto() != null) user.setProfilePhoto(request.getProfilePhoto());

        return userMapper.toDetailResponse(userRepository.save(user));
    }

    @Override
    public void changePassword(String userId, ChangePasswordRequest request) {
        User user = findUserById(userId);

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("Ancien mot de passe incorrect", 400);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDetailResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(userMapper::toDetailResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetailResponse getUserById(String id) {
        return userMapper.toDetailResponse(findUserById(id));
    }

    @Override
    public UserDetailResponse toggleUserEnabled(String id) {
        User user = findUserById(id);
        user.setEnabled(!user.isEnabled());
        return userMapper.toDetailResponse(userRepository.save(user));
    }

    @Override
    public void changeUserRole(String id, RoleName newRole) {
        User user = findUserById(id);
        Role role = roleRepository.findByName(newRole)
                .orElseThrow(() -> new ResourceNotFoundException("Role", newRole.name()));
        user.setRole(role);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDetailResponse> getAllGuides(Pageable pageable) {
        return userRepository.findAllByRoleName(RoleName.GUIDE, pageable)
                .map(userMapper::toDetailResponse);
    }

    private User findUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
