package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "complaints")
public class Complaint extends BaseRecord {

  @NotBlank
  @Size(max = 255)
  @Column(name = "reference", nullable = false, unique = true)
  public String reference;

  @NotNull
  @Column(name = "customer_id", nullable = false)
  public Long customerId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "category", nullable = false)
  public String category;

  @NotBlank
  @Size(max = 255)
  @Column(name = "subject", nullable = false)
  public String subject;

  @NotBlank
  @Size(max = 4000)
  @Column(name = "description", nullable = false, length = 4000)
  public String description;

  @NotBlank
  @Size(max = 255)
  @Column(name = "priority", nullable = false)
  public String priority = "NORMAL";

  @Column(name = "assigned_officer_id")
  public Long assignedOfficerId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "OPEN";

  @NotNull
  @Column(name = "due_date", nullable = false)
  public LocalDate dueDate;

  @Size(max = 4000)
  @Column(name = "resolution", length = 4000)
  public String resolution;
}
