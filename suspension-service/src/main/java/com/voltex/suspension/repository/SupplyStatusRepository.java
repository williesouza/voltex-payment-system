package com.voltex.suspension.repository;

import com.voltex.suspension.domain.SupplyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplyStatusRepository extends JpaRepository<SupplyStatus, String> {
}
