package com.fitness.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "email is required")
    @Email(message = "Invalid EMail format")
    private String email;

    @NotBlank(message = "Password must not be empty")
    @Size(min = 6, message = "must have at least of 6 chars")
    private String password;

    @NotBlank(message = "First name is required") // <-- ADDED FIX
    private String firstname;

    @NotBlank(message = "Last name is required") // <-- ADDED FIX
    private String lastname;
}