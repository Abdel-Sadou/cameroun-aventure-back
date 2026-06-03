package com.camerounaventure.module.departure.service;

import com.camerounaventure.module.departure.dto.request.AssignGuideRequest;
import com.camerounaventure.module.departure.dto.request.DepartureDateCreateRequest;
import com.camerounaventure.module.departure.dto.response.DepartureDateResponse;
import com.camerounaventure.shared.enums.DepartureDateStatus;

import java.util.List;

public interface DepartureDateService {
    List<DepartureDateResponse> getByCircuit(String circuitId);
    List<DepartureDateResponse> getAvailable(String circuitId);
    DepartureDateResponse create(DepartureDateCreateRequest request);
    DepartureDateResponse update(String id, DepartureDateCreateRequest request);
    DepartureDateResponse assignGuide(String departureDateId, AssignGuideRequest request);
    DepartureDateResponse updateStatus(String id, DepartureDateStatus status);
}
