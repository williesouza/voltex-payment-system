package com.voltex.collection.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "collection_events")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CollectionEvent {

    @Id
    private String id;

    @Column(name = "invoice_id", nullable = false)
    private String invoiceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private CollectionRule rule;

    @Column(name = "executed_at", nullable = false)
    private LocalDateTime executedAt;
}
