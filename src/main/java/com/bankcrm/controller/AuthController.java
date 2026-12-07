package com.bankcrm.controller;

import com.bankcrm.repository.*;
import java.security.Principal;
import java.util.Map;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AppUserRepository users;
  private final com.bankcrm.security.RoleService roles;

  public AuthController(AppUserRepository users, com.bankcrm.security.RoleService roles) {
    this.users = users;
    this.roles = roles;
  }

  @GetMapping("/csrf")
  public Map<String, String> csrf(CsrfToken token) {
    return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
  }

  @GetMapping("/me")
  public Map<String, Object> me(Principal p) {
    var u = users.findByUsername(p.getName()).orElseThrow();
    return Map.of("user", u, "permissions", roles.permissions(u.role));
  }
}
