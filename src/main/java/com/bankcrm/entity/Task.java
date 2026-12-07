package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "tasks")
public class Task extends BaseRecord {

  @Column(name = "customer_id")
  public Long customerId;

  @NotNull
  @Column(name = "assigned_officer_id", nullable = false)
  public Long assignedOfficerId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "subject", nullable = false)
  public String subject;

  @Size(max = 4000)
  @Column(name = "description", length = 4000)
  public String description;

  @NotNull
  @Column(name = "due_date", nullable = false)
  public LocalDate dueDate;

  @NotBlank
  @Size(max = 255)
  @Column(name = "priority", nullable = false)
  public String priority = "NORMAL";

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "TODO";
}
