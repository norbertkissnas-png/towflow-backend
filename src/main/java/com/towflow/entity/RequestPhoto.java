package com.towflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "request_photos")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestPhoto extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private TransportRequest request;

    /**
     * MVP stores a URL (e.g. from S3/Cloud Storage after a pre-signed
     * upload), not the binary itself — keeps the DB small and fast,
     * and file storage is a separate concern from the data model.
     */
    @Column(name = "file_url", nullable = false, length = 1000)
    private String fileUrl;
}
