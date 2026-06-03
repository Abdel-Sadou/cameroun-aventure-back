package com.camerounaventure.module.circuit.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItineraryDayRequest {
    private int dayNumber;
    private String title;
    private String description;
    private String accommodation;
    private String meals;
    private String activities;
}
