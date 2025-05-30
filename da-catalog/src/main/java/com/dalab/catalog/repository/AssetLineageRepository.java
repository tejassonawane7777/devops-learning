package com.dalab.catalog.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.dalab.catalog.model.AssetLineage;

@Repository
public interface AssetLineageRepository extends JpaRepository<AssetLineage, UUID>, JpaSpecificationExecutor<AssetLineage> {

    // Find all lineage records where the given asset is downstream (i.e., find its direct upstream assets)
    List<AssetLineage> findByDownstreamAsset_AssetId(UUID downstreamAssetId);

    // Find all lineage records where the given asset is upstream (i.e., find its direct downstream assets)
    List<AssetLineage> findByUpstreamAsset_AssetId(UUID upstreamAssetId);

    // For deleting lineage when an asset is deleted (cascade might be handled by DB constraints too)
    void deleteByUpstreamAsset_AssetIdOrDownstreamAsset_AssetId(UUID upstreamAssetId, UUID downstreamAssetId);
} 