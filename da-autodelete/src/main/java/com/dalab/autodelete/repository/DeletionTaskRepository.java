package com.dalab.autodelete.repository;

import com.dalab.autodelete.model.DeletionTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeletionTaskRepository extends JpaRepository<DeletionTaskEntity, String> {
    // Custom query methods can be added here if needed, e.g.:
    // List<DeletionTaskEntity> findByStatus(com.dalab.autodelete.model.DeletionStatus status);
    // Page<DeletionTaskEntity> findByTriggeredBy(String triggeredBy, org.springframework.data.domain.Pageable pageable);
} 