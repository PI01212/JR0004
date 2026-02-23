package com.system.vo.SkillsVO;

import com.system.entity.Report;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkillsVOList {
    private Long id;
    private Long studentId;
    private String studentName;
    private String skillName;
    private String proficiencyLevel;
    private Long reportId;
    private String reportURL;
    private String certificate;
    private Date acquiredDate;
    private String educationLevel;

}