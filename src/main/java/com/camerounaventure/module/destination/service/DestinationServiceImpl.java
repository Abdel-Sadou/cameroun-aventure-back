package com.camerounaventure.module.destination.service;

import com.camerounaventure.module.circuit.repository.CircuitRepository;
import com.camerounaventure.module.destination.dto.request.DestinationCreateRequest;
import com.camerounaventure.module.destination.dto.response.DestinationResponse;
import com.camerounaventure.module.destination.dto.response.DestinationSummaryResponse;
import com.camerounaventure.module.destination.entity.Destination;
import com.camerounaventure.module.destination.mapper.DestinationMapper;
import com.camerounaventure.module.destination.repository.DestinationRepository;
import com.camerounaventure.shared.exception.ResourceNotFoundException;
import com.camerounaventure.shared.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DestinationServiceImpl implements DestinationService {

    private final DestinationRepository destinationRepository;
    private final CircuitRepository circuitRepository;
    private final DestinationMapper destinationMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<DestinationSummaryResponse> getAll(Pageable pageable) {
        return destinationRepository.findAllByPublishedTrueAndDeletedFalse(pageable)
                .map(dest -> {
                    DestinationSummaryResponse r = destinationMapper.toSummaryResponse(dest);
                    r.setCircuitsCount((int) circuitRepository.countByDestinationIdAndDeletedFalse(dest.getId()));
                    return r;
                });
    }

    @Override
    @Transactional(readOnly = true)
    public DestinationResponse getBySlug(String slug) {
        Destination dest = destinationRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", slug));
        DestinationResponse response = destinationMapper.toResponse(dest);
        response.setCircuitsCount((int) circuitRepository.countByDestinationIdAndDeletedFalse(dest.getId()));
        return response;
    }

    @Override
    public DestinationResponse create(DestinationCreateRequest request) {
        Destination dest = new Destination();
        applyRequest(dest, request);
        dest.setSlug(SlugUtil.generate(request.getName()));
        DestinationResponse response = destinationMapper.toResponse(destinationRepository.save(dest));
        response.setCircuitsCount(0);
        return response;
    }

    @Override
    public DestinationResponse update(String id, DestinationCreateRequest request) {
        Destination dest = destinationRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));
        applyRequest(dest, request);
        DestinationResponse response = destinationMapper.toResponse(destinationRepository.save(dest));
        response.setCircuitsCount((int) circuitRepository.countByDestinationIdAndDeletedFalse(id));
        return response;
    }

    @Override
    public void delete(String id) {
        Destination dest = destinationRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));
        dest.setDeleted(true);
        destinationRepository.save(dest);
    }

    private void applyRequest(Destination dest, DestinationCreateRequest req) {
        dest.setName(req.getName());
        dest.setCountry(req.getCountry());
        dest.setRegion(req.getRegion());
        dest.setDescription(req.getDescription());
        dest.setPracticalInfo(req.getPracticalInfo());
        dest.setBestTimeToVisit(req.getBestTimeToVisit());
        dest.setCoverImage(req.getCoverImage());
        if (req.getImages() != null) dest.setImages(req.getImages());
        dest.setLatitude(req.getLatitude());
        dest.setLongitude(req.getLongitude());
        dest.setPublished(req.isPublished());
    }
}
