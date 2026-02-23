package com.system.dto.StudentDTO;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StuListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private StuFilterDTO filterForm; // 查询条件
}
