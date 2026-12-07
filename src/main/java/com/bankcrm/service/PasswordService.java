package com.bankcrm.service;

import com.bankcrm.audit.AuditService;
import com.bankcrm.repository.AppUserRepository;
import com.bankcrm.security.PasswordPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordService {
  private final AppUserRepository users;
  private final PasswordEncoder passwords;
  private final AuditService audit;

  public PasswordService(AppUserRepository users, PasswordEncoder passwords, AuditService audit) {
    this.users = users;
    this.passwords = passwords;
    this.audit = audit;
  }

  @Transactional
  public void change(String username, String current, String next) {
    var user = users.findByUsername(username).orElseThrow();
    if (current == null
        || current.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
        || !passwords.matches(current, user.passwordHash))
      throw new IllegalArgumentException("Current password is incorrect");
    PasswordPolicy.validate(next, user.username, user.employeeId);
    if (passwords.matches(next, user.passwordHash))
      throw new IllegalArgumentException("Choose a different password");
    user.passwordHash = passwords.encode(next);
    user.securityVersion++;
    user.passwordChangeRequired = false;
    user.temporaryPasswordExpiresAt = null;
    users.save(user);
    audit.record("PASSWORD_CHANGE", "users", user.id, null, "Credential updated");
  }
}
