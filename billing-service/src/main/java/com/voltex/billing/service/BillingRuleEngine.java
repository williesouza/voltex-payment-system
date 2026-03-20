package com.voltex.billing.service;

import com.voltex.billing.domain.BillingRecord;
import com.voltex.billing.domain.TariffBand;
import com.voltex.billing.domain.TariffRate;
import com.voltex.billing.repository.TariffBandRepository;
import com.voltex.billing.repository.TariffRateRepository;
import com.voltex.events.billing.BillingComputedEvent;
import com.voltex.events.meter.MeterReadingRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * BillingRuleEngine — applies Brazilian electric utility billing rules:
 * <ul>
 *   <li>Base rate × kWh consumed</li>
 *   <li>ANEEL Tariff Band surcharge</li>
 *   <li>ICMS (by state), PIS, COFINS, CIP</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BillingRuleEngine {

    private final TariffRateRepository tariffRateRepository;
    private final TariffBandRepository tariffBandRepository;

    private static final int SCALE = 2;
    private static final MathContext MC = MathContext.DECIMAL64;

    public BillingRecord compute(MeterReadingRegisteredEvent event) {
        TariffRate tariff = tariffRateRepository
                .findByConsumerClassAndStateAndActive(event.getConsumerClass(), event.getState(), true)
                .orElseThrow(() -> new RuntimeException(
                        "No active tariff rate for class=" + event.getConsumerClass() + " state=" + event.getState()));

        TariffBand band = tariffBandRepository.findByActive(true)
                .orElseThrow(() -> new RuntimeException("No active tariff band configured"));

        BigDecimal kwh = BigDecimal.valueOf(event.getConsumptionKwh());
        BigDecimal effectiveRate = tariff.getBaseRate().add(band.getSurchargePerKwh());

        // Energy cost = kWh × effectiveRate
        BigDecimal energyCost = kwh.multiply(effectiveRate, MC).setScale(SCALE, RoundingMode.HALF_UP);

        // Taxes calculated on the energy cost
        BigDecimal icms   = energyCost.multiply(tariff.getIcmsRate(), MC).setScale(SCALE, RoundingMode.HALF_UP);
        BigDecimal pis    = energyCost.multiply(tariff.getPisRate(), MC).setScale(SCALE, RoundingMode.HALF_UP);
        BigDecimal cofins = energyCost.multiply(tariff.getCofinsRate(), MC).setScale(SCALE, RoundingMode.HALF_UP);
        BigDecimal cip    = tariff.getCipAmount();

        BigDecimal taxTotal = icms.add(pis).add(cofins).add(cip);
        BigDecimal total    = energyCost.add(taxTotal);

        // Due date — billing day of next month
        LocalDateTime dueDate = computeDueDate(event.getPeriod());

        log.info("Billing computed: installation={} period={} kwh={} band={} total=R${}",
                event.getInstallationId(), event.getPeriod(), kwh, band.getBand(), total);

        return BillingRecord.builder()
                .installationId(event.getInstallationId())
                .clientId(event.getClientId())
                .period(event.getPeriod())
                .consumptionKwh(event.getConsumptionKwh())
                .baseRate(tariff.getBaseRate())
                .bandSurcharge(band.getSurchargePerKwh())
                .tariffBand(band.getBand().name())
                .baseAmount(energyCost)
                .icms(icms)
                .pis(pis)
                .cofins(cofins)
                .cip(cip)
                .taxAmount(taxTotal)
                .totalAmount(total)
                .dueDate(dueDate)
                .status(BillingRecord.BillingStatus.COMPUTED)
                .eventPublished(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public BillingComputedEvent toEvent(BillingRecord r) {
        List<BillingComputedEvent.BillingLineItem> lines = new ArrayList<>();
        lines.add(lineItem("Consumo de Energia (" + r.getConsumptionKwh() + " kWh)",
                BigDecimal.valueOf(r.getConsumptionKwh()), "kWh", r.getBaseRate().add(r.getBandSurcharge()), r.getBaseAmount()));
        lines.add(lineItem("ICMS", BigDecimal.ONE, "un", r.getIcms(), r.getIcms()));
        lines.add(lineItem("PIS", BigDecimal.ONE, "un", r.getPis(), r.getPis()));
        lines.add(lineItem("COFINS", BigDecimal.ONE, "un", r.getCofins(), r.getCofins()));
        lines.add(lineItem("CIP - Contribuição de Iluminação Pública", BigDecimal.ONE, "un", r.getCip(), r.getCip()));

        return BillingComputedEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .installationId(r.getInstallationId())
                .clientId(r.getClientId())
                .period(r.getPeriod())
                .consumptionKwh(r.getConsumptionKwh())
                .baseRate(r.getBaseRate())
                .bandSurcharge(r.getBandSurcharge())
                .tariffBand(r.getTariffBand())
                .baseAmount(r.getBaseAmount())
                .taxAmount(r.getTaxAmount())
                .totalAmount(r.getTotalAmount())
                .icms(r.getIcms())
                .pis(r.getPis())
                .cofins(r.getCofins())
                .cip(r.getCip())
                .lineItems(lines)
                .dueDate(r.getDueDate())
                .occurredAt(LocalDateTime.now())
                .build();
    }

    private BillingComputedEvent.BillingLineItem lineItem(String desc, BigDecimal qty, String unit,
                                                           BigDecimal unitPrice, BigDecimal total) {
        return BillingComputedEvent.BillingLineItem.builder()
                .description(desc).quantity(qty).unit(unit).unitPrice(unitPrice).total(total).build();
    }

    private LocalDateTime computeDueDate(String period) {
        YearMonth ym = YearMonth.parse(period, DateTimeFormatter.ofPattern("yyyy-MM"));
        // Due date = 10th of the following month
        LocalDate due = ym.plusMonths(1).atDay(10);
        return due.atTime(23, 59, 59);
    }
}
