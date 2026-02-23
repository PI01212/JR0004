package com.system.vo.StuVO;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StuVoList {
    private Long id;

    // 学号（唯一）
    private String studentNumber;

    // 学生姓名
    private String studentName;

    // 账号昵称
    private String account;
    // 联系方式
    private String email;
    private String phone;
    private String address;
    // 个人信息
    private Integer gender;
    // 学业信息
    private Date enrollmentDate;
    private String college;
    private String major;
    private String className;
    private Integer status;
    private String educationLevel;

    // 时间字段
//    private Date createTime;
//    private Date updateTime;
}
