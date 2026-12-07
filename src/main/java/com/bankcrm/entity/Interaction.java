package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "interactions")
public class Interaction extends BaseRecord {

  @NotNull
  @Column(name = "customer_id", nullable = false)
  public Long customerId;

  @NotNull
  @Column(name = "employee_id", nullable = false)
  public Long employeeId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "interaction_type", nullable = false)
  public String interactionType = "PHONE";

  @NotBlank
  @Size(max = 255)
  @Column(name = "subject", nullable = false)
  public String subject;

  @Size(max = 4000)
  @Column(name = "description", length = 4000)
  public String description;

  @NotNull
  @Column(name = "interaction_date", nullable = false)
  public LocalDate interactionDate;

  @Column(name = "follow_up_date")
  public LocalDate followUpDate;

  @NotBlank
  @Size(max = 255)
  @Column(name = "priority", nullable = false)
  public String priority = "NORMAL";

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "LOGGED";
}
