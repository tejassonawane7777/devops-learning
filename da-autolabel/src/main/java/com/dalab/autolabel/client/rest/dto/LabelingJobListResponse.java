package com.dalab.autolabel.client.rest.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Response DTO for listing auto-labeling jobs with pagination information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabelingJobListResponse {

    /**
     * List of job statuses for the current page.
     */
    private List<LabelingJobStatusResponse> jobs;

    /**
     * Current page number (0-indexed).
     */
    private int pageNumber;

    /**
     * Number of jobs per page.
     */
    private int pageSize;

    /**
     * Total number of jobs matching the criteria.
     */
    private long totalElements;

    /**
     * Total number of pages.
     */
    private int totalPages;

    /**
     * Indicates if this is the last page.
     */
    private boolean last;
} 