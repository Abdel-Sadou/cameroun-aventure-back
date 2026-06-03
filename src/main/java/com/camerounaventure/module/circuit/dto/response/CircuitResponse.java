package com.camerounaventure.module.circuit.dto.response;

import com.camerounaventure.module.destination.dto.response.DestinationSummaryResponse;
import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CircuitResponse {
    private String id;
    private String title;
    private String slug;
    private String description;
    private String shortDescription;
    private BigDecimal price;
    private Difficulty difficulty;
    private int daysCount;
    private int nightsCount;
    private Integer minAge;
    private Integer maxAge;
    private int minParticipants;
    private int maxParticipants;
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
    private boolean featured;
    private boolean published;
    private int viewCount;
    private DestinationSummaryResponse destination;
    private List<ItineraryDayResponse> itinerary;
    private double averageRating;
    private int reviewCount;
    private LocalDateTime createdAt;
}
