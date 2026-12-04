package com.declanhurneytransport.customer.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.customer.repository.CustomerRepository;
import com.declanhurneytransport.customeruser.entity.CustomerUser;
import com.declanhurneytransport.customeruser.repository.CustomerUserRepository;

import com.declanhurneytransport.address.dto.AddressResponse;
import com.declanhurneytransport.address.entity.Address;
import com.declanhurneytransport.customer.dto.CustomerResponse;
import com.declanhurneytransport.customer.dto.CustomerUpdateRequest;

import com.declanhurneytransport.address.dto.AddressUpdateRequest;
import com.declanhurneytransport.address.repository.AddressRepository;


@Service
@Transactional(readOnly = true)
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final CustomerUserRepository customerUserRepository;
	private final AddressRepository addressRepository;

	public CustomerService(
	        CustomerRepository customerRepository,
	        CustomerUserRepository customerUserRepository,
	        AddressRepository addressRepository) {

	    this.customerRepository = customerRepository;
	    this.customerUserRepository = customerUserRepository;
	    this.addressRepository = addressRepository;
	}

	// -----------------------------------------
	// CUSTOMER PROFILE
	// -----------------------------------------

	public CustomerResponse getCustomerProfile(String username) {

		CustomerUser customerUser = customerUserRepository.findByUser_Username(username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"No customer profile associated with this user"));

		Customer customer = customerUser.getCustomer();

		return toCustomerResponse(customer);
	}
	// -----------------------------------------
	// UPDATE CUSTOMER PROFILE
	// -----------------------------------------

	@Transactional
	public CustomerResponse updateCustomerProfile(String username, CustomerUpdateRequest request) {

		// Find the customer account associated with the logged-in user.
		CustomerUser customerUser = customerUserRepository.findByUser_Username(username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"No customer profile associated with this user"));

		// Retrieve the associated customer.
		Customer customer = customerUser.getCustomer();

		// Update permitted customer fields.
		customer.setName(request.name().trim());

		customer.setLegalName(request.legalName());
		customer.setRegistrationNumber(request.registrationNumber());
		customer.setTaxNumber(request.taxNumber());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());
		customer.setNotes(request.notes());

		// Save changes to PostgreSQL.
		Customer updatedCustomer = customerRepository.save(customer);

		// Return the updated customer profile.
		return toCustomerResponse(updatedCustomer);
	}

	// -----------------------------------------
	// FIND ALL CUSTOMERS
	// -----------------------------------------

	public Page<Customer> findAll(Pageable pageable) {
		return customerRepository.findAll(pageable);
	}

	// -----------------------------------------
	// FIND CUSTOMER BY ID
	// -----------------------------------------

	public Customer findById(UUID id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
	}

	// -----------------------------------------
	// CREATE CUSTOMER
	// -----------------------------------------

	@Transactional
	public Customer create(Customer customer) {
		return customerRepository.save(customer);
	}

	// -----------------------------------------
	// UPDATE CUSTOMER
	// -----------------------------------------

	@Transactional
	public Customer update(UUID id, Customer updatedCustomer) {

		Customer existing = findById(id);

		// Copy permitted fields from updatedCustomer to existing.
		// We will implement the update rules separately.

		return customerRepository.save(existing);
	}

	// -----------------------------------------
	// DELETE CUSTOMER
	// -----------------------------------------

	@Transactional
	public void delete(UUID id) {
		Customer customer = findById(id);
		customerRepository.delete(customer);
	}

	// -----------------------------------------
	// MAP CUSTOMER TO CUSTOMER RESPONSE
	// -----------------------------------------

	private CustomerResponse toCustomerResponse(Customer customer) {

		Address address = customer.getBillingAddress();

		AddressResponse billingAddress = null;

		if (address != null) {

			billingAddress = new AddressResponse(address.getId(), address.getAddressLine1(), address.getAddressLine2(),
					address.getCity(), address.getTown(), address.getCounty(), address.getEircode(),
					address.getStateProvince(), address.getPostalCode(), address.getCountryCode(),
					address.getLatitude(), address.getLongitude());
		}

//		return new CustomerResponse(customer.getId(), customer.getCustomerNumber(), customer.getCustomerType().name(),
//				customer.getName(), customer.getLegalName(), customer.getRegistrationNumber(), customer.getTaxNumber(),
//				customer.getEmail(), customer.getPhone(), customer.getStatus().name(), customer.getDefaultCurrency(),
//				customer.getPaymentTerms(), customer.getCreditLimit(), customer.getNotes(), billingAddress, customer.getCreatedAt(),
//				customer.getUpdatedAt());
		
	    return new CustomerResponse (
	            customer.getId(),
	            customer.getCustomerNumber(),
	            customer.getCustomerType().name(),
	            customer.getName(),
	            customer.getLegalName(),
	            customer.getRegistrationNumber(),
	            customer.getTaxNumber(),
	            customer.getEmail(),
	            customer.getPhone(),
	            customer.getStatus().name(),
	            customer.getDefaultCurrency(),
	            customer.getPaymentTerms(),
	            customer.getCreditLimit(),
	            customer.getNotes(),
	            billingAddress,
	            customer.getCreatedAt(),
	            customer.getUpdatedAt()
	    );


	}
	// -----------------------------------------
	// UPDATE CUSTOMER BILLING ADDRESS
	// -----------------------------------------

	@Transactional
	public CustomerResponse updateCustomerBillingAddress(
	        String username,
	        AddressUpdateRequest request) {

	    // Find the authenticated customer's account.
	    CustomerUser customerUser = customerUserRepository
	            .findByUser_Username(username)
	            .orElseThrow(() -> new ResponseStatusException(
	                    HttpStatus.NOT_FOUND,
	                    "No customer profile associated with this user"
	            ));

	    // Retrieve the customer.
	    Customer customer = customerUser.getCustomer();

	    // Retrieve existing billing address or create a new one.
	    Address address = customer.getBillingAddress();

	    if (address == null) {
	        address = new Address(request.addressLine1().trim());
	    }

	    // Update address details.
	    address.setAddressLine1(request.addressLine1().trim());
	    address.setAddressLine2(request.addressLine2());
	    address.setCity(request.city());
	    address.setTown(request.town());
	    address.setCounty(request.county());
	    address.setEircode(request.eircode());
	    address.setStateProvince(request.stateProvince());
	    address.setPostalCode(request.postalCode());
	    address.setCountryCode(request.countryCode());

	    // Save the address.
	    Address savedAddress = addressRepository.save(address);

	    // Associate the address with the customer.
	    customer.setBillingAddress(savedAddress);

	    // Save the customer.
	    Customer updatedCustomer = customerRepository.save(customer);

	    // Return the updated customer profile.
	    return toCustomerResponse(updatedCustomer);
	}

}