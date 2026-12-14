package com.blooddonor.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A blood donor. Inherits id/name/email/etc. from User. */
@Entity
@Table(name = "donors")
@PrimaryKeyJoinColumn(name = "id")
public class Donor extends User {

    /** A donor must wait this many days between donations. */
    public static final int MIN_DAYS_BETWEEN_DONATIONS = 90;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private District district;

    @Column(length = 100)
    private String area;

    @Column(length = 10)
    private String gender;

    /** Null means "never donated" - such a donor is always eligible. */
    private LocalDate lastDonationDate;

    @Column(nullable = false)
    private boolean available = true;

    protected Donor() { }

    public Donor(String name, String email, String passwordHash, String phone,
                 BloodGroup bloodGroup, District district, String area) {
        super(name, email, passwordHash, phone, Role.DONOR);
        this.bloodGroup = bloodGroup; this.district = district; this.area = area;
    }

    @Override public String getDashboardUrl() { return "/donor/dashboard"; }

    /** Encapsulated eligibility rule: available AND 90+ days since last donation. */
    public boolean isEligibleNow() {
        return available && (lastDonationDate == null
                || !lastDonationDate.isAfter(LocalDate.now().minusDays(MIN_DAYS_BETWEEN_DONATIONS)));
    }

    /** 0 if eligible now, otherwise how many more days to wait. */
    public long daysUntilEligible() {
        if (lastDonationDate == null) return 0;
        long waited = ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now());
        return Math.max(0, MIN_DAYS_BETWEEN_DONATIONS - waited);
    }

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }
    public String getArea() { return area; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public void setArea(String area) { this.area = area; }
    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
