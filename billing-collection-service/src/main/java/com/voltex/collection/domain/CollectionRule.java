package com.voltex.collection.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "collection_rules")
@Getter
@Setter
public class CollectionRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "days_offset", nullable = false)
    private Integer daysOffset;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    private String description;
}
