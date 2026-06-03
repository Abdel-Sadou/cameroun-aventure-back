package com.camerounaventure.module.circuit.service;

import com.camerounaventure.module.circuit.dto.request.CircuitCreateRequest;
import com.camerounaventure.module.circuit.dto.request.CircuitSearchRequest;
import com.camerounaventure.module.circuit.dto.request.CircuitUpdateRequest;
import com.camerounaventure.module.circuit.dto.request.ItineraryDayRequest;
import com.camerounaventure.module.circuit.dto.response.CircuitResponse;
import com.camerounaventure.module.circuit.dto.response.CircuitSummaryResponse;
import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.module.circuit.entity.ItineraryDay;
import com.camerounaventure.module.circuit.mapper.CircuitMapper;
import com.camerounaventure.module.circuit.repository.CircuitRepository;
import com.camerounaventure.module.destination.entity.Destination;
import com.camerounaventure.module.destination.repository.DestinationRepository;
import com.camerounaventure.shared.exception.ResourceNotFoundException;
import com.camerounaventure.shared.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CircuitServiceImpl implements CircuitService {

    private final CircuitRepository circuitRepository;
    private final DestinationRepository destinationRepository;
    private final CircuitMapper circuitMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<CircuitSummaryResponse> search(CircuitSearchRequest req, Pageable pageable) {
        return circuitRepository.search(
                req.getCategory(), req.getDifficulty(), req.getRegion(),
                req.getDestinationId(), req.getMinPrice(), req.getMaxPrice(),
                req.getMinDays(), req.getMaxDays(), req.getSearch(), pageable)
                .map(circuitMapper::toSummaryResponse);
    }

    @Override
    public CircuitResponse getBySlug(String slug) {
        Circuit circuit = circuitRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Circuit", slug));
        circuitRepository.incrementViewCount(circuit.getId());
        return circuitMapper.toResponse(circuit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CircuitSummaryResponse> getFeatured() {
        return circuitRepository.findAllByFeaturedTrueAndPublishedTrue()
                .stream().map(circuitMapper::toSummaryResponse).toList();
    }

    @Override
    public CircuitResponse create(CircuitCreateRequest request) {
        Circuit circuit = new Circuit();
        applyCreateRequest(circuit, request);
        circuit.setSlug(SlugUtil.generate(request.getTitle()));
        buildItinerary(circuit, request.getItinerary());
        return circuitMapper.toResponse(circuitRepository.save(circuit));
    }

    @Override
    public CircuitResponse update(String id, CircuitUpdateRequest request) {
        Circuit circuit = circuitRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Circuit", id));
        applyUpdateRequest(circuit, request);
        if (request.getItinerary() != null) {
            circuit.getItinerary().clear();
            buildItinerary(circuit, request.getItinerary());
        }
        return circuitMapper.toResponse(circuitRepository.save(circuit));
    }

    @Override
    public void delete(String id) {
        Circuit circuit = circuitRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Circuit", id));
        circuit.setDeleted(true);
        circuitRepository.save(circuit);
    }

    private void applyCreateRequest(Circuit c, CircuitCreateRequest req) {
        c.setTitle(req.getTitle());
        c.setDescription(req.getDescription());
        c.setShortDescription(req.getShortDescription());
        c.setPrice(req.getPrice());
        c.setDifficulty(req.getDifficulty());
        c.setDaysCount(req.getDaysCount());
        c.setNightsCount(req.getNightsCount());
        c.setMinAge(req.getMinAge());
        c.setMaxAge(req.getMaxAge());
        c.setMinParticipants(req.getMinParticipants());
        c.setMaxParticipants(req.getMaxParticipants());
        c.setCategory(req.getCategory());
        if (req.getTags() != null) c.setTags(req.getTags());
        c.setCoverImage(req.getCoverImage());
        if (req.getImages() != null) c.setImages(req.getImages());
        if (req.getIncludes() != null) c.setIncludes(req.getIncludes());
        if (req.getExcludes() != null) c.setExcludes(req.getExcludes());
        c.setRegion(req.getRegion());
        if (req.getCountry() != null) c.setCountry(req.getCountry());
        c.setLatitude(req.getLatitude());
        c.setLongitude(req.getLongitude());
        c.setFeatured(req.isFeatured());
        c.setPublished(req.isPublished());
        if (req.getDestinationId() != null) {
            Destination dest = destinationRepository.findById(req.getDestinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", req.getDestinationId()));
            c.setDestination(dest);
        }
    }

    private void applyUpdateRequest(Circuit c, CircuitUpdateRequest req) {
        if (req.getTitle() != null) { c.setTitle(req.getTitle()); c.setSlug(SlugUtil.generate(req.getTitle())); }
        if (req.getDescription() != null) c.setDescription(req.getDescription());
        if (req.getShortDescription() != null) c.setShortDescription(req.getShortDescription());
        if (req.getPrice() != null) c.setPrice(req.getPrice());
        if (req.getDifficulty() != null) c.setDifficulty(req.getDifficulty());
        if (req.getDaysCount() != null) c.setDaysCount(req.getDaysCount());
        if (req.getNightsCount() != null) c.setNightsCount(req.getNightsCount());
        if (req.getMinAge() != null) c.setMinAge(req.getMinAge());
        if (req.getMaxAge() != null) c.setMaxAge(req.getMaxAge());
        if (req.getMinParticipants() != null) c.setMinParticipants(req.getMinParticipants());
        if (req.getMaxParticipants() != null) c.setMaxParticipants(req.getMaxParticipants());
        if (req.getCategory() != null) c.setCategory(req.getCategory());
        if (req.getTags() != null) c.setTags(req.getTags());
        if (req.getCoverImage() != null) c.setCoverImage(req.getCoverImage());
        if (req.getImages() != null) c.setImages(req.getImages());
        if (req.getIncludes() != null) c.setIncludes(req.getIncludes());
        if (req.getExcludes() != null) c.setExcludes(req.getExcludes());
        if (req.getRegion() != null) c.setRegion(req.getRegion());
        if (req.getCountry() != null) c.setCountry(req.getCountry());
        if (req.getLatitude() != null) c.setLatitude(req.getLatitude());
        if (req.getLongitude() != null) c.setLongitude(req.getLongitude());
        if (req.getFeatured() != null) c.setFeatured(req.getFeatured());
        if (req.getPublished() != null) c.setPublished(req.getPublished());
        if (req.getDestinationId() != null) {
            Destination dest = destinationRepository.findById(req.getDestinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", req.getDestinationId()));
            c.setDestination(dest);
        }
    }

    private void buildItinerary(Circuit circuit, List<ItineraryDayRequest> days) {
        if (days == null) return;
        List<ItineraryDay> itinerary = new ArrayList<>();
        for (ItineraryDayRequest req : days) {
            ItineraryDay day = new ItineraryDay();
            day.setDayNumber(req.getDayNumber());
            day.setTitle(req.getTitle());
            day.setDescription(req.getDescription());
            day.setAccommodation(req.getAccommodation());
            day.setMeals(req.getMeals());
            day.setActivities(req.getActivities());
            day.setCircuit(circuit);
            itinerary.add(day);
        }
        circuit.getItinerary().addAll(itinerary);
    }
}
