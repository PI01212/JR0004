package com.system.dto.JobPosting;

import lombok.Data;

@Data
public
class JobPostingFilterDTO {
    private String title;
    private String location;
    private Long companyId;
    private Boolean isActive;
}
