package com.blooddonor.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/** One completed donation. Request is nullable (donations can happen off-system). */
@Entity
@Table(name = "donations")
public class Donation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_id", nullable = false)
    private Donor donor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private BloodRequest request;

    @Column(nullable = false)
    private LocalDate donationDate;

    protected Donation() { }

    public Donation(Donor donor, BloodRequest request, LocalDate donationDate) {
        this.donor = donor; this.request = request; this.donationDate = donationDate;
    }

    public Long getId() { return id; }
    public Donor getDonor() { return donor; }
    public BloodRequest getRequest() { return request; }
    public LocalDate getDonationDate() { return donationDate; }
}
