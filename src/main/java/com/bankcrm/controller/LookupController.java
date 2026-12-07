package com.bankcrm.controller;

import com.bankcrm.repository.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lookups")
public class LookupController {

  private final org.springframework.jdbc.core.JdbcTemplate jdbc;
  private final AppUserRepository users;

  public LookupController(
      AppUserRepository users, org.springframework.jdbc.core.JdbcTemplate jdbc) {
    this.users = users;
    this.jdbc = jdbc;
  }

  @GetMapping("/types")
  public Map<String, List<Map<String, Object>>> types() {
    var result = new LinkedHashMap<String, List<Map<String, Object>>>();
    for (String table :
        List.of(
            "account_types", "interaction_types", "complaint_categories", "service_request_types"))
      result.put(table, jdbc.queryForList("select code,name from " + table + " order by code"));
    return result;
  }

  @GetMapping("/form-options")
  public Map<String, Object> formOptions() {
    var result = new LinkedHashMap<>(com.bankcrm.service.FormOptions.values());
    types().forEach((key, rows) ->
        result.put(key, rows.stream().map(row -> List.of(row.get("code"), row.get("name"))).toList()));
    result.put("role", jdbc.queryForList("select name from roles order by id", String.class));
    return result;
  }

  @GetMapping("/roles")
  @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('USER_MANAGE')")
  public List<Map<String, Object>> roles() {
    return jdbc.queryForList(
        "select r.name as role_name,p.name as permission_name from roles r join role_permissions rp"
            + " on rp.role_id=r.id join permissions p on p.id=rp.permission_id order by"
            + " r.name,p.name");
  }

  @GetMapping("/officers")
  public List<Map<String, Object>> officers() {
    return users.findAll().stream()
        .filter(u -> u.status.equals("ACTIVE") && !u.role.equals("AUDITOR"))
        .map(
            u ->
                Map.<String, Object>of(
                    "id",
                    u.id,
                    "name",
                    u.name,
                    "username",
                    u.username,
                    "role",
                    u.role,
                    "branchId",
                    u.branchId))
        .toList();
  }
}
