package com.voltex.collection.repository;

import com.voltex.collection.domain.CollectionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectionEventRepository extends JpaRepository<CollectionEvent, String> {
    boolean existsByInvoiceIdAndRuleId(String invoiceId, Integer ruleId);
}
