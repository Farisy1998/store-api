package com.springboot.dtos;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Email should required")
    @Email
    private String email;

    @NotBlank(message = "Password should be required")
    private String password;
}
