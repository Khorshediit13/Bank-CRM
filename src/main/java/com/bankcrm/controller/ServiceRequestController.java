package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {

  private final ServiceRequestRepository repo;
  private final CrmService service;

  public ServiceRequestController(ServiceRequestRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<ServiceRequest> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "false") boolean mine,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        service.assignedToMe(
            CrmService.search(ServiceRequest.class, search, status, customerId), mine),
        CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public ServiceRequest get(@PathVariable long id) {
    return service.get(ServiceRequest.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('REQUEST_MANAGE')")
  public ServiceRequest create(@RequestBody ServiceRequest input) {
    return service.save(ServiceRequest.class, null, input, "service-requests");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('REQUEST_MANAGE')")
  public ServiceRequest update(@PathVariable long id, @RequestBody ServiceRequest input) {
    return service.save(ServiceRequest.class, id, input, "service-requests");
  }
}
