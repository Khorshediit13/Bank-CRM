package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "users")
public class AppUser extends BaseRecord {

  @NotBlank
  @Size(max = 255)
  @Column(name = "employee_id", nullable = false, unique = true)
  public String employeeId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "name", nullable = false)
  public String name;

  @NotBlank
  @Size(max = 60)
  @Column(name = "username", nullable = false, unique = true)
  public String username;

  @Size(max = 255)
  @Email
  @Column(name = "email")
  public String email;

  @NotNull
  @Column(name = "branch_id", nullable = false)
  public Long branchId;

  @NotNull
  @Column(name = "department_id", nullable = false)
  public Long departmentId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "role", nullable = false)
  public String role = "CUSTOMER_SERVICE";

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "ACTIVE";

  @JsonIgnore
  @NotBlank
  @Size(max = 255)
  @Column(name = "password_hash", nullable = false)
  public String passwordHash;

  @JsonIgnore
  @Column(name = "security_version", nullable = false)
  public long securityVersion = 0;

  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Column(name = "password_change_required", nullable = false)
  public boolean passwordChangeRequired;

  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Column(name = "temporary_password_expires_at")
  public Instant temporaryPasswordExpiresAt;

  public boolean temporaryPasswordExpired(Instant now) {
    return passwordChangeRequired && temporaryPasswordExpiresAt != null
        && !temporaryPasswordExpiresAt.isAfter(now);
  }

  @Column(name = "last_login")
  public Instant lastLogin;

  @Transient
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  public String password;
}
