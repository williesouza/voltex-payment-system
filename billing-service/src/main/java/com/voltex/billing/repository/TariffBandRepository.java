package com.voltex.billing.repository;

import com.voltex.billing.domain.TariffBand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TariffBandRepository extends JpaRepository<TariffBand, String> {
    Optional<TariffBand> findByActive(Boolean active);
}
