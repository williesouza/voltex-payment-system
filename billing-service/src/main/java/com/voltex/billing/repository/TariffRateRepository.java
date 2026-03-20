package com.voltex.billing.repository;

import com.voltex.billing.domain.TariffRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TariffRateRepository extends JpaRepository<TariffRate, String> {
    Optional<TariffRate> findByConsumerClassAndStateAndActive(
            String consumerClass, String state, Boolean active);
}
