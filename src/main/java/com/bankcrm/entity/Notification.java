package com.bankcrm.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification extends BaseRecord {

  @Column(nullable = false)
  public Long userId;

  @Column(nullable = false)
  public String message;

  @Column(nullable = false)
  public String module;

  public Long recordId;

  public Instant readAt;
}
