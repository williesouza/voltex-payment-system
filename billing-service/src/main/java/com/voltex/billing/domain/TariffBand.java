package com.voltex.billing.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Current tariff band (Agência Nacional de Energia Elétrica - ANEEL)
 * The active band affects all consumers equally.
 */
@Entity
@Table(name = "tariff_bands")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TariffBand {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "band", nullable = false)
    private Band band;

    /**
     * Surcharge added per kWh consumed (R$/kWh).
     * GREEN = R$ 0.00, YELLOW = R$ 0.01343, RED1 = R$ 0.04463, RED2 = R$ 0.07877
     */
    @Column(name = "surcharge_per_kwh", nullable = false, precision = 10, scale = 6)
    private BigDecimal surchargePerKwh;

    @Column(name = "active", nullable = false)
    private Boolean active;

    public enum Band {
        GREEN, YELLOW, RED1, RED2
    }
}
