package com.dalab.autolabel.mapper;

import com.dalab.autolabel.client.rest.dto.LabelingJobStatusResponse;
import com.dalab.autolabel.client.rest.dto.LabelingJobListResponse;
import com.dalab.autolabel.entity.LabelingJobEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LabelingJobMapper {

    LabelingJobMapper INSTANCE = Mappers.getMapper(LabelingJobMapper.class);

    @Mapping(source = "jobId", target = "jobId")
    LabelingJobStatusResponse toStatusResponse(LabelingJobEntity entity);

    List<LabelingJobStatusResponse> toStatusResponseList(List<LabelingJobEntity> entities);

    default LabelingJobListResponse toJobListResponse(Page<LabelingJobEntity> page) {
        if (page == null) {
            return null;
        }
        return LabelingJobListResponse.builder()
                .jobs(toStatusResponseList(page.getContent()))
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
    // Add mappings from LabelingJobRequest to LabelingJobEntity if needed for creation
    // Add mappings from LabelingFeedbackRequest to LabelingFeedbackEntity
} 