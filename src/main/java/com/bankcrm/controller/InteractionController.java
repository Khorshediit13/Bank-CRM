package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interactions")
public class InteractionController {

  private final InteractionRepository repo;
  private final CrmService service;

  public InteractionController(InteractionRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Interaction> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        CrmService.search(Interaction.class, search, status, customerId),
        CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Interaction get(@PathVariable long id) {
    return service.get(Interaction.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('INTERACTION_MANAGE')")
  public Interaction create(@RequestBody Interaction input) {
    return service.save(Interaction.class, null, input, "interactions");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('INTERACTION_MANAGE')")
  public Interaction update(@PathVariable long id, @RequestBody Interaction input) {
    return service.save(Interaction.class, id, input, "interactions");
  }
}
