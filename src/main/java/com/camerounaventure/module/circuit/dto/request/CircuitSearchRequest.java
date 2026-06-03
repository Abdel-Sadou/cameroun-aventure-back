package com.camerounaventure.module.circuit.dto.request;

import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CircuitSearchRequest {
    private CircuitCategory category;
    private Difficulty difficulty;
    private String region;
    private String destinationId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minDays;
    private Integer maxDays;
    private String search;
}
