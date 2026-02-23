package com.system.dto.SkillsDTO;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SkillsListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private SkillsFilterDTO filterForm; // 查询条件
}
