package com.dalab.autoarchival.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * DTO for a paginated list of archival tasks.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivalTaskListResponse {
    private List<ArchivalTaskStatusDTO> tasks; // Using full status DTO for now
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;
    private boolean first;
    private int numberOfElements;

    public static ArchivalTaskListResponse fromPage(PageImpl<ArchivalTaskStatusDTO> page) {
        return ArchivalTaskListResponse.builder()
                .tasks(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .numberOfElements(page.getNumberOfElements())
                .build();
    }
} 