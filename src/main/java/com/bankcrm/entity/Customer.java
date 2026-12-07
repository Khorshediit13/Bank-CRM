package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "customers")
public class Customer extends BaseRecord {

  @NotBlank
  @Size(max = 255)
  @Column(name = "cif", nullable = false, unique = true)
  public String cif;

  @NotBlank
  @Size(max = 255)
  @Column(name = "name", nullable = false)
  public String name;

  @NotBlank
  @Size(max = 255)
  @Column(name = "identity_number", nullable = false, unique = true)
  public String identityNumber;

  @Past
  @Column(name = "date_of_birth")
  public LocalDate dateOfBirth;

  @Size(max = 255)
  @Column(name = "gender")
  public String gender;

  @NotBlank
  @Size(max = 255)
  @Pattern(regexp = "[+0-9 ()-]{7,24}")
  @Column(name = "mobile", nullable = false)
  public String mobile;

  @Size(max = 255)
  @Email
  @Column(name = "email")
  public String email;

  @NotBlank
  @Size(max = 4000)
  @Column(name = "address", nullable = false, length = 4000)
  public String address;

  @Size(max = 255)
  @Column(name = "occupation")
  public String occupation;

  @NotBlank
  @Size(max = 255)
  @Column(name = "customer_type", nullable = false)
  public String customerType = "INDIVIDUAL";

  @NotBlank
  @Size(max = 255)
  @Column(name = "risk_category", nullable = false)
  public String riskCategory = "LOW";

  @NotNull
  @Column(name = "branch_id", nullable = false)
  public Long branchId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "ACTIVE";
}
