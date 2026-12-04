package com.declanhurneytransport.driver.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(
    name = "\"driver\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_driver_employee_number",
            columnNames = "\"employeeNumber\""
        ),
        @UniqueConstraint(
            name = "uq_driver_licence_number",
            columnNames = "\"licenceNumber\""
        )
    }
)
public class Driver {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(
        name = "\"employeeNumber\"",
        nullable = false,
        length = 50
    )
    private String employeeNumber;
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"firstName\"",
        nullable = false,
        length = 100
    )
    private String firstName;
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"lastName\"",
        nullable = false,
        length = 100
    )
    private String lastName;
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
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"licenceNumber\"",
        nullable = false,
        length = 100
    )
    private String licenceNumber;
    @Column(name = "\"licenceExpiryDate\"")
    private LocalDate licenceExpiryDate;
    @Size(max = 50)
    @Column(name = "\"driverCategory\"", length = 50)
    private String driverCategory;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "driver_status"
    )
    private DriverStatus status = DriverStatus.ACTIVE;
    @Column(name = "\"hireDate\"")
    private LocalDate hireDate;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected Driver() {
        // Required by JPA.
    }
    public Driver(
        String employeeNumber,
        String firstName,
        String lastName,
        String licenceNumber
    ) {
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.licenceNumber = licenceNumber;
        this.status = DriverStatus.ACTIVE;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = DriverStatus.ACTIVE;
        }
    }
    public UUID getId() {
        return id;
    }
    public String getEmployeeNumber() {
        return employeeNumber;
    }
    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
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
    public String getLicenceNumber() {
        return licenceNumber;
    }
    public void setLicenceNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }
    public LocalDate getLicenceExpiryDate() {
        return licenceExpiryDate;
    }
    public void setLicenceExpiryDate(LocalDate licenceExpiryDate) {
        this.licenceExpiryDate = licenceExpiryDate;
    }
    public String getDriverCategory() {
        return driverCategory;
    }
    public void setDriverCategory(String driverCategory) {
        this.driverCategory = driverCategory;
    }
    public DriverStatus getStatus() {
        return status;
    }
    public void setStatus(DriverStatus status) {
        this.status = status;
    }
    public LocalDate getHireDate() {
        return hireDate;
    }
    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}