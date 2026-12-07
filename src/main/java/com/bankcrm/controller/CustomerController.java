package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

  private final CustomerRepository repo;
  private final CrmService service;

  public CustomerController(CustomerRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Customer> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        CrmService.search(Customer.class, search, status, customerId), CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Customer get(@PathVariable long id) {
    return service.get(Customer.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('CUSTOMER_CREATE')")
  public Customer create(@RequestBody Customer input) {
    return service.save(Customer.class, null, input, "customers");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_UPDATE')")
  public Customer update(@PathVariable long id, @RequestBody Customer input) {
    return service.save(Customer.class, id, input, "customers");
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
  @PreAuthorize("hasAuthority('CUSTOMER_DELETE')")
  public void delete(@PathVariable long id) {
    service.deleteCustomer(id);
  }
}
