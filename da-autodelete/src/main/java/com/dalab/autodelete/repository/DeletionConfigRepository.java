package com.dalab.autodelete.repository;

import com.dalab.autodelete.model.DeletionConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeletionConfigRepository extends JpaRepository<DeletionConfigEntity, Long> {
    // Global config with fixed ID (1L), specific find methods likely not needed.
    // findById(1L) will be used.
} 