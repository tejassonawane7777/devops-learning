package com.dalab.policyengine.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

// Add missing JPA criteria import
import jakarta.persistence.criteria.Predicate;

// Add missing entity imports
import com.dalab.policyengine.model.Policy;
import com.dalab.policyengine.model.PolicyStatus;

// Add missing DTO imports
import com.dalab.policyengine.dto.PolicyInputDTO;
import com.dalab.policyengine.dto.PolicyOutputDTO;
import com.dalab.policyengine.dto.PolicySummaryDTO;

// Add missing service imports
import com.dalab.policyengine.mapper.PolicyMapper;
import com.dalab.policyengine.repository.PolicyRepository;
import com.dalab.policyengine.common.ConflictException;
import com.dalab.policyengine.common.ResourceNotFoundException;

@Service
@Transactional
public class PolicyService implements IPolicyService {

    private static final Logger log = LoggerFactory.getLogger(PolicyService.class);

    private final PolicyRepository policyRepository;
    private final PolicyMapper policyMapper;

    @Autowired
    public PolicyService(PolicyRepository policyRepository, PolicyMapper policyMapper) {
        this.policyRepository = policyRepository;
        this.policyMapper = policyMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicySummaryDTO> getAllPolicies(Pageable pageable, String status, String nameContains) {
        Specification<Policy> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(status)) {
                try {
                    predicates.add(criteriaBuilder.equal(root.get("status"), PolicyStatus.valueOf(status.toUpperCase())));
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid policy status provided: {}", status);
                    // Option: throw bad request, or ignore filter, or return empty
                    // Returning empty for now by adding a certainly false predicate
                    predicates.add(criteriaBuilder.disjunction());
                }
            }
            if (StringUtils.hasText(nameContains)) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + nameContains.toLowerCase() + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return policyRepository.findAll(spec, pageable).map(policyMapper::toPolicySummaryDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyOutputDTO getPolicyById(UUID policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", "id", policyId.toString()));
        return policyMapper.toPolicyOutputDTO(policy);
    }

    @Override
    public PolicyOutputDTO createPolicy(PolicyInputDTO policyInputDTO, UUID creatorUserId) {
        policyRepository.findByName(policyInputDTO.getName()).ifPresent(p -> {
            throw new ConflictException("Policy with name '" + policyInputDTO.getName() + "' already exists.");
        });

        Policy policy = policyMapper.toPolicyEntity(policyInputDTO);
        policy.setCreatedByUserId(creatorUserId);
        // createdAt and updatedAt are set by @PrePersist

        Policy savedPolicy = policyRepository.save(policy);
        log.info("Created policy {} with id {}", savedPolicy.getName(), savedPolicy.getId());
        return policyMapper.toPolicyOutputDTO(savedPolicy);
    }

    @Override
    public PolicyOutputDTO updatePolicy(UUID policyId, PolicyInputDTO policyInputDTO, UUID updaterUserId) {
        Policy existingPolicy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", "id", policyId.toString()));

        // Check for name conflict if name is being changed
        if (!existingPolicy.getName().equals(policyInputDTO.getName())) {
            policyRepository.findByName(policyInputDTO.getName()).ifPresent(p -> {
                if (!p.getId().equals(existingPolicy.getId())) {
                    throw new ConflictException("Another policy with name '" + policyInputDTO.getName() + "' already exists.");
                }
            });
        }

        policyMapper.updatePolicyEntityFromInputDTO(existingPolicy, policyInputDTO);
        existingPolicy.setUpdatedByUserId(updaterUserId);
        // updatedAt is set by @PreUpdate

        Policy updatedPolicy = policyRepository.save(existingPolicy);
        log.info("Updated policy {} with id {}", updatedPolicy.getName(), updatedPolicy.getId());
        return policyMapper.toPolicyOutputDTO(updatedPolicy);
    }

    @Override
    public void deletePolicy(UUID policyId) {
        if (!policyRepository.existsById(policyId)) {
            throw new ResourceNotFoundException("Policy", "id", policyId.toString());
        }
        // Consider implications: what about active evaluations? Soft delete?
        // For now, direct delete.
        policyRepository.deleteById(policyId);
        log.info("Deleted policy with id {}", policyId);
    }
} 