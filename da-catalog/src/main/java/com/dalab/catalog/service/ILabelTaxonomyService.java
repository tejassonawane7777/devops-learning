package com.dalab.catalog.service;

import com.dalab.catalog.dto.TaxonomyLabelDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ILabelTaxonomyService {

    Page<TaxonomyLabelDTO> getAllLabels(Pageable pageable, String category, String nameContains);

    TaxonomyLabelDTO getLabelByIdOrName(String idOrName);

    TaxonomyLabelDTO createLabel(TaxonomyLabelDTO labelDTO, UUID creatorUserId);

    TaxonomyLabelDTO updateLabel(String idOrName, TaxonomyLabelDTO labelDTO, UUID updaterUserId);

    void deleteLabel(String idOrName); // Consider implications: what happens to assets with this label?
} 