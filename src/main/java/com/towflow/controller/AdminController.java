package com.towflow.controller;

import com.towflow.dto.TransportRequestResponseDto;
import com.towflow.entity.TowingCompany;
import com.towflow.entity.User;
import com.towflow.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/companies")
    public ResponseEntity<List<TowingCompany>> listCompanies() {
        return ResponseEntity.ok(adminService.getAllCompanies());
    }

    @GetMapping("/requests")
    public ResponseEntity<List<TransportRequestResponseDto>> listRequests() {
        return ResponseEntity.ok(adminService.getAllRequests());
    }

    @PostMapping("/users/{id}/disable")
    public ResponseEntity<Void> disableUser(@PathVariable UUID id) {
        adminService.disableUser(id);
        return ResponseEntity.noContent().build();
    }
}
