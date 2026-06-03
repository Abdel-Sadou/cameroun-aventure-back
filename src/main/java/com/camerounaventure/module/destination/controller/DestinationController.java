package com.camerounaventure.module.destination.controller;

import com.camerounaventure.module.destination.dto.request.DestinationCreateRequest;
import com.camerounaventure.module.destination.dto.response.DestinationResponse;
import com.camerounaventure.module.destination.dto.response.DestinationSummaryResponse;
import com.camerounaventure.module.destination.service.DestinationService;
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
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Destinations", description = "Gestion des destinations touristiques")
public class DestinationController {

    private final DestinationService destinationService;

    @GetMapping("/api/v1/destinations")
    @Operation(summary = "Lister les destinations (public)")
    public ResponseEntity<ApiResponse<PageResponse<DestinationSummaryResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PageResponse.of(destinationService.getAll(PageRequest.of(page, size, Sort.by("name"))))));
    }

    @GetMapping("/api/v1/destinations/{slug}")
    @Operation(summary = "Détail d'une destination (public)")
    public ResponseEntity<ApiResponse<DestinationResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(destinationService.getBySlug(slug)));
    }

    @PostMapping("/api/v1/admin/destinations")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Créer une destination (MANAGER+)")
    public ResponseEntity<ApiResponse<DestinationResponse>> create(
            @Valid @RequestBody DestinationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Destination créée", destinationService.create(request)));
    }

    @PutMapping("/api/v1/admin/destinations/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Modifier une destination (MANAGER+)")
    public ResponseEntity<ApiResponse<DestinationResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody DestinationCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Destination mise à jour", destinationService.update(id, request)));
    }

    @DeleteMapping("/api/v1/admin/destinations/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Supprimer une destination (MANAGER+)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        destinationService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Destination supprimée", null));
    }
}
