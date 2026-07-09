package com.towflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "towing_companies")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TowingCompany extends BaseEntity {

    /**
     * A company account is a User (role=COMPANY) plus this profile.
     * One-to-one, owning side here since towing_companies holds the FK.
     */
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "tax_number", nullable = false, length = 50)
    private String taxNumber;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "phone_number", length = 30)
    private String phoneNumber;

    /**
     * MVP: free-text service area (e.g. "Budapest, Pest county").
     * A real geo-search (radius/polygon) is a good candidate for a
     * later iteration once you introduce PostGIS or a maps API.
     */
    @Column(name = "service_area")
    private String serviceArea;

    @Builder.Default
    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "rating_count", nullable = false)
    private Integer ratingCount = 0;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}
