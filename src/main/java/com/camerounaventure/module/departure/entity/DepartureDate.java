package com.camerounaventure.module.departure.entity;

import com.camerounaventure.module.booking.entity.Booking;
import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.shared.entity.BaseEntity;
import com.camerounaventure.shared.enums.DepartureDateStatus;
import com.camerounaventure.shared.enums.Season;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departure_dates")
@Getter
@Setter
@NoArgsConstructor
public class DepartureDate extends BaseEntity {

    @Column(nullable = false)
    private LocalDate departureDate;

    private LocalDate returnDate;
    private LocalDate registrationDeadline;
    private int minParticipants;
    private int maxParticipants;
    private int availableSpots;

    @Column(precision = 12, scale = 2)
    private BigDecimal priceOverride;

    @Enumerated(EnumType.STRING)
    private DepartureDateStatus status = DepartureDateStatus.OPEN;

    @Enumerated(EnumType.STRING)
    private Season season = Season.NORMAL;

    @ManyToOne
    @JoinColumn(name = "circuit_id", nullable = false)
    private Circuit circuit;

    @ManyToOne
    @JoinColumn(name = "guide_id")
    private User guide;

    @OneToMany(mappedBy = "departureDate")
    private List<Booking> bookings = new ArrayList<>();
}
