package com.towflow.dto;

import com.towflow.entity.enums.RequestStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateJobStatusDto(@NotNull RequestStatus newStatus) {}
