package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * 学生报告实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("report")
public class Report {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("student_id")
    private Long studentId;
    @TableField("report_url")
    private String reportURL;
    private Date updateTime;
}