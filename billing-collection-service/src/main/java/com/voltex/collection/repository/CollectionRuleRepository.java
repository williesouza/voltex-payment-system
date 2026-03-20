package com.voltex.collection.repository;

import com.voltex.collection.domain.CollectionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectionRuleRepository extends JpaRepository<CollectionRule, Integer> {
    List<CollectionRule> findAll();
}
