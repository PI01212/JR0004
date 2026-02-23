package com.system.controller;

import com.system.dto.JobPosting.JobPostingAddDTO;
import com.system.dto.JobPosting.JobPostingListDTO;
import com.system.dto.JobPosting.JobPostingUpdateDTO;
import com.system.entity.Company;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.JobPostingService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/job")
@Validated
public class JobPostingController {

    @Autowired
    private JobPostingService jobPostingService;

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
    public ResponseResult list(@RequestHeader("Authorization") String auth, @RequestBody JobPostingListDTO dto) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return jobPostingService.getJobPostingList(dto);
    }

    @PostMapping("/add")
    public ResponseResult add(@RequestHeader("Authorization") String auth, @RequestBody @Validated JobPostingAddDTO dto) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return jobPostingService.addJobPosting(dto);
    }

    @PutMapping("/update")
    public ResponseResult update(@RequestHeader("Authorization") String auth, @RequestBody @Validated JobPostingUpdateDTO dto) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return jobPostingService.updateJobPosting(dto);
    }

    @DeleteMapping("/delete")
    public ResponseResult delete(@RequestHeader("Authorization") String auth, @RequestBody List<Long> ids) {
        if (!isValidToken(auth)) return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        return jobPostingService.deleteJobPostings(ids);
    }
    @GetMapping("/recommend/companies/{studentId}")
    public ResponseResult recommendCompanies(@RequestHeader("Authorization") String auth,
                                             @PathVariable Long studentId) {
        if (!isValidToken(auth)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        if (studentId == null || studentId <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR);
        }

        List<Company> companies = jobPostingService.recommendCompaniesByStudentId(studentId);
        return ResponseResult.okResult(companies);
    }
}