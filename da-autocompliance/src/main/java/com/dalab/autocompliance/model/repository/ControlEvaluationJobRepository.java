package com.dalab.autocompliance.model.repository;

import com.dalab.autocompliance.model.entity.ControlEvaluationJobEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ControlEvaluationJobRepository extends JpaRepository<ControlEvaluationJobEntity, String>, JpaSpecificationExecutor<ControlEvaluationJobEntity> {
    // String is the type of the ID (jobId)

    Page<ControlEvaluationJobEntity> findByControlIdIgnoreCase(String controlId, Pageable pageable);

    List<ControlEvaluationJobEntity> findByStatusIn(List<String> statuses);
} 