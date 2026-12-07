package com.bankcrm.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "customer_documents")
public class CustomerDocument extends BaseRecord {

  @NotNull
  @Column(name = "customer_id", nullable = false)
  public Long customerId;

  @NotBlank
  @Size(max = 255)
  @Column(name = "name", nullable = false)
  public String name;

  @JsonIgnore
  @NotBlank
  @Size(max = 255)
  @Column(name = "storage_key", nullable = false)
  public String storageKey;

  @NotBlank
  @Size(max = 255)
  @Column(name = "content_type", nullable = false)
  public String contentType;

  @NotNull
  @Column(name = "size", nullable = false)
  public Long size;

  @NotBlank
  @Size(max = 255)
  @Column(name = "uploaded_by", nullable = false)
  public String uploadedBy;
}
