package com.towflow.dto;

import com.towflow.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Shared registration payload for both customers and companies.
 * `role` is restricted to CUSTOMER/COMPANY at the service layer —
 * nobody can self-register as ADMIN through this endpoint.
 */
public record RegisterUserDto(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank UserRole role,
        String phoneNumber,
        // populated only when role == COMPANY
        String companyName,
        String taxNumber
) {}
