package com.dalab.catalog.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AssetRepository extends JpaRepository<Asset, UUID>, JpaSpecificationExecutor<Asset> {

    Optional<Asset> findByNativeAssetId(String nativeAssetId);

    Page<Asset> findByCloudProvider(String cloudProvider, Pageable pageable);

    Page<Asset> findByAssetType(String assetType, Pageable pageable);

    Page<Asset> findByCloudConnectionId(UUID cloudConnectionId, Pageable pageable);

    // Add more custom query methods as needed based on API filtering requirements
    // For example, find by name containing, by region, etc.
} 