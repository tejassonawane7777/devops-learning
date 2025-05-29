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

import com.dalab.catalog.model.Asset;

@Repository
public interface AssetLabelAssignmentRepository extends JpaRepository<AssetLabelAssignment, UUID>, JpaSpecificationExecutor<AssetLabelAssignment> {

    List<AssetLabelAssignment> findByAsset(Asset asset);

    List<AssetLabelAssignment> findByLabel(Label label);

    Optional<AssetLabelAssignment> findByAssetAndLabel(Asset asset, Label label);

    // For AssetMapper to get label names for an asset
    @Query("SELECT ala.label.labelName FROM AssetLabelAssignment ala WHERE ala.asset.assetId = :assetId")
    List<String> findLabelNamesByAssetId(@Param("assetId") UUID assetId);

    // For AssetService label filtering: Count assets by labelId
    @Query("SELECT ala.asset.assetId FROM AssetLabelAssignment ala WHERE ala.label.labelId = :labelId")
    List<UUID> findAssetIdsByLabelId(@Param("labelId") UUID labelId);
    
    List<AssetLabelAssignment> findByAssetAssetId(UUID assetId);
    
    void deleteByAssetAssetIdAndLabelLabelId(UUID assetId, UUID labelId);

    long countByLabel(Label label);
} 