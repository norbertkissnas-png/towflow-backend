package com.towflow.repository;

import com.towflow.entity.TowingCompany;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TowingCompanyRepository extends JpaRepository<TowingCompany, UUID> {
    Optional<TowingCompany> findByUserId(UUID userId);
}
