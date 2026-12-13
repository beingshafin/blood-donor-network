package com.blooddonor.entity;

import jakarta.persistence.*;

/** Administrator account. No extra fields - it exists to show inheritance. */
@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "id")
public class Admin extends User {
    protected Admin() { }
    public Admin(String name, String email, String passwordHash, String phone) {
        super(name, email, passwordHash, phone, Role.ADMIN);
    }
    @Override public String getDashboardUrl() { return "/admin/dashboard"; }
}
