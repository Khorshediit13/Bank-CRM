package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

  private final AccountRepository repo;
  private final CrmService service;

  public AccountController(AccountRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Account> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        CrmService.search(Account.class, search, status, customerId), CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Account get(@PathVariable long id) {
    return service.get(Account.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('ACCOUNT_MANAGE')")
  public Account create(@RequestBody Account input) {
    return service.save(Account.class, null, input, "accounts");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('ACCOUNT_MANAGE')")
  public Account update(@PathVariable long id, @RequestBody Account input) {
    return service.save(Account.class, id, input, "accounts");
  }
}
