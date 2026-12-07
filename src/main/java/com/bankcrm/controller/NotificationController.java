package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import java.security.Principal;
import java.time.Instant;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

  private final NotificationRepository repo;
  private final AppUserRepository users;

  public NotificationController(NotificationRepository repo, AppUserRepository users) {
    this.repo = repo;
    this.users = users;
  }

  @GetMapping
  public Page<Notification> list(
      Principal p,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    long uid = users.findByUsername(p.getName()).orElseThrow().id;
    return repo.findAll(
        (r, q, b) -> b.equal(r.get("userId"), uid),
        com.bankcrm.service.CrmService.page(page, size));
  }

  @PostMapping("/{id}/read")
  public Notification read(@PathVariable long id, Principal p) {
    var n = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (!n.userId.equals(users.findByUsername(p.getName()).orElseThrow().id))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    n.readAt = Instant.now();
    return repo.save(n);
  }
}
