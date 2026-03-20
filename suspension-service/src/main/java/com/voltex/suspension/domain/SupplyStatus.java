package com.voltex.suspension.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "supply_status")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplyStatus {

    @Id
    @Column(name = "installation_id")
    private String installationId;

    @Column(nullable = false)
    private String status;

    @Column(name = "last_updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;

    private String reason;
}
