package com.camerounaventure.module.booking.entity;

import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.shared.entity.BaseEntity;
import com.camerounaventure.shared.enums.DiscountType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "promo_codes")
@Getter
@Setter
@NoArgsConstructor
public class PromoCode extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal discountValue;

    private int maxUsages = 0;
    private int currentUsages = 0;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private boolean active = true;

    @ManyToMany
    @JoinTable(name = "promo_code_circuits",
               joinColumns = @JoinColumn(name = "promo_code_id"),
               inverseJoinColumns = @JoinColumn(name = "circuit_id"))
    private List<Circuit> circuits = new ArrayList<>();
}
