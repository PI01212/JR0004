package com.system.vo.SkillsVO;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Date;

@Data
public class ReportInfoVO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String educationLevel;
    private String skillName;
    private String proficiencyLevel;
    private String certificate;
    private Date acquiredDate;
    private String description;
    private Long reportId;
    private String reportURL;
    private String reportName;
    private Date generateDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}