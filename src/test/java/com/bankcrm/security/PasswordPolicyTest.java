package com.bankcrm.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordPolicyTest {
  @Test
  void rejectsOldDefaultsAndBcryptByteTruncation() {
    for (String value :
        new String[] {"1234", "A3!rT", "123456", "aaaaaaaaaaaaaaaa", "Password123456789!", "BankCRM!2026Demo", "password1234", "বাংলা".repeat(10)})
      assertThrows(IllegalArgumentException.class, () -> PasswordPolicy.validate(value));
    assertDoesNotThrow(() -> PasswordPolicy.validate("S7!qV2"));
    assertDoesNotThrow(() -> PasswordPolicy.validate("DistinctPassphrase!2026"));
  }
}
