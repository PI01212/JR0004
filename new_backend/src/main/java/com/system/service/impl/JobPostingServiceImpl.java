package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.JobPosting.JobPostingAddDTO;
import com.system.dto.JobPosting.JobPostingFilterDTO;
import com.system.dto.JobPosting.JobPostingListDTO;
import com.system.dto.JobPosting.JobPostingUpdateDTO;
import com.system.entity.Company;
import com.system.entity.JobPosting;
import com.system.entity.ResponseResult;
import com.system.entity.StudentSkills;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CompanyMapper;
import com.system.mapper.JobPostingMapper;
import com.system.mapper.StuSkillMapper;
import com.system.service.CompanyService;
import com.system.service.JobPostingService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobPostingServiceImpl extends ServiceImpl<JobPostingMapper, JobPosting> implements JobPostingService {

    @Autowired
    private CompanyMapper companyMapper;
    @Autowired
    private StuSkillMapper stuSkillMapper;

    @Override
    public ResponseResult getJobPostingList(JobPostingListDTO dto) {
        Page<JobPosting> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<JobPosting> qw = new LambdaQueryWrapper<>();

        var filter = dto.getFilterForm();
        if (filter.getCompanyId() != null) {
            qw.eq(JobPosting::getCompanyId, filter.getCompanyId());
        }
        if (StringUtils.hasText(filter.getTitle())) {
            qw.like(JobPosting::getTitle, filter.getTitle().trim());
        }
        if (StringUtils.hasText(filter.getLocation())) {
            qw.like(JobPosting::getLocation, filter.getLocation().trim());
        }
        if (filter.getIsActive() != null) {
            qw.eq(JobPosting::getIsActive, filter.getIsActive());
        }

        qw.orderByDesc(JobPosting::getCreateTime);
        this.page(page, qw);

        // 关联企业名称（使用 CompanyMapper）
        List<JobPosting> records = page.getRecords();
        records.forEach(job -> {
            Company company = companyMapper.selectById(job.getCompanyId());
            if (company != null) {
                job.setCompanyName(company.getName());
            }
        });

        PageVo pageVo = new PageVo(records, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addJobPosting(JobPostingAddDTO dto) {
        if (companyMapper.selectById(dto.getCompanyId()) == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "企业不存在");
        }
        JobPosting job = BeanCopyUtils.copyBean(dto, JobPosting.class);
        job.setCreateTime(new Date());
        boolean saved = this.save(job);
        return saved ? ResponseResult.okResult("职位发布成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult updateJobPosting(JobPostingUpdateDTO dto) {
        JobPosting existing = this.getById(dto.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        if (companyMapper.selectById(dto.getCompanyId()) == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "企业不存在");
        }
        JobPosting updated = BeanCopyUtils.copyBean(dto, JobPosting.class);
        updated.setUpdateTime(new Date());
        updated.setId(dto.getId());
        boolean success = this.updateById(updated);
        return success ? ResponseResult.okResult("更新成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult deleteJobPostings(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "请选择要删除的职位");
        }
        boolean removed = this.removeByIds(ids);
        return removed ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public List<JobPosting> getActiveJobsByCompanyId(Long companyId) {
        return this.lambdaQuery()
                .eq(JobPosting::getCompanyId, companyId)
                .eq(JobPosting::getIsActive, true)
                .list();
    }
    @Override
    public List<Company> recommendCompaniesByStudentId(Long studentId) {
        // 1. 获取学生的所有技能名称（非空、去重、转小写）
        List<StudentSkills> skills = stuSkillMapper.selectList(
                new LambdaQueryWrapper<StudentSkills>()
                        .eq(StudentSkills::getStudentId, studentId)
                        .isNotNull(StudentSkills::getSkillName)
        );

        if (skills.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> skillKeywords = skills.stream()
                .map(StudentSkills::getSkillName)
                .filter(StringUtils::hasText)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (skillKeywords.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 构建职位查询条件：title 或 description 包含任一技能关键词
        LambdaQueryWrapper<JobPosting> jobQw = new LambdaQueryWrapper<>();
        jobQw.eq(JobPosting::getIsActive, true);

        // 动态拼接 OR 条件：(title LIKE '%java%' OR description LIKE '%java%') ...
        jobQw.and(wrapper -> {
            boolean first = true;
            for (String keyword : skillKeywords) {
                if (first) {
                    wrapper.like(JobPosting::getTitle, keyword)
                            .or()
                            .like(JobPosting::getDescription, keyword);
                    first = false;
                } else {
                    wrapper.or().like(JobPosting::getTitle, keyword)
                            .or()
                            .like(JobPosting::getDescription, keyword);
                }
            }
        });

        List<JobPosting> matchedJobs = this.list(jobQw);

        if (matchedJobs.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 提取公司 ID 并去重
        Set<Long> companyIds = matchedJobs.stream()
                .map(JobPosting::getCompanyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 4. 查询公司信息
        return companyMapper.selectBatchIds(companyIds);
    }
}