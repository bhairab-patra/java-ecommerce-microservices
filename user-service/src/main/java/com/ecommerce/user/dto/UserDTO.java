package com.ecommerce.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

public class UserDTO {

    // ─── Register Request ───
    @Getter 
    @Setter 
    @NoArgsConstructor 
    @AllArgsConstructor 
    @Builder

    public static class RegisterRequest {
        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        private String phone;
        private String addressLine;
        private String city;
        private String state;
        private String zipCode;
        private String country;
    }

    // ─── Update Request ───
    @Getter 
    @Setter 
    @NoArgsConstructor 
    @AllArgsConstructor 
    @Builder
    public static class UpdateRequest {
        private String firstName;
        private String lastName;
        private String phone;
        private String addressLine;
        private String city;
        private String state;
        private String zipCode;
        private String country;
    }

    // ─── Login Request ───
    @Getter 
    @Setter 
    @NoArgsConstructor 
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank private String email;
        @NotBlank private String password;
    }

    // ─── Response ───
    @Getter 
    @Setter 
    @NoArgsConstructor 
    @AllArgsConstructor 
    @Builder
    public static class Response {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String addressLine;
        private String city;
        private String state;
        private String zipCode;
        private String country;
        private String role;
        private LocalDateTime createdAt;
    }
}
