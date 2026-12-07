package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "branches")
public class Branch extends BaseRecord {

  @NotBlank
  @Size(max = 255)
  @Column(name = "code", nullable = false, unique = true)
  public String code;

  @NotBlank
  @Size(max = 255)
  @Column(name = "name", nullable = false)
  public String name;

  @Size(max = 255)
  @Column(name = "address")
  public String address;

  @NotBlank
  @Size(max = 255)
  @Column(name = "status", nullable = false)
  public String status = "ACTIVE";
}
