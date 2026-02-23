package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("student_skills")
public class StudentSkills {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private String skillName;
    private String proficiencyLevel;
    private String certificate;
    private Date acquiredDate;
    private String description;

    @TableField("report_id")
    private Long reportId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}