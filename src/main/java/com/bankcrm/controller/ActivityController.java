package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/activity")
@PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
public class ActivityController {

  private final AuditLogRepository repo;
  private final CrmService service;

  public ActivityController(AuditLogRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  public Page<AuditLog> list(
      @PathVariable long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    service.get(Customer.class, customerId);
    return repo.findAll(
        (r, q, b) -> b.equal(r.get("customerId"), customerId), CrmService.page(page, size));
  }
}
