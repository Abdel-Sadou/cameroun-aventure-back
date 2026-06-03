package com.camerounaventure.module.destination.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DestinationSummaryResponse {
    private String id;
    private String name;
    private String slug;
    private String country;
    private String region;
    private String coverImage;
    private int circuitsCount;
}
