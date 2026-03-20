package com.voltex.meter.repository;

import com.voltex.meter.domain.Installation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstallationRepository extends JpaRepository<Installation, String> {
    Optional<Installation> findByIdAndStatus(String id, Installation.InstallationStatus status);
}
