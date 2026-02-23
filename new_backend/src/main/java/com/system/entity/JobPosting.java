package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("jobposting")
public class JobPosting {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 所属企业 ID
    private Long companyId;

    // 职位名称
    private String title;

    // 职位描述
    private String description;

    // 工作地点
    private String location;

    // 薪资范围（如 "10K-20K"）
    private String salaryRange;

    // 职位类型：全职/兼职/实习
    private String jobType;

    // 是否有效（是否仍在招聘）
    private Boolean isActive;

    // 创建时间
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    // 更新时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    @TableField(exist = false)
    private String companyName;
}