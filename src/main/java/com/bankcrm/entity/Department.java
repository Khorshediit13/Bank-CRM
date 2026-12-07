package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "departments")
public class Department extends BaseRecord {

  @NotBlank
  @Size(max = 255)
  @Column(name = "name", nullable = false, unique = true)
  public String name;
}
