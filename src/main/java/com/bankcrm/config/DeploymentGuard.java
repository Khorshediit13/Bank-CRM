package com.bankcrm.config;

import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@Order(-10)
public class DeploymentGuard implements CommandLineRunner {
  private final Environment env;

  public DeploymentGuard(Environment env) {
    this.env = env;
  }

  public void run(String... args) {
    boolean https = env.getProperty("bankcrm.security.require-https", Boolean.class, false);
    if (env.matchesProfiles("mysql") && !https)
      throw new IllegalStateException("The mysql deployment profile requires HTTPS");
    if (https
        && (!env.getProperty("server.servlet.session.cookie.secure", Boolean.class, false)
            || env.getProperty("bankcrm.seed", Boolean.class, false)))
      throw new IllegalStateException(
          "HTTPS deployment requires secure session cookies and disabled demo seeding");
    if (env.matchesProfiles("demo", "local")
        && !Set.of("127.0.0.1", "::1", "localhost").contains(env.getProperty("server.address", "")))
      throw new IllegalStateException(
          "Local profiles must bind to loopback; use the mysql HTTPS deployment profile for network"
              + " access");
  }
}
