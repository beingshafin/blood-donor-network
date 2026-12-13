package com.blooddonor.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A hospital asking for blood of a group, in a district, by a date. */
@Entity
@Table(name = "blood_requests")
public class BloodRequest {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private BloodGroup bloodGroup;

    @Column(nullable = false)
    private int units;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Urgency urgency;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40)
    private District district;

    @Column(nullable = false)
    private LocalDate neededBy;

    @Column(length = 300)
    private String note;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.OPEN;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected BloodRequest() { }

    public BloodRequest(Hospital hospital, BloodGroup bloodGroup, int units, Urgency urgency,
                        District district, LocalDate neededBy, String note) {
        this.hospital = hospital; this.bloodGroup = bloodGroup; this.units = units;
        this.urgency = urgency; this.district = district; this.neededBy = neededBy; this.note = note;
    }

    public Long getId() { return id; }
    public Hospital getHospital() { return hospital; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public int getUnits() { return units; }
    public Urgency getUrgency() { return urgency; }
    public District getDistrict() { return district; }
    public LocalDate getNeededBy() { return neededBy; }
    public String getNote() { return note; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
