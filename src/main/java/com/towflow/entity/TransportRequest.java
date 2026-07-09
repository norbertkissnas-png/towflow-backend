package com.towflow.entity;

import com.towflow.entity.enums.ItemType;
import com.towflow.entity.enums.RequestStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "transport_requests")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(name = "pickup_address", nullable = false, length = 500)
    private String pickupAddress;

    @Column(name = "destination_address", nullable = false, length = 500)
    private String destinationAddress;

    @Column(name = "transport_date_time", nullable = false)
    private Instant transportDateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 50)
    private ItemType itemType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 30)
    private RequestStatus status = RequestStatus.DRAFT;

    /**
     * The offer that was accepted for this request, if any. Nullable —
     * most requests won't have one until the customer picks a winner.
     * Kept as its own FK (rather than deriving "the accepted offer" by
     * scanning the offers list every time) because it's read constantly
     * (every request detail view) and written exactly once.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accepted_offer_id")
    private Offer acceptedOffer;

    @Builder.Default
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RequestPhoto> photos = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Offer> offers = new ArrayList<>();

    public void addPhoto(RequestPhoto photo) {
        photos.add(photo);
        photo.setRequest(this);
    }
}
