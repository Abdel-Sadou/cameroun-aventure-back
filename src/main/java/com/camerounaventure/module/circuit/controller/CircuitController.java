package com.camerounaventure.module.circuit.controller;

import com.camerounaventure.module.circuit.dto.request.CircuitCreateRequest;
import com.camerounaventure.module.circuit.dto.request.CircuitSearchRequest;
import com.camerounaventure.module.circuit.dto.request.CircuitUpdateRequest;
import com.camerounaventure.module.circuit.dto.response.CircuitResponse;
import com.camerounaventure.module.circuit.dto.response.CircuitSummaryResponse;
import com.camerounaventure.module.circuit.service.CircuitService;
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

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Circuits", description = "Gestion des circuits touristiques")
public class CircuitController {

    private final CircuitService circuitService;

    @GetMapping("/api/v1/circuits")
    @Operation(summary = "Rechercher des circuits avec filtres (public)")
    public ResponseEntity<ApiResponse<PageResponse<CircuitSummaryResponse>>> search(
            @ModelAttribute CircuitSearchRequest searchRequest,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PageResponse.of(circuitService.search(searchRequest,
                        PageRequest.of(page, size, Sort.by("createdAt").descending())))));
    }

    @GetMapping("/api/v1/circuits/featured")
    @Operation(summary = "Circuits en vedette (public)")
    public ResponseEntity<ApiResponse<List<CircuitSummaryResponse>>> getFeatured() {
        return ResponseEntity.ok(ApiResponse.success(circuitService.getFeatured()));
    }

    @GetMapping("/api/v1/circuits/{slug}")
    @Operation(summary = "Détail d'un circuit (public)")
    public ResponseEntity<ApiResponse<CircuitResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(circuitService.getBySlug(slug)));
    }

    @PostMapping("/api/v1/admin/circuits")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Créer un circuit (MANAGER+)")
    public ResponseEntity<ApiResponse<CircuitResponse>> create(
            @Valid @RequestBody CircuitCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Circuit créé", circuitService.create(request)));
    }

    @PutMapping("/api/v1/admin/circuits/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Modifier un circuit (MANAGER+)")
    public ResponseEntity<ApiResponse<CircuitResponse>> update(
            @PathVariable String id,
            @RequestBody CircuitUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Circuit mis à jour", circuitService.update(id, request)));
    }

    @DeleteMapping("/api/v1/admin/circuits/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Supprimer un circuit (MANAGER+)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        circuitService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Circuit supprimé", null));
    }
}
