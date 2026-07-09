package com.towflow.dto;

import com.towflow.entity.enums.UserRole;

import java.util.UUID;

public record AuthResponseDto(String token, UUID userId, String name, UserRole role) {}
