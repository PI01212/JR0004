package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Company.CompanyAddDTO;
import com.system.dto.Company.CompanyListDTO;
import com.system.dto.Company.CompanyUpdateDTO;
import com.system.entity.Company;
import com.system.entity.ResponseResult;

import java.util.List;

public interface CompanyService extends IService<Company> {
    ResponseResult getCompanyList(CompanyListDTO dto);
    ResponseResult addCompany(CompanyAddDTO dto);
    ResponseResult updateCompany(CompanyUpdateDTO dto);
    ResponseResult deleteCompanies(List<Long> ids);
    Company getCompanyWithJobs(Long companyId); // 获取企业+职位
}