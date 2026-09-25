package com.bankcrm.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.bankcrm.entity.Customer;
import com.bankcrm.repository.CustomerRepository;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer saveCustomer(Customer customer) {
        customer.setName(required(customer.getName(), "Name", 100));
        customer.setEmail(required(customer.getEmail(), "Email", 150));
        customer.setPhone(required(customer.getPhone(), "Phone", 24));
        customer.setAddress(required(customer.getAddress(), "Address", 255));
        if (!customer.getEmail().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address.");
        }
        if (!customer.getPhone().matches("[+0-9 ()-]{7,24}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid phone number.");
        }
        customer.setId(null);
        return customerRepository.save(customer);
    }

    private String required(String value, String field, int maximum) {
        if (value == null || value.isBlank() || value.trim().length() > maximum) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required and must be at most " + maximum + " characters.");
        }
        return value.trim();
    }

    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found.");
        }
        customerRepository.deleteById(id);
    }
}
