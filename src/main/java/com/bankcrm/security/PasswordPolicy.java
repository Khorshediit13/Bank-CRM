package com.bankcrm.security;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

public final class PasswordPolicy {
  private PasswordPolicy() {}

  public static void validate(String value) {
    validate(value, null, null);
  }

  public static void validate(String value, String username, String employeeId) {
    if (value == null
        || value.codePointCount(0, value.length()) < 6
        || value.getBytes(StandardCharsets.UTF_8).length > 72
        || value.isBlank()
        || value.strip().equalsIgnoreCase(username)
        || value.strip().equalsIgnoreCase(employeeId)
        || value.codePoints().distinct().count() < 4
        || value.toLowerCase(Locale.ROOT).matches("(password|bankcrm|administrator|qwerty|letmein)[!@#$0-9]*")
        || Set.of(
                "bankcrm!2026demo",
                "password1234",
                "password12345",
                "123456",
                "123456789012",
                "replace-with-a-strong-admin-password")
            .contains(value.toLowerCase(Locale.ROOT)))
      throw new IllegalArgumentException(
          "Choose a unique password with at least 6 characters and at most 72 UTF-8 bytes; old"
              + " demo passwords are not allowed");
  }
}
