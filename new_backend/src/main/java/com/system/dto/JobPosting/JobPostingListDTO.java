package com.system.dto.JobPosting;

import lombok.Data;

@Data
public class JobPostingListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private JobPostingFilterDTO filterForm = new JobPostingFilterDTO();
}