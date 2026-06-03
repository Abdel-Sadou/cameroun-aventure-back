package com.camerounaventure.module.circuit.dto.request;

import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CircuitUpdateRequest {
    private String title;
    private String description;
    private String shortDescription;
    private BigDecimal price;
    private Difficulty difficulty;
    private Integer daysCount;
    private Integer nightsCount;
    private Integer minAge;
    private Integer maxAge;
    private Integer minParticipants;
    private Integer maxParticipants;
    private CircuitCategory category;
    private List<String> tags;
    private String coverImage;
    private List<String> images;
    private List<String> includes;
    private List<String> excludes;
    private String region;
    private String country;
    private Double latitude;
    private Double longitude;
    private String destinationId;
    private Boolean featured;
    private Boolean published;
    private List<ItineraryDayRequest> itinerary;
}
