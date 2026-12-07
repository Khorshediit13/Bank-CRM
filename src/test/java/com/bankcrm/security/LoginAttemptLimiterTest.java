package com.bankcrm.security;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import org.junit.jupiter.api.Test;

class LoginAttemptLimiterTest {
  @Test
  void limitsPerAccountAcrossIpsAndExpires() {
    long[] now = {0};
    Clock clock =
        new Clock() {
          public ZoneId getZone() {
            return ZoneOffset.UTC;
          }

          public Clock withZone(ZoneId z) {
            return this;
          }

          public Instant instant() {
            return Instant.ofEpochMilli(now[0]);
          }
        };
    var limiter = new LoginAttemptLimiter(clock);
    for (int i = 0; i < 10; i++) assertTrue(limiter.allow("ip" + i, "Admin"));
    assertFalse(limiter.allow("different", "admin"));
    for (int i = 0; i < 5; i++) assertTrue(limiter.allowPasswordChange("admin"));
    assertFalse(limiter.allowPasswordChange("admin"));
    now[0] = 61000;
    assertTrue(limiter.allowPasswordChange("admin"));
    assertTrue(limiter.allow("different", "admin"));
  }
}
