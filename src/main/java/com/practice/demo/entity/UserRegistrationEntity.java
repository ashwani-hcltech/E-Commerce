package com.practice.demo.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(
        name = "UserRegistration",
        indexes = {
                @Index(name = "idx_user_email", columnList = "email") // ✅ index for faster search
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_email", columnNames = "email") // ✅ ensures unique email
        }
)
public class UserRegistrationEntity {

    @Id
    private String id;

    private String email;

    private String password;
    private LocalDateTime created_at;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserProfileEntity profile;

    public UserRegistrationEntity() {
    }

    public UserRegistrationEntity(String id, String email, String password, UserProfileEntity profile, LocalDateTime created_at) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.profile = profile;
        this.created_at = created_at;
    }

    public UserRegistrationEntity(String id, String email, String password) {
        this.id = id;
        this.email = email;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserProfileEntity getProfile() {
        return profile;
    }

    public void setProfile(UserProfileEntity profile) {
        this.profile = profile;

    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }
}
