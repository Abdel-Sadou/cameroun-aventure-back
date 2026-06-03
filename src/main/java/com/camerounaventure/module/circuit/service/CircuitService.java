package com.camerounaventure.module.circuit.service;

import com.camerounaventure.module.circuit.dto.request.CircuitCreateRequest;
import com.camerounaventure.module.circuit.dto.request.CircuitSearchRequest;
import com.camerounaventure.module.circuit.dto.request.CircuitUpdateRequest;
import com.camerounaventure.module.circuit.dto.response.CircuitResponse;
import com.camerounaventure.module.circuit.dto.response.CircuitSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CircuitService {
    Page<CircuitSummaryResponse> search(CircuitSearchRequest request, Pageable pageable);
    CircuitResponse getBySlug(String slug);
    List<CircuitSummaryResponse> getFeatured();
    CircuitResponse create(CircuitCreateRequest request);
    CircuitResponse update(String id, CircuitUpdateRequest request);
    void delete(String id);
}
