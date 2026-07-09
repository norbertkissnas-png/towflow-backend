package com.towflow.repository;

import com.towflow.entity.Offer;
import com.towflow.entity.enums.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OfferRepository extends JpaRepository<Offer, UUID> {
    List<Offer> findByRequestId(UUID requestId);
    List<Offer> findByCompanyIdOrderByCreatedAtDesc(UUID companyId);
    Optional<Offer> findByRequestIdAndCompanyId(UUID requestId, UUID companyId);
    List<Offer> findByRequestIdAndStatus(UUID requestId, OfferStatus status);
}
