package com.camerounaventure.module.destination.entity;

import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "destinations")
@Getter
@Setter
@NoArgsConstructor
public class Destination extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String slug;

    private String country;
    private String region;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String practicalInfo;

    private String bestTimeToVisit;
    private String coverImage;

    @ElementCollection
    @CollectionTable(name = "destination_images", joinColumns = @JoinColumn(name = "destination_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();

    private Double latitude;
    private Double longitude;
    private boolean published = false;

    @OneToMany(mappedBy = "destination")
    private List<Circuit> circuits = new ArrayList<>();
}
