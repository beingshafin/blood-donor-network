package com.blooddonor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Abstract base class for every account (OOP: abstraction + inheritance).
 * JOINED inheritance: common fields live in "users", each subclass gets its
 * own table joined by the same id. Table is "users", never "user"
 * (USER is a reserved word in PostgreSQL).
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** BCrypt hash only - the plain password is never stored. */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected User() { } // JPA needs a no-arg constructor

    protected User(String name, String email, String passwordHash, String phone, Role role) {
        this.name = name; this.email = email; this.passwordHash = passwordHash;
        this.phone = phone; this.role = role;
    }

    /**
     * Polymorphism: each subclass says where its dashboard is.
     * The login success handler just calls user.getDashboardUrl().
     */
    public abstract String getDashboardUrl();

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
