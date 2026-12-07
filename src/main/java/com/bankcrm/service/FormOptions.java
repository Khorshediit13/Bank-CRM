package com.bankcrm.service;

import java.util.List;
import java.util.Map;

public final class FormOptions {
  private FormOptions() {}

  public static final List<String> STATUS = List.of("ACTIVE", "INACTIVE");
  public static final List<String> PRIORITY = List.of("LOW", "NORMAL", "HIGH", "URGENT");
  public static final List<String> RISK = List.of("LOW", "MEDIUM", "HIGH");
  public static final List<String> COMPLAINT = List.of("OPEN", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED");
  public static final List<String> REQUEST = List.of("CREATED", "ASSIGNED", "IN_PROGRESS", "COMPLETED", "CLOSED");
  public static final List<String> TASK = List.of("TODO", "IN_PROGRESS", "DONE");
  public static final List<String> GENDER = List.of("MALE", "FEMALE", "OTHER");
  public static final List<String> CUSTOMER_TYPE = List.of("INDIVIDUAL", "BUSINESS");
  public static final List<String> ACCOUNT_STATUS = List.of("ACTIVE", "DORMANT", "CLOSED");
  public static final List<String> INTERACTION_STATUS = List.of("LOGGED", "FOLLOW_UP", "COMPLETED");
  public static final List<String> ADDRESS_TYPE = List.of("PRESENT", "PERMANENT", "BUSINESS", "MAILING");

  public static Map<String, Object> values() {
    return Map.ofEntries(
        Map.entry("status", STATUS),
        Map.entry("priority", PRIORITY),
        Map.entry("risk", RISK),
        Map.entry("complaint", COMPLAINT),
        Map.entry("request", REQUEST),
        Map.entry("task", TASK),
        Map.entry("gender", GENDER),
        Map.entry("customerType", CUSTOMER_TYPE),
        Map.entry("accountStatus", ACCOUNT_STATUS),
        Map.entry("interactionStatus", INTERACTION_STATUS),
        Map.entry("addressType", ADDRESS_TYPE),
        Map.entry("workScope", List.of(List.of("mine", "My assigned work"), List.of("all", "All workspace work"))));
  }
}
