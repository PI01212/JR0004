package com.system.dto.JobPosting;

import lombok.Data;

@Data
public class JobPostingAddDTO {
    private Long companyId;
    private String title;
    private String description;
    private String location;
    private String salaryRange;
    private String jobType; // 全职/兼职/实习
    private Boolean isActive = true;
}