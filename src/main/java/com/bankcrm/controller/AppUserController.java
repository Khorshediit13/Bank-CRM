package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class AppUserController {

  private final AppUserRepository repo;
  private final CrmService service;

  public AppUserController(AppUserRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('USER_MANAGE')")
  public Page<AppUser> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        CrmService.search(AppUser.class, search, status, customerId), CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('USER_MANAGE')")
  public AppUser get(@PathVariable long id) {
    return service.get(AppUser.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('USER_MANAGE')")
  public AppUser create(@RequestBody AppUser input) {
    return service.save(AppUser.class, null, input, "users");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('USER_MANAGE')")
  public AppUser update(@PathVariable long id, @RequestBody AppUser input) {
    return service.save(AppUser.class, id, input, "users");
  }
}
