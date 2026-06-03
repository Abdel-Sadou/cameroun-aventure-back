package com.camerounaventure.module.destination.service;

import com.camerounaventure.module.destination.dto.request.DestinationCreateRequest;
import com.camerounaventure.module.destination.dto.response.DestinationResponse;
import com.camerounaventure.module.destination.dto.response.DestinationSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DestinationService {
    Page<DestinationSummaryResponse> getAll(Pageable pageable);
    DestinationResponse getBySlug(String slug);
    DestinationResponse create(DestinationCreateRequest request);
    DestinationResponse update(String id, DestinationCreateRequest request);
    void delete(String id);
}
