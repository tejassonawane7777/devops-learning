package com.dalab.catalog.service;

import com.dalab.catalog.common.ConflictException;
import com.dalab.catalog.common.ResourceNotFoundException;
import com.dalab.catalog.dto.TaxonomyLabelDTO;
import com.dalab.catalog.mapper.LabelTaxonomyMapper;
import com.dalab.catalog.model.Label;
import com.dalab.catalog.repository.LabelRepository;
import com.dalab.catalog.repository.AssetLabelAssignmentRepository;

import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LabelTaxonomyService implements ILabelTaxonomyService {

    private static final Logger log = LoggerFactory.getLogger(LabelTaxonomyService.class);

    private final LabelRepository labelRepository;
    private final LabelTaxonomyMapper labelTaxonomyMapper;
    private final AssetLabelAssignmentRepository assetLabelAssignmentRepository;

    @Autowired
    public LabelTaxonomyService(LabelRepository labelRepository, 
                                LabelTaxonomyMapper labelTaxonomyMapper,
                                AssetLabelAssignmentRepository assetLabelAssignmentRepository) {
        this.labelRepository = labelRepository;
        this.labelTaxonomyMapper = labelTaxonomyMapper;
        this.assetLabelAssignmentRepository = assetLabelAssignmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaxonomyLabelDTO> getAllLabels(Pageable pageable, String category, String nameContains) {
        Specification<Label> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(category)) {
                predicates.add(criteriaBuilder.equal(root.get("labelCategory"), category));
            }
            if (StringUtils.hasText(nameContains)) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("labelName")),
                        "%" + nameContains.toLowerCase() + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return labelRepository.findAll(spec, pageable).map(labelTaxonomyMapper::toTaxonomyLabelDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxonomyLabelDTO getLabelByIdOrName(String idOrName) {
        Label label;
        try {
            UUID labelId = UUID.fromString(idOrName);
            label = labelRepository.findById(labelId)
                    .orElseThrow(() -> new ResourceNotFoundException("Label", "id", idOrName));
        } catch (IllegalArgumentException ex) {
            // Not a UUID, try by name
            label = labelRepository.findByLabelName(idOrName)
                    .orElseThrow(() -> new ResourceNotFoundException("Label", "name", idOrName));
        }
        return labelTaxonomyMapper.toTaxonomyLabelDTO(label);
    }

    @Override
    public TaxonomyLabelDTO createLabel(TaxonomyLabelDTO labelDTO, UUID creatorUserId) {
        if (!StringUtils.hasText(labelDTO.getLabelName())){
            throw new IllegalArgumentException("Label name cannot be empty.");
        }
        labelRepository.findByLabelName(labelDTO.getLabelName()).ifPresent(l -> {
            throw new ConflictException("Label with name '" + labelDTO.getLabelName() + "' already exists.");
        });

        Label label = labelTaxonomyMapper.toLabelEntity(labelDTO);
        label.setCreatedByUserId(creatorUserId);
        // ID, createdAt, updatedAt are handled by entity constructor and @PrePersist/@PreUpdate
        
        Label savedLabel = labelRepository.save(label);
        return labelTaxonomyMapper.toTaxonomyLabelDTO(savedLabel);
    }

    @Override
    public TaxonomyLabelDTO updateLabel(String idOrName, TaxonomyLabelDTO labelDTO, UUID updaterUserId) {
        Label existingLabel;
        try {
            UUID labelId = UUID.fromString(idOrName);
            existingLabel = labelRepository.findById(labelId)
                    .orElseThrow(() -> new ResourceNotFoundException("Label", "id", idOrName));
        } catch (IllegalArgumentException ex) {
            existingLabel = labelRepository.findByLabelName(idOrName)
                    .orElseThrow(() -> new ResourceNotFoundException("Label", "name", idOrName));
        }

        // Check for name conflict if name is being changed
        if (StringUtils.hasText(labelDTO.getLabelName()) && !existingLabel.getLabelName().equals(labelDTO.getLabelName())) {
            labelRepository.findByLabelName(labelDTO.getLabelName()).ifPresent(l -> {
                if (!l.getLabelId().equals(existingLabel.getLabelId())) {
                    throw new ConflictException("Another label with name '" + labelDTO.getLabelName() + "' already exists.");
                }
            });
        }

        labelTaxonomyMapper.updateLabelEntityFromDto(existingLabel, labelDTO);
        // existingLabel.setUpdatedByUserId(updaterUserId); // If tracking updater
        Label updatedLabel = labelRepository.save(existingLabel); // @PreUpdate will set updatedAt
        return labelTaxonomyMapper.toTaxonomyLabelDTO(updatedLabel);
    }

    @Override
    public void deleteLabel(String idOrName) {
        Label labelToDelete;
        try {
            UUID labelId = UUID.fromString(idOrName);
            labelToDelete = labelRepository.findById(labelId)
                    .orElseThrow(() -> new ResourceNotFoundException("Label", "id", idOrName));
        } catch (IllegalArgumentException ex) {
            labelToDelete = labelRepository.findByLabelName(idOrName)
                    .orElseThrow(() -> new ResourceNotFoundException("Label", "name", idOrName));
        }

        // Check if the label is used in any assignments
        long usageCount = assetLabelAssignmentRepository.countByLabel(labelToDelete);
        if (usageCount > 0) {
            throw new ConflictException("Label '" + labelToDelete.getLabelName() + "' cannot be deleted as it is currently assigned to " + usageCount + " asset(s).");
        }

        try {
            labelRepository.delete(labelToDelete);
            log.info("Deleted label: {}", labelToDelete.getLabelName());
        } catch (DataIntegrityViolationException e) {
            // This is a fallback, primary check is done by usageCount
            throw new ConflictException("Label '" + labelToDelete.getLabelName() + "' cannot be deleted due to existing references (e.g., assignments).");
        }
    }
} 