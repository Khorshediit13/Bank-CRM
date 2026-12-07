package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/addresses")
public class CustomerAddressController {

  private final CustomerAddressRepository repo;
  private final CrmService service;

  public CustomerAddressController(CustomerAddressRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<CustomerAddress> list(
      @RequestParam Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    service.get(Customer.class, customerId);
    return repo.findAll(
        CrmService.search(CustomerAddress.class, "", "", customerId), CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public CustomerAddress get(@PathVariable long id) {
    return service.get(CustomerAddress.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('CUSTOMER_UPDATE')")
  public CustomerAddress create(@RequestBody CustomerAddress a) {
    return service.save(CustomerAddress.class, null, a, "addresses");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_UPDATE')")
  public CustomerAddress update(@PathVariable long id, @RequestBody CustomerAddress a) {
    return service.save(CustomerAddress.class, id, a, "addresses");
  }
}
