package com.system.dto.Company;

import lombok.Data;

@Data
public class CompanyListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private CompanyFilterDTO filterForm = new CompanyFilterDTO();
}