package com.tvm.DTO;

import com.tvm.model.Role;
import lombok.Data;

@Data

public class LoginDTO {

    private String email;
    private String password;
    private Role role;

}
