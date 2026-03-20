package com.voltex.billing.repository;

import com.voltex.billing.domain.BillingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BillingRecordRepository extends JpaRepository<BillingRecord, String> {
    Optional<BillingRecord> findByInstallationIdAndPeriod(String installationId, String period);
}
