package com.dalab.autodelete.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * DTO for a paginated list of deletion task statuses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionTaskListResponse {
    private List<DeletionTaskStatusDTO> tasks;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private int numberOfElements;

    public static DeletionTaskListResponse fromPage(Page<DeletionTaskStatusDTO> page) {
        return DeletionTaskListResponse.builder()
                .tasks(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .numberOfElements(page.getNumberOfElements())
                .build();
    }
} 