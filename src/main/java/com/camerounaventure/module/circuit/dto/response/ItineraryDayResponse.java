package com.camerounaventure.module.circuit.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItineraryDayResponse {
    private String id;
    private int dayNumber;
    private String title;
    private String description;
    private String accommodation;
    private String meals;
    private String activities;
}
