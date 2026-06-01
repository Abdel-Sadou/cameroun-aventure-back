package com.camerounaventure.module.user.controller;

import com.camerounaventure.module.user.dto.request.ChangePasswordRequest;
import com.camerounaventure.module.user.dto.request.UpdateProfileRequest;
import com.camerounaventure.module.user.dto.response.UserDetailResponse;
import com.camerounaventure.module.user.service.UserService;
import com.camerounaventure.shared.enums.RoleName;
import com.camerounaventure.shared.response.ApiResponse;
import com.camerounaventure.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Profil et gestion des utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    @Operation(summary = "Voir son profil")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getProfile(((com.camerounaventure.module.user.entity.User) userDetails).getId())));
    }

    @PutMapping("/profile")
    @Operation(summary = "Modifier son profil")
    public ResponseEntity<ApiResponse<UserDetailResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profil mis à jour",
                userService.updateProfile(((com.camerounaventure.module.user.entity.User) userDetails).getId(), request)));
    }

    @PutMapping("/profile/password")
    @Operation(summary = "Changer son mot de passe")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(
                ((com.camerounaventure.module.user.entity.User) userDetails).getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Mot de passe modifié avec succès", null));
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Lister tous les utilisateurs (MANAGER+)")
    public ResponseEntity<ApiResponse<PageResponse<UserDetailResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PageResponse.of(userService.getAllUsers(PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @GetMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Voir un utilisateur (MANAGER+)")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    @PutMapping("/admin/users/{id}/role")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Changer le rôle d'un utilisateur (SUPER_ADMIN)")
    public ResponseEntity<ApiResponse<Void>> changeUserRole(
            @PathVariable String id,
            @RequestParam RoleName role) {
        userService.changeUserRole(id, role);
        return ResponseEntity.ok(ApiResponse.success("Rôle mis à jour", null));
    }

    @PutMapping("/admin/users/{id}/toggle")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Activer/désactiver un utilisateur (SUPER_ADMIN)")
    public ResponseEntity<ApiResponse<UserDetailResponse>> toggleUserEnabled(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(userService.toggleUserEnabled(id)));
    }

    @GetMapping("/admin/guides")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Lister les guides (MANAGER+)")
    public ResponseEntity<ApiResponse<PageResponse<UserDetailResponse>>> getAllGuides(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PageResponse.of(userService.getAllGuides(PageRequest.of(page, size)))));
    }
}
