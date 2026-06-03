package com.camerounaventure.module.departure.service;

import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.module.circuit.repository.CircuitRepository;
import com.camerounaventure.module.departure.dto.request.AssignGuideRequest;
import com.camerounaventure.module.departure.dto.request.DepartureDateCreateRequest;
import com.camerounaventure.module.departure.dto.response.DepartureDateResponse;
import com.camerounaventure.module.departure.entity.DepartureDate;
import com.camerounaventure.module.departure.mapper.DepartureDateMapper;
import com.camerounaventure.module.departure.repository.DepartureDateRepository;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.module.user.repository.UserRepository;
import com.camerounaventure.shared.enums.DepartureDateStatus;
import com.camerounaventure.shared.enums.RoleName;
import com.camerounaventure.shared.exception.BusinessException;
import com.camerounaventure.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartureDateServiceImpl implements DepartureDateService {

    private final DepartureDateRepository departureDateRepository;
    private final CircuitRepository circuitRepository;
    private final UserRepository userRepository;
    private final DepartureDateMapper departureDateMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DepartureDateResponse> getByCircuit(String circuitId) {
        return departureDateRepository.findByCircuitIdAndDeletedFalseOrderByDepartureDateAsc(circuitId)
                .stream().map(departureDateMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartureDateResponse> getAvailable(String circuitId) {
        return departureDateRepository.findAvailableByCircuitId(circuitId, LocalDate.now())
                .stream().map(departureDateMapper::toResponse).toList();
    }

    @Override
    public DepartureDateResponse create(DepartureDateCreateRequest request) {
        Circuit circuit = circuitRepository.findByIdAndDeletedFalse(request.getCircuitId())
                .orElseThrow(() -> new ResourceNotFoundException("Circuit", request.getCircuitId()));

        DepartureDate dd = new DepartureDate();
        applyRequest(dd, request, circuit);
        dd.setAvailableSpots(request.getMaxParticipants());

        return departureDateMapper.toResponse(departureDateRepository.save(dd));
    }

    @Override
    public DepartureDateResponse update(String id, DepartureDateCreateRequest request) {
        DepartureDate dd = findById(id);
        Circuit circuit = circuitRepository.findByIdAndDeletedFalse(request.getCircuitId())
                .orElseThrow(() -> new ResourceNotFoundException("Circuit", request.getCircuitId()));
        applyRequest(dd, request, circuit);
        return departureDateMapper.toResponse(departureDateRepository.save(dd));
    }

    @Override
    public DepartureDateResponse assignGuide(String departureDateId, AssignGuideRequest request) {
        DepartureDate dd = findById(departureDateId);

        User guide = userRepository.findById(request.getGuideId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getGuideId()));

        if (!guide.getRole().getName().equals(RoleName.GUIDE)) {
            throw new BusinessException("L'utilisateur n'a pas le rôle GUIDE", 400);
        }

        // Règle G1 : vérifier que le guide n'est pas déjà assigné ce jour-là
        boolean conflict = departureDateRepository.existsByGuideAssignedOnDate(
                request.getGuideId(), dd.getDepartureDate(), departureDateId);

        if (conflict) {
            throw new BusinessException(
                    "Le guide est déjà assigné à un départ le " + dd.getDepartureDate(), 409);
        }

        dd.setGuide(guide);
        return departureDateMapper.toResponse(departureDateRepository.save(dd));
    }

    @Override
    public DepartureDateResponse updateStatus(String id, DepartureDateStatus status) {
        DepartureDate dd = findById(id);
        dd.setStatus(status);
        return departureDateMapper.toResponse(departureDateRepository.save(dd));
    }

    private void applyRequest(DepartureDate dd, DepartureDateCreateRequest req, Circuit circuit) {
        dd.setDepartureDate(req.getDepartureDate());
        dd.setReturnDate(req.getReturnDate());
        dd.setRegistrationDeadline(req.getRegistrationDeadline());
        dd.setMinParticipants(req.getMinParticipants());
        dd.setMaxParticipants(req.getMaxParticipants());
        dd.setPriceOverride(req.getPriceOverride());
        dd.setSeason(req.getSeason());
        dd.setCircuit(circuit);
    }

    private DepartureDate findById(String id) {
        return departureDateRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("DepartureDate", id));
    }
}
