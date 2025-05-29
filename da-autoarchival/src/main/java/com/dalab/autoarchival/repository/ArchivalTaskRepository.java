package com.dalab.autoarchival.repository;

import com.dalab.autoarchival.model.ArchivalTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArchivalTaskRepository extends JpaRepository<ArchivalTaskEntity, String> {
    // Add custom query methods if needed, e.g., findByStatus, findByTriggeredBy, etc.
} 