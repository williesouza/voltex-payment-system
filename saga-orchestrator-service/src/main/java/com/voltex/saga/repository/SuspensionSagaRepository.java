package com.voltex.saga.repository;

import com.voltex.saga.domain.SuspensionSagaState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuspensionSagaRepository extends JpaRepository<SuspensionSagaState, String> {
}
