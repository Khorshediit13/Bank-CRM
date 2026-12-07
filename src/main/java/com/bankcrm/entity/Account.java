package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "accounts")
public class Account extends BaseRecord {

  @NotNull
  @Column(name = "customer_id", nullable = false)
  public Long customerId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "account_number", nullable = false, unique = true)
  public String accountNumber;

  @NotBlank
  @Size(max = 255)
  @Column(name = "account_type", nullable = false)
  public String accountType = "SAVINGS";

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 17, fraction = 2)
  @Column(name = "balance", nullable = false, precision = 19, scale = 2)
  public BigDecimal balance = new BigDecimal("0.00");

  @NotBlank
  @Size(max = 255)
  @Column(name = "currency", nullable = false)
  public String currency = "BDT";

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "ACTIVE";

  @NotNull
  @Column(name = "branch_id", nullable = false)
  public Long branchId;

  @NotNull
  @Column(name = "opening_date", nullable = false)
  public LocalDate openingDate;
}
