package com.towflow.dto;

import com.towflow.entity.enums.ItemType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

/**
 * Input DTO for POST /api/requests. Bean Validation annotations here
 * are the "validate required fields before publishing" rule from the
 * spec — enforced automatically by @Valid in the controller.
 */
public record CreateTransportRequestDto(
        @NotBlank @Size(max = 500) String pickupAddress,
        @NotBlank @Size(max = 500) String destinationAddress,
        @NotNull @Future Instant transportDateTime,
        @NotNull ItemType itemType,
        @Size(max = 2000) String description,
        List<String> photoUrls // pre-uploaded via a separate file-upload endpoint
) {}
