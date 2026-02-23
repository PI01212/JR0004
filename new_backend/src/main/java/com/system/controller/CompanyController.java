package com.system.controller;

import com.system.dto.Company.CompanyAddDTO;
import com.system.dto.Company.CompanyListDTO;
import com.system.dto.Company.CompanyUpdateDTO;
import com.system.entity.Company;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.CompanyService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/company")
@Validated
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    private boolean isValidToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return false;
        try {
            Claims claims = JwtUtil.parseJWT(authHeader.substring(7));
            return claims.getSubject() != null;
        } catch (Exception e) {
            log.warn("Token invalid", e);
            return false;
        }
    }

    @PostMapping("/list")
    public ResponseResult list(@RequestHeader("Authorization") String auth, @RequestBody CompanyListDTO dto) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return companyService.getCompanyList(dto);
    }

    @PostMapping("/add")
    public ResponseResult add(@RequestHeader("Authorization") String auth, @RequestBody @Validated CompanyAddDTO dto) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return companyService.addCompany(dto);
    }

    @PutMapping("/update")
    public ResponseResult update(@RequestHeader("Authorization") String auth, @RequestBody @Validated CompanyUpdateDTO dto) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return companyService.updateCompany(dto);
    }

    @DeleteMapping("/delete")
    public ResponseResult delete(@RequestHeader("Authorization") String auth, @RequestBody List<Long> ids) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return companyService.deleteCompanies(ids);
    }
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<Company> companies = companyService.list();
        return ResponseResult.okResult(companies);
    }
}