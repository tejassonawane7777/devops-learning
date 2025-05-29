package com.dalab.catalog.repository;

import java.lang.classfile.Label;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LabelRepository extends JpaRepository<Label, UUID>, JpaSpecificationExecutor<Label> {

    Optional<Label> findByLabelName(String labelName);

    List<Label> findByLabelCategory(String labelCategory);

    List<Label> findByLabelNameIn(List<String> labelNames);

    @Query("SELECT l.labelId FROM Label l WHERE l.labelName IN :labelNames")
    List<UUID> findLabelIdsByLabelNames(@Param("labelNames") List<String> labelNames);
} 