package com.towflow.repository;

import com.towflow.entity.TransportRequest;
import com.towflow.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TransportRequestRepository extends JpaRepository<TransportRequest, UUID> {

    List<TransportRequest> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    /**
     * "Open requests" a company can browse: published or already-collecting
     * offers, and not yet decided. This is the query behind
     * GET /api/company/requests/open — keeping the definition of "open"
     * here (not duplicated in the service) avoids it drifting out of sync.
     */
    @Query("""
        SELECT r FROM TransportRequest r
        WHERE r.status IN (com.towflow.entity.enums.RequestStatus.PUBLISHED,
                            com.towflow.entity.enums.RequestStatus.OFFERS_RECEIVED)
        ORDER BY r.transportDateTime ASC
        """)
    List<TransportRequest> findOpenRequests();

    List<TransportRequest> findByStatus(RequestStatus status);
}
