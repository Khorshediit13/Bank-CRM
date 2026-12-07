package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "audit_logs")
public class AuditLog extends BaseRecord {

  public Long userId;

  public Long customerId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "actor", nullable = false)
  public String actor;

  @NotBlank
  @Size(max = 255)
  @Column(name = "action", nullable = false)
  public String action;

  @NotBlank
  @Size(max = 255)
  @Column(name = "module", nullable = false)
  public String module;

  @Column(name = "record_id")
  public Long recordId;

  @Size(max = 4000)
  @Column(name = "old_value", length = 4000)
  public String oldValue;

  @Size(max = 4000)
  @Column(name = "new_value", length = 4000)
  public String newValue;

  @Size(max = 255)
  @Column(name = "ip_address")
  public String ipAddress;

  @Size(max = 4000)
  @Column(name = "user_agent", length = 4000)
  public String userAgent;
}
