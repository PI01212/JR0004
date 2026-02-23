// com.system.dto.StudentDTO.StuAddDTO
package com.system.dto.StudentDTO;

import lombok.Data;

@Data
public class StuAddDTO {
    private String studentNumber;
    private String studentName;
    private String account;
    private String password; // 前端传明文，后端加密
    private String email;
    private String phone;
    private String address;
    private Integer gender;
    private String college;
    private String major;
    private String className;
    private String educationLevel;
}