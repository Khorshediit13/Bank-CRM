package com.bankcrm.config;

import static org.junit.jupiter.api.Assertions.*;

import com.bankcrm.audit.AuditService;
import com.bankcrm.entity.AppUser;
import com.bankcrm.repository.AppUserRepository;
import java.lang.reflect.Proxy;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class CredentialHardeningTest {
  @Test
  void replacesWeakAdminDisablesOtherKnownDefaultsAndPreservesCustomCredentials() {
    var encoder = new BCryptPasswordEncoder(4);
    var admin = new AppUser();
    admin.username = "admin";
    admin.id = 1L;
    admin.passwordHash = encoder.encode("1234");
    var officer = new AppUser();
    officer.username = "officer";
    officer.id = 2L;
    officer.passwordHash = encoder.encode("BankCRM!2026Demo");
    var custom = new AppUser();
    custom.username = "custom";
    custom.id = 3L;
    custom.passwordHash = encoder.encode("ExistingUnique!Pass");
    String original = custom.passwordHash;
    int[] saves = {0}, events = {0};
    var repo =
        (AppUserRepository)
            Proxy.newProxyInstance(
                AppUserRepository.class.getClassLoader(),
                new Class<?>[] {AppUserRepository.class},
                (p, m, a) -> {
                  if (m.getName().equals("findAll")) return List.of(admin, officer, custom);
                  if (m.getName().equals("save")) {
                    saves[0]++;
                    return a[0];
                  }
                  throw new UnsupportedOperationException(m.getName());
                });
    var audit =
        new AuditService(null, null) {
          @Override
          public void record(String a, String m, Long i, String old, String next) {
            events[0]++;
            assertFalse(next.contains("1234"));
          }
        };
    var upgrade = new CredentialHardening(repo, encoder, audit, "UniqueBootstrap!2026");
    upgrade.run();
    upgrade.run();
    assertTrue(encoder.matches("UniqueBootstrap!2026", admin.passwordHash));
    assertEquals("INACTIVE", officer.status);
    assertEquals(original, custom.passwordHash);
    assertEquals(1, admin.securityVersion);
    assertEquals(1, officer.securityVersion);
    assertEquals(2, saves[0]);
    assertEquals(2, events[0]);
  }
}
