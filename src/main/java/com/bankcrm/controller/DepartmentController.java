package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/departments")
public class DepartmentController {

  private final DepartmentRepository repo;
  private final CrmService service;

  public DepartmentController(DepartmentRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Department> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        CrmService.search(Department.class, search, status, customerId),
        CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Department get(@PathVariable long id) {
    return service.get(Department.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('ORG_MANAGE')")
  public Department create(@RequestBody Department input) {
    return service.save(Department.class, null, input, "departments");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('ORG_MANAGE')")
  public Department update(@PathVariable long id, @RequestBody Department input) {
    return service.save(Department.class, id, input, "departments");
  }
}
