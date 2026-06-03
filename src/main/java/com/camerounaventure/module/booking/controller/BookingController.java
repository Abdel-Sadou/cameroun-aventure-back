package com.camerounaventure.module.booking.controller;

import com.camerounaventure.module.booking.dto.request.BookingCreateRequest;
import com.camerounaventure.module.booking.dto.request.CancelBookingRequest;
import com.camerounaventure.module.booking.dto.request.UpdateBookingStatusRequest;
import com.camerounaventure.module.booking.dto.response.BookingResponse;
import com.camerounaventure.module.booking.dto.response.BookingSummaryResponse;
import com.camerounaventure.module.booking.service.BookingService;
import com.camerounaventure.module.participant.dto.response.ParticipantResponse;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.shared.enums.BookingStatus;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Réservations", description = "Gestion des réservations de circuits")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/api/v1/bookings")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Créer une réservation (CLIENT)")
    public ResponseEntity<ApiResponse<BookingResponse>> create(
            @Valid @RequestBody BookingCreateRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Réservation créée",
                        bookingService.create(request, user.getId())));
    }

    @GetMapping("/api/v1/bookings/my")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Mes réservations (CLIENT)")
    public ResponseEntity<ApiResponse<PageResponse<BookingSummaryResponse>>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                PageResponse.of(bookingService.getMyBookings(user.getId(),
                        PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @GetMapping("/api/v1/bookings/{reference}")
    @PreAuthorize("hasRole('CLIENT') or hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Détail d'une réservation (CLIENT propriétaire ou MANAGER+)")
    public ResponseEntity<ApiResponse<BookingResponse>> getByReference(
            @PathVariable String reference,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                bookingService.getByReference(reference, user.getId(), isManagerOrAdmin(user))));
    }

    @DeleteMapping("/api/v1/bookings/{id}/cancel")
    @PreAuthorize("hasRole('CLIENT') or hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Annuler une réservation (CLIENT propriétaire ou MANAGER+)")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable String id,
            @Valid @RequestBody CancelBookingRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        bookingService.cancel(id, request, user.getId(), isManagerOrAdmin(user));
        return ResponseEntity.ok(ApiResponse.success("Réservation annulée", null));
    }

    @GetMapping("/api/v1/admin/bookings")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Toutes les réservations avec filtre optionnel (MANAGER+)")
    public ResponseEntity<ApiResponse<PageResponse<BookingSummaryResponse>>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) BookingStatus status) {
        return ResponseEntity.ok(ApiResponse.success(
                PageResponse.of(bookingService.getAllBookings(
                        PageRequest.of(page, size, Sort.by("createdAt").descending()), status))));
    }

    @PutMapping("/api/v1/admin/bookings/{id}/status")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Changer le statut d'une réservation (MANAGER+)")
    public ResponseEntity<ApiResponse<BookingResponse>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Statut mis à jour",
                bookingService.updateStatus(id, request)));
    }

    @GetMapping("/api/v1/admin/bookings/{id}/participants")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Liste des participants d'une réservation (MANAGER+)")
    public ResponseEntity<ApiResponse<List<ParticipantResponse>>> getParticipants(
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getParticipants(id)));
    }

    private boolean isManagerOrAdmin(User user) {
        RoleName role = user.getRole().getName();
        return role == RoleName.MANAGER || role == RoleName.SUPER_ADMIN;
    }
}
