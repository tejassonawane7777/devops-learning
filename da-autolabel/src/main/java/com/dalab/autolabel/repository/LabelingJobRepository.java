package com.dalab.autolabel.repository;

import com.dalab.autolabel.entity.LabelingJobEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link LabelingJobEntity} entity.
 */
@Repository
public interface LabelingJobRepository extends JpaRepository<LabelingJobEntity, String> {
    // Custom query methods can be added here if needed, e.g., findByStatus
} 