package com.voltex.meter.repository;

import com.voltex.meter.domain.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeterReadingRepository extends JpaRepository<MeterReading, String> {
    Optional<MeterReading> findByInstallationIdAndPeriod(String installationId, String period);
    Optional<MeterReading> findTopByInstallationIdOrderByPeriodDesc(String installationId);
    List<MeterReading> findByInstallationIdOrderByPeriodDesc(String installationId);
}
