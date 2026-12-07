package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/branches")
public class BranchController {

  private final BranchRepository repo;
  private final CrmService service;

  public BranchController(BranchRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Branch> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        CrmService.search(Branch.class, search, status, customerId), CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Branch get(@PathVariable long id) {
    return service.get(Branch.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('ORG_MANAGE')")
  public Branch create(@RequestBody Branch input) {
    return service.save(Branch.class, null, input, "branches");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('ORG_MANAGE')")
  public Branch update(@PathVariable long id, @RequestBody Branch input) {
    return service.save(Branch.class, id, input, "branches");
  }
}
