package com.dalab.catalog.mapper;

import org.springframework.stereotype.Component;

import com.dalab.catalog.dto.TaxonomyLabelDTO;
import com.dalab.common.model.entity.Label;

@Component
public class LabelTaxonomyMapper {

    public TaxonomyLabelDTO toTaxonomyLabelDTO(Label label) {
        if (label == null) {
            return null;
        }
        TaxonomyLabelDTO dto = new TaxonomyLabelDTO();
        dto.setLabelId(label.getLabelId());
        dto.setLabelName(label.getLabelName());
        dto.setLabelCategory(label.getLabelCategory());
        dto.setDescription(label.getDescription());
        dto.setCreatedByUserId(label.getCreatedByUserId());
        dto.setCreatedAt(label.getCreatedTs());
        dto.setUpdatedAt(label.getLastModifiedTs());
        return dto;
    }

    public Label toLabelEntity(TaxonomyLabelDTO dto) {
        if (dto == null) {
            return null;
        }
        Label label = new Label();
        // label.setLabelId(dto.getLabelId()); // ID is usually set on creation or fetched
        label.setLabelName(dto.getLabelName());
        label.setLabelCategory(dto.getLabelCategory());
        label.setDescription(dto.getDescription());
        // createdByUserId, createdAt, updatedAt are often set by system or @PrePersist/@PreUpdate
        return label;
    }
    
    public void updateLabelEntityFromDto(Label label, TaxonomyLabelDTO dto) {
        if (dto == null || label == null) {
            return;
        }
        if (dto.getLabelName() != null) {
            label.setLabelName(dto.getLabelName());
        }
        if (dto.getLabelCategory() != null) {
            label.setLabelCategory(dto.getLabelCategory());
        }
        if (dto.getDescription() != null) {
            label.setDescription(dto.getDescription());
        }
        // createdByUserId is usually not updated this way
    }
} 