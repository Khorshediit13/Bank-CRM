package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/complaints")
public class ComplaintController {

  private final ComplaintRepository repo;
  private final CrmService service;

  public ComplaintController(ComplaintRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Complaint> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "false") boolean mine,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        service.assignedToMe(CrmService.search(Complaint.class, search, status, customerId), mine),
        CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Complaint get(@PathVariable long id) {
    return service.get(Complaint.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('COMPLAINT_MANAGE')")
  public Complaint create(@RequestBody Complaint input) {
    return service.save(Complaint.class, null, input, "complaints");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('COMPLAINT_MANAGE')")
  public Complaint update(@PathVariable long id, @RequestBody Complaint input) {
    return service.save(Complaint.class, id, input, "complaints");
  }
}
