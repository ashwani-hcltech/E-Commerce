package com.practice.demo.entity;

import jakarta.persistence.*;

import java.time.Instant;
@Entity
@Table(name = "RefreshToken")
public class RefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Instant getExpiry() {
        return expiry;
    }

    public void setExpiry(Instant expiry) {
        this.expiry = expiry;
    }

    public UserRegistrationEntity getUserRegistration() {
        return user;
    }

    public void setUserRegistration(UserRegistrationEntity userRegistration) {
        this.user = userRegistration;
    }

    public RefreshTokenEntity(Long id, String refreshToken, Instant expiry, UserRegistrationEntity user) {
        Id = id;
        this.refreshToken = refreshToken;
        this.expiry = expiry;
        this.user = user;
    }

    private String refreshToken;

    public RefreshTokenEntity() {
    }

    private Instant expiry;

    @OneToOne
    private UserRegistrationEntity user;

    public UserRegistrationEntity getUser() {
        return user;
    }

    public void setUser(UserRegistrationEntity user) {
        this.user = user;
    }
}
