package com.camerounaventure.module.destination.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DestinationCreateRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    private String country;
    private String region;
    private String description;
    private String practicalInfo;
    private String bestTimeToVisit;
    private String coverImage;
    private List<String> images;
    private Double latitude;
    private Double longitude;
    private boolean published = false;
}
