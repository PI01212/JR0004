package com.system.service.impl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Company.CompanyAddDTO;
import com.system.dto.Company.CompanyListDTO;
import com.system.dto.Company.CompanyUpdateDTO;
import com.system.entity.Company;
import com.system.entity.JobPosting;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CompanyMapper;
import com.system.mapper.JobPostingMapper;
import com.system.service.CompanyService;
import com.system.service.JobPostingService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Service
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, Company> implements CompanyService {

    @Autowired
    private JobPostingMapper jobPostingMapper;

    @Override
    public ResponseResult getCompanyList(CompanyListDTO dto) {
        Page<Company> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<Company> qw = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getFilterForm().getName())) {
            qw.like(Company::getName, dto.getFilterForm().getName().trim());
        }

        this.page(page, qw);

        // 为每个企业加载其有效职位（使用 JobPostingMapper）
        List<Company> records = page.getRecords();
        records.forEach(company -> {
            List<JobPosting> jobs = jobPostingMapper.selectList(
                    new LambdaQueryWrapper<JobPosting>()
                            .eq(JobPosting::getCompanyId, company.getId())
                            .eq(JobPosting::getIsActive, true)
            );
            company.setJobPostings(jobs);
        });

        PageVo pageVo = new PageVo(records, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addCompany(CompanyAddDTO dto) {
        if (this.lambdaQuery().eq(Company::getName, dto.getName()).exists()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "企业名称已存在");
        }

        Company company = BeanCopyUtils.copyBean(dto, Company.class);
        company.setCreateTime(new Date());
        boolean saved = this.save(company);
        return saved ? ResponseResult.okResult("企业添加成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult updateCompany(CompanyUpdateDTO dto) {
        Company existing = this.getById(dto.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 检查名称是否被其他企业占用
        boolean nameExists = this.lambdaQuery()
                .ne(Company::getId, dto.getId())
                .eq(Company::getName, dto.getName())
                .exists();
        if (nameExists) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "企业名称已被占用");
        }

        Company updated = BeanCopyUtils.copyBean(dto, Company.class);
        updated.setUpdateTime(new Date());
        updated.setId(dto.getId());
        boolean success = this.updateById(updated);
        return success ? ResponseResult.okResult("更新成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult deleteCompanies(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "请选择要删除的企业");
        }
        // 可选：检查是否有职位关联，禁止删除（或级联删除）
        boolean removed = this.removeByIds(ids);
        return removed ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public Company getCompanyWithJobs(Long companyId) {
        Company company = this.getById(companyId);
        if (company != null) {
            List<JobPosting> jobs = jobPostingMapper.selectList(
                    new LambdaQueryWrapper<JobPosting>()
                            .eq(JobPosting::getCompanyId, companyId)
                            .eq(JobPosting::getIsActive, true)
            );
            company.setJobPostings(jobs);
        }
        return company;
    }
}