package com.bankcrm.config;

import com.bankcrm.audit.AuditService;
import com.bankcrm.repository.AppUserRepository;
import com.bankcrm.security.PasswordPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(5)
public class CredentialHardening implements CommandLineRunner {
  private final AppUserRepository users;
  private final PasswordEncoder passwords;
  private final AuditService audit;
  private final String bootstrap;

  public CredentialHardening(
      AppUserRepository users,
      PasswordEncoder passwords,
      AuditService audit,
      @Value("${bankcrm.bootstrap-password:}") String bootstrap) {
    this.users = users;
    this.passwords = passwords;
    this.audit = audit;
    this.bootstrap = bootstrap;
  }

  @Override
  @Transactional
  public void run(String... args) {
    for (var user : users.findAll()) {
      if (!passwords.matches("1234", user.passwordHash)
          && !passwords.matches("BankCRM!2026Demo", user.passwordHash)) continue;
      if (user.username.equals("admin")) {
        PasswordPolicy.validate(bootstrap);
        user.passwordHash = passwords.encode(bootstrap);
      } else {
        user.passwordHash = passwords.encode(java.util.UUID.randomUUID().toString());
        user.status = "INACTIVE";
      }
      user.securityVersion++;
      users.save(user);
      audit.record(
          "CREDENTIAL_ROTATION", "users", user.id, null, "Retired an insecure demo credential");
    }
  }
}
