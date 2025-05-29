package com.dalab.autolabel.repository;

import com.dalab.autolabel.entity.LabelingFeedbackEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the {@link LabelingFeedbackEntity} entity.
 */
@Repository
public interface LabelingFeedbackRepository extends JpaRepository<LabelingFeedbackEntity, String> {

    List<LabelingFeedbackEntity> findByAssetId(String assetId);
    List<LabelingFeedbackEntity> findByLabelingJobId(String labelingJobId);
    List<LabelingFeedbackEntity> findByUserId(String userId);

} 