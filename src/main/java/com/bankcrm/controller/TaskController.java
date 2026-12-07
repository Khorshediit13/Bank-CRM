package com.bankcrm.controller;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

  private final TaskRepository repo;
  private final CrmService service;

  public TaskController(TaskRepository repo, CrmService service) {
    this.repo = repo;
    this.service = service;
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Page<Task> list(
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Long customerId,
      @RequestParam(defaultValue = "false") boolean mine,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return repo.findAll(
        service.assignedToMe(CrmService.search(Task.class, search, status, customerId), mine),
        CrmService.page(page, size));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public Task get(@PathVariable long id) {
    return service.get(Task.class, id);
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('TASK_MANAGE')")
  public Task create(@RequestBody Task input) {
    return service.save(Task.class, null, input, "tasks");
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAuthority('TASK_MANAGE')")
  public Task update(@PathVariable long id, @RequestBody Task input) {
    return service.save(Task.class, id, input, "tasks");
  }
}
