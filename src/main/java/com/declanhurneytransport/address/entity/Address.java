package com.declanhurneytransport.address.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "address")
public class Address {

// Primary key
@Id
@UuidGenerator
@Column(
    name = "id",
    nullable = false,
    updatable = false
)
private UUID id;
// Address lines
@Size(max = 255)
@jakarta.validation.constraints.NotBlank
@Column(
    name = "addressline1",
    nullable = false,
    length = 255
)
private String addressLine1;
@Size(max = 255)
@Column(
    name = "addressline2",
    length = 255
)
private String addressLine2;
// Geographic address details
@Size(max = 100)
@Column(name = "city", length = 100)
private String city;
@Size(max = 100)
@Column(name = "town", length = 100)
private String town;
@Size(max = 100)
@Column(name = "county", length = 100)
private String county;
@Size(max = 20)
@Column(name = "eircode", length = 20)
private String eircode;
@Size(max = 100)
@Column(name = "stateprovince", length = 100)
private String stateProvince;
@Size(max = 20)
@Column(name = "postalcode", length = 20)
private String postalCode;
@Size(min = 2, max = 2)
@Pattern(regexp = "[A-Z]{2}")
@Column(
    name = "countrycode",
    columnDefinition = "CHAR(2)"
)
private String countryCode;
// Geographic coordinates
@DecimalMin("-90.0")
@DecimalMax("90.0")
@Column(
    name = "latitude",
    precision = 9,
    scale = 6
)
private BigDecimal latitude;
@DecimalMin("-180.0")
@DecimalMax("180.0")
@Column(
    name = "longitude",
    precision = 9,
    scale = 6
)
private BigDecimal longitude;
// Constructors
protected Address() {
    // Required by JPA
}
public Address(String addressLine1) {
    this.addressLine1 = addressLine1;
}
// Getters and setters
public UUID getId() {
    return id;
}
public String getAddressLine1() {
    return addressLine1;
}
public void setAddressLine1(String addressLine1) {
    this.addressLine1 = addressLine1;
}
public String getAddressLine2() {
    return addressLine2;
}
public void setAddressLine2(String addressLine2) {
    this.addressLine2 = addressLine2;
}
public String getCity() {
    return city;
}
public void setCity(String city) {
    this.city = city;
}
public String getTown() {
    return town;
}
public void setTown(String town) {
    this.town = town;
}
public String getCounty() {
    return county;
}
public void setCounty(String county) {
    this.county = county;
}
public String getEircode() {
    return eircode;
}
public void setEircode(String eircode) {
    this.eircode = eircode;
}
public String getStateProvince() {
    return stateProvince;
}
public void setStateProvince(String stateProvince) {
    this.stateProvince = stateProvince;
}
public String getPostalCode() {
    return postalCode;
}
public void setPostalCode(String postalCode) {
    this.postalCode = postalCode;
}
public String getCountryCode() {
    return countryCode;
}
public void setCountryCode(String countryCode) {
    this.countryCode = countryCode;
}
public BigDecimal getLatitude() {
    return latitude;
}
public void setLatitude(BigDecimal latitude) {
    this.latitude = latitude;
}
public BigDecimal getLongitude() {
    return longitude;
}
public void setLongitude(BigDecimal longitude) {
    this.longitude = longitude;
}

}