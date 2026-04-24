package com.practice.demo.entity;


import jakarta.persistence.*;


import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.Lob;
import org.hibernate.annotations.JdbcTypeCode;

@Entity
public class UserProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private LocalDateTime updateAt;

    // Map as a LOB and explicitly request bytea column for PostgreSQL.
    // Combined with 'hibernate.jdbc.lob.non_contextual_creation=true' this maps as bytea and avoids OID.

//    @Lob
//    @Column(name = "profile_image", columnDefinition = "bytea")

    @Lob
    @JdbcTypeCode(Types.BINARY)
    @Column(name = "profile_image")
    private byte[] profileImage;
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserRegistrationEntity user;

    public UserProfileEntity() {
    }


    public UserProfileEntity(Long id, String firstName, String lastName, String email,String phoneNumber, LocalDate dateOfBirth, String gender, LocalDateTime updateAt, byte[] profileImage ,UserRegistrationEntity user) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.updateAt = updateAt;
        this.profileImage = profileImage;
        this.user = user;
    }
    String l = "nirmal-cooljbccdjdggbbpcdzdfpmj";

    public Long getId() {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {this.lastName = lastName;}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {this.phoneNumber = phoneNumber;}

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDateTime getUpdate() {
        return updateAt;
    }
    public void setUpdate(LocalDateTime update) {
        this.updateAt = update;
    }

    public UserRegistrationEntity getUser() {
        return user;
    }

    public byte[] getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(byte[] profileImage) {
        this.profileImage = profileImage;
    }

    public void setUser(UserRegistrationEntity user) {
        this.user = user;
    }
}
