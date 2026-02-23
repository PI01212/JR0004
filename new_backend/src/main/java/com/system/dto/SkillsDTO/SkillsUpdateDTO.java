package com.system.dto.SkillsDTO;

import lombok.Data;


@Data
public class SkillsUpdateDTO {
    private Long id;

    private Long studentId;

    private String skillName;

    private String proficiencyLevel;

    private String certificate;
    private String description;
}


