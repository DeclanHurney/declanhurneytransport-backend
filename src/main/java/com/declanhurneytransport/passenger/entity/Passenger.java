package com.declanhurneytransport.passenger.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name = "\"passenger\"")
public class Passenger {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 100)
    @Column(name = "\"firstName\"", nullable = false, length = 100)
    private String firstName;
    @NotBlank
    @Size(max = 100)
    @Column(name = "\"lastName\"", nullable = false, length = 100)
    private String lastName;
    @Size(max = 50)
    @Column(name = "title", length = 50)
    private String title;
    @Email
    @Size(max = 255)
    @Column(name = "email", length = 255)
    private String email;
    @Size(max = 50)
    @Column(name = "phone", length = 50)
    private String phone;
    @Size(max = 50)
    @Column(name = "mobile", length = 50)
    private String mobile;
    @Column(name = "\"dateOfBirth\"")
    private LocalDate dateOfBirth;
    @Size(max = 100)
    @Column(name = "nationality", length = 100)
    private String nationality;
    @Column(name = "\"specialRequirements\"", columnDefinition = "TEXT")
    private String specialRequirements;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected Passenger() {
        // Required by JPA.
    }
    public Passenger(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
    public UUID getId() {
        return id;
    }
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    public String getNationality() {
        return nationality;
    }
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }
    public String getSpecialRequirements() {
        return specialRequirements;
    }
    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}