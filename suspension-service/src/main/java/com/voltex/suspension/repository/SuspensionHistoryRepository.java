package com.voltex.suspension.repository;

import com.voltex.suspension.domain.SuspensionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuspensionHistoryRepository extends JpaRepository<SuspensionHistory, String> {
}
