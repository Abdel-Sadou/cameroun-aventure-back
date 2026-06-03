package com.camerounaventure.module.circuit.entity;

import com.camerounaventure.module.departure.entity.DepartureDate;
import com.camerounaventure.module.destination.entity.Destination;
import com.camerounaventure.shared.entity.BaseEntity;
import com.camerounaventure.shared.enums.CircuitCategory;
import com.camerounaventure.shared.enums.Difficulty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "circuits")
@Getter
@Setter
@NoArgsConstructor
public class Circuit extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(unique = true, nullable = false)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String shortDescription;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private int daysCount;
    private int nightsCount;
    private Integer minAge;
    private Integer maxAge;
    private int minParticipants = 1;
    private int maxParticipants;

    @Enumerated(EnumType.STRING)
    private CircuitCategory category;

    @ElementCollection
    @CollectionTable(name = "circuit_tags", joinColumns = @JoinColumn(name = "circuit_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    private String coverImage;

    @ElementCollection
    @CollectionTable(name = "circuit_images", joinColumns = @JoinColumn(name = "circuit_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "circuit_includes", joinColumns = @JoinColumn(name = "circuit_id"))
    @Column(name = "item")
    private List<String> includes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "circuit_excludes", joinColumns = @JoinColumn(name = "circuit_id"))
    @Column(name = "item")
    private List<String> excludes = new ArrayList<>();

    private String region;
    private String country = "Cameroun";
    private Double latitude;
    private Double longitude;

    private boolean featured = false;
    private boolean published = false;
    private int viewCount = 0;

    @ManyToOne
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @OneToMany(mappedBy = "circuit", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayNumber ASC")
    private List<ItineraryDay> itinerary = new ArrayList<>();

    @OneToMany(mappedBy = "circuit", cascade = CascadeType.ALL)
    private List<DepartureDate> departureDates = new ArrayList<>();
}
