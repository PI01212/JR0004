package com.system.dto.SkillsDTO;

import lombok.Data;


@Data
public class SkillsAddDTO {
    private Long studentId;

    private String skillName;

    private String proficiencyLevel;

    private String certificate;
    private String description;
}


