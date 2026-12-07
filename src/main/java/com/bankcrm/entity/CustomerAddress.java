package com.bankcrm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "customer_addresses")
public class CustomerAddress extends BaseRecord {

  @NotNull public Long customerId;

  @NotBlank public String addressType = "PRESENT";

  @NotBlank
  @Size(max = 2000)
  @Column(length = 2000)
  public String addressLine;

  @NotBlank
  @Size(max = 255)
  public String city;

  @Size(max = 255)
  public String postalCode;

  @NotBlank
  @Size(max = 255)
  public String country = "Bangladesh";
}
