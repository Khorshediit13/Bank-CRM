package com.bankcrm.security;

import java.time.Clock;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LoginAttemptLimiter {
  private record Bucket(long expires, int count) {}

  private final Map<String, Bucket> attempts = new HashMap<>();
  private final Clock clock;

  public LoginAttemptLimiter() {
    this(Clock.systemUTC());
  }

  LoginAttemptLimiter(Clock clock) {
    this.clock = clock;
  }

  public synchronized boolean allow(String address, String username) {
    long now = clock.millis();
    attempts.entrySet().removeIf(e -> e.getValue().expires() <= now);
    if (attempts.size() > 10000) return false;
    String account = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
    if (account.length() > 60) return false;
    return take("ip:" + address, 30, now) && take("user:" + account, 10, now);
  }

  public synchronized boolean allowPasswordChange(String username) {
    long now = clock.millis();
    attempts.entrySet().removeIf(e -> e.getValue().expires() <= now);
    return attempts.size() <= 10000 && take("change:" + username, 5, now);
  }

  private boolean take(String key, int limit, long now) {
    var b = attempts.getOrDefault(key, new Bucket(now + 60000, 0));
    if (b.count() >= limit) return false;
    attempts.put(key, new Bucket(b.expires(), b.count() + 1));
    return true;
  }
}
