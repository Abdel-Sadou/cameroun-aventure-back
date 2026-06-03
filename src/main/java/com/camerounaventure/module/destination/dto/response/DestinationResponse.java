package com.camerounaventure.module.destination.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class DestinationResponse {
    private String id;
    private String name;
    private String slug;
    private String country;
    private String region;
    private String description;
    private String practicalInfo;
    private String bestTimeToVisit;
    private String coverImage;
    private List<String> images;
    private Double latitude;
    private Double longitude;
    private boolean published;
    private int circuitsCount;
    private LocalDateTime createdAt;
}
