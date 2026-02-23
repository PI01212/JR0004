package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.JobPosting.JobPostingAddDTO;
import com.system.dto.JobPosting.JobPostingListDTO;
import com.system.dto.JobPosting.JobPostingUpdateDTO;
import com.system.entity.Company;
import com.system.entity.JobPosting;
import com.system.entity.ResponseResult;
import com.system.mapper.JobPostingMapper;

import java.util.List;

public interface JobPostingService extends IService<JobPosting> {
    ResponseResult getJobPostingList(JobPostingListDTO dto);
    ResponseResult addJobPosting(JobPostingAddDTO dto);
    ResponseResult updateJobPosting(JobPostingUpdateDTO dto);
    ResponseResult deleteJobPostings(List<Long> ids);
    List<JobPosting> getActiveJobsByCompanyId(Long companyId);
    List<Company> recommendCompaniesByStudentId(Long studentId);
}