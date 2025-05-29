package com.dalab.common.model.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Composite ID class for AssetLabelAssignment entity
 * 
 * Represents the composite primary key consisting of assetId and labelId.
 * 
 * @author DALab Team
 * @version 1.0
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssetLabelAssignmentId implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Asset ID part of the composite key
     */
    private UUID assetId;

    /**
     * Label ID part of the composite key
     */
    private UUID labelId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssetLabelAssignmentId that = (AssetLabelAssignmentId) o;
        return Objects.equals(assetId, that.assetId) && Objects.equals(labelId, that.labelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assetId, labelId);
    }

    @Override
    public String toString() {
        return "AssetLabelAssignmentId{" +
                "assetId=" + assetId +
                ", labelId=" + labelId +
                '}';
    }
} 