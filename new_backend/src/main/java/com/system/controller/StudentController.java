package com.system.controller;

import com.system.dto.StudentDTO.StuAddDTO;
import com.system.dto.StudentDTO.StuListDTO;
import com.system.dto.StudentDTO.StuUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StuService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/student")
@Validated
public class StudentController {

    @Autowired
    private StuService stuService;

    /**
     * 校验 Token 是否有效，并返回是否通过
     */
    private boolean isValidToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.replace("Bearer ", "");
        try {
            Claims claims = JwtUtil.parseJWT(token);
            return claims.getSubject() != null;
        } catch (Exception e) {
            log.warn("Token 验证失败: {}", e.getMessage());
            return false;
        }
    }

    // ========== 查询：分页 + 条件 ==========
    @PostMapping("/getStuList")
    public ResponseResult getStuList(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody StuListDTO stuListDTO) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return stuService.getStuList(stuListDTO);
    }

    // ========== 新增学生 ==========
    @PostMapping("/add")
    public ResponseResult addStudent(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody @Validated StuAddDTO stuAddDTO) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return stuService.addStudent(stuAddDTO);
    }

    // ========== 修改学生 ==========
    @PutMapping("/update")
    public ResponseResult updateStudent(@RequestHeader("Authorization") String authHeader,
                                        @RequestBody @Validated StuUpdateDTO stuUpdateDTO) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return stuService.updateStudent(stuUpdateDTO);
    }

    // ========== 删除学生（支持批量） ==========
    @DeleteMapping("/delete")
    public ResponseResult deleteStudents(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody List<Long> ids) {
        if (!isValidToken(authHeader)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "删除的学生ID列表不能为空");
        }
        return stuService.deleteStudents(ids);
    }
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<Student> students = stuService.list();
        // 可以只返回必要字段，如 id, name, number
        return ResponseResult.okResult(students);
    }


}


