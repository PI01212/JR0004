package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("company")
public class Company {

    @TableId(type = IdType.AUTO) // 或 IdType.AUTO，根据你的ID策略（雪花ID用 ASSIGN_ID）
    private Long id;

    // 企业名称
    private String name;

    // 企业地址
    private String address;

    // 联系电话
    private String phone;

    // 邮箱（可选）
    private String email;

    // 公司官网（可选）
    private String website;

    // 企业简介
    private String description;

    // 创建时间
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    // 更新时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    // 【非数据库字段】用于携带该企业的招聘职位列表（仅在业务层使用）
    @TableField(exist = false)
    private List<JobPosting> jobPostings;
}