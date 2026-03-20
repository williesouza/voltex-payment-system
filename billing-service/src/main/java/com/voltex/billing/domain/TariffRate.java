package com.voltex.billing.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * TariffRate — tarifa base por classe de consumidor e estado.
 * Configurável via banco de dados.
 */
@Entity
@Table(name = "tariff_rates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TariffRate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "consumer_class", nullable = false, length = 20)
    private String consumerClass;       // RESIDENTIAL, COMMERCIAL, INDUSTRIAL

    @Column(name = "state", nullable = false, length = 2)
    private String state;               // UF

    // Base rate R$/kWh
    @Column(name = "base_rate", nullable = false, precision = 10, scale = 6)
    private BigDecimal baseRate;

    // Tax rates (percentages as decimals, e.g. 0.12 = 12%)
    @Column(name = "icms_rate", nullable = false, precision = 6, scale = 4)
    private BigDecimal icmsRate;

    @Column(name = "pis_rate", nullable = false, precision = 6, scale = 4)
    private BigDecimal pisRate;

    @Column(name = "cofins_rate", nullable = false, precision = 6, scale = 4)
    private BigDecimal cofinsRate;

    // CIP — fixed monthly amount per installation
    @Column(name = "cip_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal cipAmount;

    @Column(name = "active", nullable = false)
    private Boolean active;
}
