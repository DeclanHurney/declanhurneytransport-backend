package com.declanhurneytransport.customer.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.declanhurneytransport.customer.dto.CustomerResponse;
import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.customer.service.CustomerService;
import com.declanhurneytransport.customer.dto.CustomerUpdateRequest;

import com.declanhurneytransport.address.dto.AddressUpdateRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // -----------------------------------------
    // CUSTOMER PROFILE
    // -----------------------------------------

    @GetMapping("/me/profile")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public CustomerResponse getCustomerProfile(
            Authentication authentication) {

        return customerService.getCustomerProfile(
                authentication.getName()
        );
    }
 // -----------------------------------------
 // UPDATE CUSTOMER PROFILE
 // -----------------------------------------

 @PutMapping("/me/profile")
 @PreAuthorize("hasRole('CUSTOMER')")
 public CustomerResponse updateCustomerProfile(
         Authentication authentication,
         @Valid @RequestBody CustomerUpdateRequest request) {

     return customerService.updateCustomerProfile(
             authentication.getName(),
             request
     );
 }
    // -----------------------------------------
    // FIND ALL CUSTOMERS
    // ADMIN ONLY
    // -----------------------------------------

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<Customer> findAll(
            @PageableDefault(size = 20) Pageable pageable) {

        return customerService.findAll(pageable);
    }

    // -----------------------------------------
    // FIND CUSTOMER BY ID
    // ADMIN ONLY
    // -----------------------------------------

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Customer findById(@PathVariable UUID id) {

        return customerService.findById(id);
    }

    // -----------------------------------------
    // CREATE CUSTOMER
    // ADMIN ONLY
    // -----------------------------------------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Customer create(@Valid @RequestBody Customer customer) {

        return customerService.create(customer);
    }

    // -----------------------------------------
    // UPDATE CUSTOMER
    // ADMIN ONLY
    // -----------------------------------------

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Customer update(
            @PathVariable UUID id,
            @Valid @RequestBody Customer customer) {

        return customerService.update(id, customer);
    }

    // -----------------------------------------
    // DELETE CUSTOMER
    // ADMIN ONLY
    // -----------------------------------------

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {

        customerService.delete(id);
    }
    
 // -----------------------------------------
 // UPDATE CUSTOMER BILLING ADDRESS
 // -----------------------------------------

 @PutMapping("/me/billing-address")
 @PreAuthorize("hasRole('CUSTOMER')")
 public CustomerResponse updateCustomerBillingAddress(
         Authentication authentication,
         @Valid @RequestBody AddressUpdateRequest request) {

     return customerService.updateCustomerBillingAddress(
             authentication.getName(),
             request
     );
 }
}