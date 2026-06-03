package com.camerounaventure.module.circuit.dto.request;

import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CircuitCreateRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    private String description;
    private String shortDescription;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être positif")
    private BigDecimal price;

    private Difficulty difficulty;

    @Min(value = 1, message = "La durée doit être d'au moins 1 jour")
    private int daysCount;

    private int nightsCount;
    private Integer minAge;
    private Integer maxAge;
    private int minParticipants = 1;
    private int maxParticipants;
    private CircuitCategory category;
    private List<String> tags;
    private String coverImage;
    private List<String> images;
    private List<String> includes;
    private List<String> excludes;
    private String region;
    private String country = "Cameroun";
    private Double latitude;
    private Double longitude;
    private String destinationId;
    private boolean featured = false;
    private boolean published = false;
    private List<ItineraryDayRequest> itinerary;
}
