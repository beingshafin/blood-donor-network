package com.blooddonor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A donor clicking "I can donate" on a request. Unique per (request, donor). */
@Entity
@Table(name = "request_responses",
       uniqueConstraints = @UniqueConstraint(columnNames = {"request_id", "donor_id"}))
public class RequestResponse {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private BloodRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_id", nullable = false)
    private Donor donor;

    @Column(nullable = false)
    private LocalDateTime respondedAt = LocalDateTime.now();

    protected RequestResponse() { }

    public RequestResponse(BloodRequest request, Donor donor) {
        this.request = request; this.donor = donor;
    }

    public Long getId() { return id; }
    public BloodRequest getRequest() { return request; }
    public Donor getDonor() { return donor; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
}
