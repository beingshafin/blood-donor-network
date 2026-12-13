package com.blooddonor.entity;

import jakarta.persistence.*;

/** A hospital. It can post blood requests only after an admin verifies it. */
@Entity
@Table(name = "hospitals")
@PrimaryKeyJoinColumn(name = "id")
public class Hospital extends User {

    @Column(nullable = false, length = 150)
    private String hospitalName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private District district;

    @Column(length = 250)
    private String address;

    @Column(nullable = false)
    private boolean verified = false;

    protected Hospital() { }

    public Hospital(String name, String email, String passwordHash, String phone,
                    String hospitalName, District district, String address) {
        super(name, email, passwordHash, phone, Role.HOSPITAL);
        this.hospitalName = hospitalName; this.district = district; this.address = address;
    }

    @Override public String getDashboardUrl() { return "/hospital/dashboard"; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
