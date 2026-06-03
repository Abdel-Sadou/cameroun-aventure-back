package com.camerounaventure.module.circuit.dto.response;

import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CircuitSummaryResponse {
    private String id;
    private String title;
    private String slug;
    private BigDecimal price;
    private Difficulty difficulty;
    private int daysCount;
    private int nightsCount;
    private CircuitCategory category;
    private String coverImage;
    private String region;
    private boolean featured;
    private double averageRating;
    private int reviewCount;
}
