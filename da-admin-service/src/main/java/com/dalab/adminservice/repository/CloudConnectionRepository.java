package com.dalab.adminservice.repository;

import com.dalab.adminservice.model.CloudConnectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CloudConnectionRepository extends JpaRepository<CloudConnectionEntity, String> {
    Optional<CloudConnectionEntity> findByName(String name);
} 