package com.towflow.dto;

import com.towflow.entity.enums.ItemType;
import com.towflow.entity.enums.RequestStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TransportRequestResponseDto(
        UUID id,
        UUID customerId,
        String pickupAddress,
        String destinationAddress,
        Instant transportDateTime,
        ItemType itemType,
        String description,
        RequestStatus status,
        List<String> photoUrls,
        int offerCount,
        UUID acceptedOfferId,
        Instant createdAt,
        Instant updatedAt
) {}
