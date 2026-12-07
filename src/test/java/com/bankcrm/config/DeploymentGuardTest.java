package com.bankcrm.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class DeploymentGuardTest {
  @Test
  void demoCannotBindToPublicInterface() {
    var env = new MockEnvironment();
    env.setActiveProfiles("demo");
    env.setProperty("server.address", "0.0.0.0");
    assertThrows(IllegalStateException.class, () -> new DeploymentGuard(env).run());
  }

  @Test
  void mysqlCannotDisableHttps() {
    var env = new MockEnvironment();
    env.setActiveProfiles("mysql");
    assertThrows(IllegalStateException.class, () -> new DeploymentGuard(env).run());
  }
}
