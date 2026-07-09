package com.towflow.controller;

import com.towflow.dto.CreateTransportRequestDto;
import com.towflow.dto.TransportRequestResponseDto;
import com.towflow.entity.User;
import com.towflow.service.TransportRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Customer-only endpoints. @PreAuthorize enforces the business rule
 * "only customers can create transport requests" at the HTTP boundary —
 * a company or admin JWT gets a 403 before any service code runs.
 */
@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class TransportRequestController {

    private final TransportRequestService requestService;

    @PostMapping
    public ResponseEntity<TransportRequestResponseDto> create(
            @Valid @RequestBody CreateTransportRequestDto dto,
            @AuthenticationPrincipal User customer) {
        return ResponseEntity.ok(requestService.createRequest(customer, dto));
    }

    @GetMapping("/my")
    public ResponseEntity<List<TransportRequestResponseDto>> myRequests(
            @AuthenticationPrincipal User customer) {
        return ResponseEntity.ok(requestService.getMyRequests(customer));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportRequestResponseDto> getOne(
            @PathVariable UUID id,
            @AuthenticationPrincipal User customer) {
        return ResponseEntity.ok(requestService.getOwnedRequest(customer, id));
    }

    @PostMapping("/{id}/accept-offer/{offerId}")
    public ResponseEntity<TransportRequestResponseDto> acceptOffer(
            @PathVariable UUID id,
            @PathVariable UUID offerId,
            @AuthenticationPrincipal User customer) {
        return ResponseEntity.ok(requestService.acceptOffer(customer, id, offerId));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<TransportRequestResponseDto> cancel(
            @PathVariable UUID id,
            @AuthenticationPrincipal User customer) {
        return ResponseEntity.ok(requestService.cancelRequest(customer, id));
    }
}
