// com.system.dto.StudentDTO.StuUpdateDTO
package com.system.dto.StudentDTO;

import lombok.Data;

@Data
public class StuUpdateDTO {
    private Long id; // 必须提供 id
    private String studentNumber;
    private String studentName;
    private String account;
    private String email;
    private String phone;
    private String address;
    private Integer gender;
    private String college;
    private String major;
    private String className;
    private String educationLevel;
}