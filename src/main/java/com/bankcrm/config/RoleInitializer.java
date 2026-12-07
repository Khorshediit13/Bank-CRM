package com.bankcrm.config;

import com.bankcrm.repository.AppUserRepository;
import com.bankcrm.security.RoleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class RoleInitializer implements CommandLineRunner {

  private final AppUserRepository users;
  private final RoleService roles;

  public RoleInitializer(AppUserRepository users, RoleService roles) {
    this.users = users;
    this.roles = roles;
  }

  public void run(String... args) {
    users.findAll().forEach(u -> roles.assign(u.id, u.role));
  }
}
