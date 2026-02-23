package com.system.dto.Company;

import lombok.Data;

@Data
public class CompanyAddDTO {
    private String name;
    private String address;
    private String phone;
    private String email;
    private String website;
    private String description;
}