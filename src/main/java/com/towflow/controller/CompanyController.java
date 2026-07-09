package com.towflow.controller;

import com.towflow.dto.CreateOfferDto;
import com.towflow.dto.OfferResponseDto;
import com.towflow.dto.TransportRequestResponseDto;
import com.towflow.dto.UpdateJobStatusDto;
import com.towflow.entity.User;
import com.towflow.service.OfferService;
import com.towflow.service.TransportRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
@PreAuthorize("hasRole('COMPANY')")
public class CompanyController {

    private final TransportRequestService requestService;
    private final OfferService offerService;

    @GetMapping("/requests/open")
    public ResponseEntity<List<TransportRequestResponseDto>> openRequests() {
        return ResponseEntity.ok(requestService.getOpenRequests());
    }

    @PostMapping("/requests/{id}/offers")
    public ResponseEntity<OfferResponseDto> sendOffer(
            @PathVariable UUID id,
            @Valid @RequestBody CreateOfferDto dto,
            @AuthenticationPrincipal User companyUser) {
        return ResponseEntity.ok(offerService.sendOffer(companyUser, id, dto));
    }

    @GetMapping("/offers")
    public ResponseEntity<List<OfferResponseDto>> myOffers(@AuthenticationPrincipal User companyUser) {
        return ResponseEntity.ok(offerService.getOffersForCompany(companyUser));
    }

    @PostMapping("/jobs/{id}/status")
    public ResponseEntity<TransportRequestResponseDto> updateJobStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateJobStatusDto dto,
            @AuthenticationPrincipal User companyUser) {
        return ResponseEntity.ok(requestService.updateJobStatus(companyUser, id, dto.newStatus()));
    }
}
