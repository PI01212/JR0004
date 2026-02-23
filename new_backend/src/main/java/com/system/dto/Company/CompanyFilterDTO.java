package com.system.dto.Company;

import lombok.Data;

@Data
public class CompanyFilterDTO {
    private String name;
    private String location; // 可通过职位反查
}
