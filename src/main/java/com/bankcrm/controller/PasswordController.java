package com.bankcrm.controller;

import com.bankcrm.service.PasswordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/password")
public class PasswordController {
  public record Change(
      @NotBlank @Size(max = 72) String currentPassword,
      @NotBlank @Size(max = 72) String newPassword) {}

  private final PasswordService service;

  public PasswordController(PasswordService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
  public void change(
      @Valid @RequestBody Change input, Principal principal, HttpServletRequest request) {
    service.change(principal.getName(), input.currentPassword(), input.newPassword());
    if (request.getSession(false) != null) request.getSession(false).invalidate();
    SecurityContextHolder.clearContext();
  }
}
