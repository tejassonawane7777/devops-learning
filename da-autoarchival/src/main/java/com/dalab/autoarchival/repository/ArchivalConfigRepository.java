package com.dalab.autoarchival.repository;

import com.dalab.autoarchival.model.ArchivalConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArchivalConfigRepository extends JpaRepository<ArchivalConfigEntity, Long> {
    // Since it's a global config with a fixed ID, specific find methods might not be needed
    // Can use findById(1L)
} 