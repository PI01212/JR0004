package com.system.dto.UserDTO;

import lombok.Data;

@Data
public class UserFilterDTO {
    private Long id;
    private String username;
    private String email;
    private String address;

}
