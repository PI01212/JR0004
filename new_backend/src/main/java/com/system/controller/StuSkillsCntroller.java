package com.system.controller;

import com.system.dto.SkillsDTO.SkillsAddDTO;
import com.system.dto.SkillsDTO.SkillsListDTO;
import com.system.dto.SkillsDTO.SkillsUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StuSkillService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/skills")
@Validated
public class StuSkillsCntroller {
    @Autowired
    private StuSkillService stuSkillService;
    @PostMapping("/getSkillsList")
    public ResponseResult getStuSkillsList(@RequestHeader("Authorization") String authHeader, @RequestBody SkillsListDTO skillsListDTO) {
//校验token看看是否有权限
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null; // 解析 Token
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject(); // 获取 UserId (subject 存的 userId)
            //判断是否合法
            if (userId == null) {
                //无权限
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return stuSkillService.getStuSkillsList(skillsListDTO);
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @GetMapping("/getReportInfo")
    public ResponseResult getReportInfo(@RequestHeader("Authorization") String authHeader) {
//校验token看看是否有权限
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null; // 解析 Token
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject(); // 获取 UserId (subject 存的 userId)
            //判断是否合法
            if (userId == null) {
                //无权限
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return stuSkillService.getReportInfo();
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @PostMapping("/add")
    public ResponseResult addSkill(@RequestHeader("Authorization") String authHeader,
                                   @RequestBody @Validated SkillsAddDTO dto) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return stuSkillService.addSkill(dto);
    }

    @PutMapping("/update")
    public ResponseResult updateSkill(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody @Validated SkillsUpdateDTO dto) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return stuSkillService.updateSkill(dto);
    }

    @DeleteMapping("/delete")
    public ResponseResult deleteSkills(@RequestHeader("Authorization") String authHeader,
                                       @RequestBody List<Long> ids) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return stuSkillService.deleteSkills(ids);
    }

    // 提取 token 验证方法（避免重复）
    private boolean isValidToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.substring(7); // "Bearer ".length() = 7
        try {
            Claims claims = JwtUtil.parseJWT(token);
            return claims.getSubject() != null;
        } catch (Exception e) {
            log.warn("Token 验证失败: {}", e.getMessage());
            return false;
        }
    }



}
