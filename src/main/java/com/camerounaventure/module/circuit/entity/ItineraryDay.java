package com.camerounaventure.module.circuit.entity;

import com.camerounaventure.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "itinerary_days")
@Getter
@Setter
@NoArgsConstructor
public class ItineraryDay extends BaseEntity {

    private int dayNumber;
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String accommodation;
    private String meals;
    private String activities;

    @ManyToOne
    @JoinColumn(name = "circuit_id", nullable = false)
    private Circuit circuit;
}
