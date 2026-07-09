package com.towflow.dto;

import com.towflow.entity.enums.OfferStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OfferResponseDto(
        UUID id,
        UUID requestId,
        UUID companyId,
        String companyName,
        BigDecimal price,
        String currency,
        Instant estimatedArrivalTime,
        String message,
        OfferStatus status,
        Instant createdAt
) {}
