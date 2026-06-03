package com.camerounaventure.module.departure.controller;

import com.camerounaventure.module.departure.dto.request.AssignGuideRequest;
import com.camerounaventure.module.departure.dto.request.DepartureDateCreateRequest;
import com.camerounaventure.module.departure.dto.response.DepartureDateResponse;
import com.camerounaventure.module.departure.service.DepartureDateService;
import com.camerounaventure.shared.enums.DepartureDateStatus;
import com.camerounaventure.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Dates de départ", description = "Gestion des dates de départ des circuits")
public class DepartureDateController {

    private final DepartureDateService departureDateService;

    @GetMapping("/api/v1/circuits/{circuitId}/departures")
    @Operation(summary = "Dates de départ disponibles pour un circuit (public)")
    public ResponseEntity<ApiResponse<List<DepartureDateResponse>>> getAvailable(
            @PathVariable String circuitId) {
        return ResponseEntity.ok(ApiResponse.success(departureDateService.getAvailable(circuitId)));
    }

    @PostMapping("/api/v1/admin/departures")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Créer une date de départ (MANAGER+)")
    public ResponseEntity<ApiResponse<DepartureDateResponse>> create(
            @Valid @RequestBody DepartureDateCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Date de départ créée", departureDateService.create(request)));
    }

    @PutMapping("/api/v1/admin/departures/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Modifier une date de départ (MANAGER+)")
    public ResponseEntity<ApiResponse<DepartureDateResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody DepartureDateCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Date mise à jour", departureDateService.update(id, request)));
    }

    @PutMapping("/api/v1/admin/departures/{id}/guide")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Assigner un guide (MANAGER+) — vérifie la règle G1")
    public ResponseEntity<ApiResponse<DepartureDateResponse>> assignGuide(
            @PathVariable String id,
            @Valid @RequestBody AssignGuideRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Guide assigné", departureDateService.assignGuide(id, request)));
    }

    @PutMapping("/api/v1/admin/departures/{id}/status")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Changer le statut d'une date de départ (MANAGER+)")
    public ResponseEntity<ApiResponse<DepartureDateResponse>> updateStatus(
            @PathVariable String id,
            @RequestParam DepartureDateStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Statut mis à jour", departureDateService.updateStatus(id, status)));
    }
}
