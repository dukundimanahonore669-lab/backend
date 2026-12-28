
package com.erk.erk_backend.controller;

import com.erk.erk_backend.entity.Customer;
import com.erk.erk_backend.repository.CustomerRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/customers")

public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Add a new customer
    @PostMapping
    public Customer createCustomer(@RequestBody Customer customer) {
        return customerRepository.save(customer);
    }

    // Get all customers
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(
            @PathVariable Long id) {

        return customerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

@PutMapping("/{id}")
public ResponseEntity<Customer> updateCustomer(
        @PathVariable Long id,
        @RequestBody Customer updatedCustomer) {

    return customerRepository.findById(id)
            .map(customer -> {
                customer.setFullName(updatedCustomer.getFullName());
                customer.setPhone(updatedCustomer.getPhone());
                customer.setEmail(updatedCustomer.getEmail());

                Customer savedCustomer = customerRepository.save(customer);

                return ResponseEntity.ok(savedCustomer);
            })
            .orElse(ResponseEntity.notFound().build());
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {

    if (!customerRepository.existsById(id)) {
        return ResponseEntity.notFound().build();
    }

    customerRepository.deleteById(id);

    return ResponseEntity.noContent().build();
}

}
