package com.system.dto.JobPosting;

import lombok.Data;

@Data
public class JobPostingUpdateDTO {
    private Long id;
    private Long companyId;
    private String title;
    private String description;
    private String location;
    private String salaryRange;
    private String jobType;
    private Boolean isActive;
}
