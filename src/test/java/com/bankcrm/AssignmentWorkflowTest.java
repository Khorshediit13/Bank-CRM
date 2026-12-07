package com.bankcrm;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bankcrm.repository.AppUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AssignmentWorkflowTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired AppUserRepository users;
  @Autowired JdbcTemplate jdbc;
  long officer, manager;

  @BeforeEach
  void team() throws Exception {
    officer = users.findByUsername("officer").orElseThrow().id;
    for (String role : List.of("CUSTOMER_SERVICE", "BRANCH_MANAGER")) {
      var body = new LinkedHashMap<String, Object>();
      body.put("employeeId", "WF-" + role);
      body.put("name", role);
      body.put("username", role.equals("BRANCH_MANAGER") ? "wf.manager" : "wf.cso");
      body.put("branchId", 1);
      body.put("departmentId", 1);
      body.put("role", role);
      body.put("status", "ACTIVE");
      body.put("password", "Workflow!Test-Only2026");
      mvc.perform(
              post("/api/v1/users")
                  .with(user("admin"))
                  .with(csrf())
                  .contentType("application/json")
                  .content(json.writeValueAsString(body)))
          .andExpect(status().isCreated());
    }
    for (String name : List.of("wf.manager", "wf.cso")) {
      mvc.perform(post("/api/v1/auth/password").with(user(name)).with(csrf())
        .contentType("application/json").content(json.writeValueAsString(Map.of(
          "currentPassword", "Workflow!Test-Only2026", "newPassword", "Personal!Workflow-2026"))))
        .andExpect(status().isNoContent());
    }
    manager = users.findByUsername("wf.manager").orElseThrow().id;
  }

  Map<String, Object> create(String module) throws Exception {
    var data = new LinkedHashMap<String, Object>();
    data.put("customerId", 1);
    data.put("subject", "Workflow demonstration");
    data.put("description", "Synthetic work");
    data.put("priority", "NORMAL");
    data.put("dueDate", "2026-12-01");
    data.put("assignedOfficerId", officer);
    if (module.equals("complaints")) {
      data.put("reference", "WF-CMP");
      data.put("category", "Service quality");
      data.put("status", "OPEN");
    } else if (module.equals("service-requests")) {
      data.put("reference", "WF-SR");
      data.put("requestType", "CHEQUE_BOOK");
      data.put("status", "CREATED");
    } else data.put("status", "TODO");
    var response =
        mvc.perform(
                post("/api/v1/" + module)
                    .with(user("admin"))
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(data)))
            .andExpect(status().isCreated())
            .andReturn();
    return json.readValue(response.getResponse().getContentAsString(), LinkedHashMap.class);
  }

  Map<String, Object> update(
      String module, Map<String, Object> data, String actor, String next, int expected)
      throws Exception {
    var input = new LinkedHashMap<>(data);
    input.put("status", next);
    var response =
        mvc.perform(
                put("/api/v1/" + module + "/" + data.get("id"))
                    .with(user(actor))
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().is(expected))
            .andReturn();
    return expected == 200
        ? json.readValue(response.getResponse().getContentAsString(), LinkedHashMap.class)
        : data;
  }

  @Test
  void complaintAndRequestNeedAssignedOfficerThenManagerReview() throws Exception {
    for (String module : List.of("complaints", "service-requests")) {
      var row = create(module);
      mvc.perform(
              get("/api/v1/" + module)
                  .with(user("officer"))
                  .param("mine", "true")
                  .param("search", row.get("reference").toString()))
          .andExpect(jsonPath("$.totalElements").value(1));
      mvc.perform(
              get("/api/v1/" + module)
                  .with(user("wf.cso"))
                  .param("mine", "true")
                  .param("search", row.get("reference").toString()))
          .andExpect(jsonPath("$.totalElements").value(0));
      row = update(module, row, "admin", "ASSIGNED", 200);
      update(module, row, "wf.cso", "IN_PROGRESS", 403);
      var reassign = new LinkedHashMap<>(row);
      reassign.put("assignedOfficerId", manager);
      update(module, reassign, "officer", "IN_PROGRESS", 403);
      row = update(module, row, "officer", "IN_PROGRESS", 200);
      String done = module.equals("complaints") ? "RESOLVED" : "COMPLETED";
      row.put("resolution", "Completed synthetic work; customer informed");
      row = update(module, row, "officer", done, 200);
      assertTrue(
          jdbc.queryForObject(
                  "select count(*) from notifications where user_id=? and module=? and record_id=?",
                  Long.class,
                  manager,
                  module,
                  row.get("id"))
              > 0);
      update(module, row, "officer", "CLOSED", 403);
      row = update(module, row, "wf.manager", "CLOSED", 200);
      mvc.perform(get("/api/v1/audit-logs").with(user("auditor"))).andExpect(status().isOk());
      update(module, row, "auditor", "CLOSED", 403);
      assertTrue(
          jdbc.queryForObject(
                  "select count(*) from audit_logs where action='STATUS_CHANGE' and module=? and"
                      + " record_id=?",
                  Long.class,
                  module,
                  row.get("id"))
              >= 4);
    }
  }

  @Test
  void taskReassignmentMovesOwnershipAndCompletionNotifiesManager() throws Exception {
    var row = create("tasks");
    row = update("tasks", row, "officer", "IN_PROGRESS", 200);
    row.put("assignedOfficerId", users.findByUsername("wf.cso").orElseThrow().id);
    row = update("tasks", row, "wf.manager", "IN_PROGRESS", 200);
    update("tasks", row, "officer", "DONE", 403);
    row.put("description", "Follow-up completed and customer informed");
    row = update("tasks", row, "wf.cso", "DONE", 200);
    assertTrue(
        jdbc.queryForObject(
                "select count(*) from notifications where user_id=? and module='tasks' and"
                    + " record_id=?",
                Long.class,
                manager,
                row.get("id"))
            > 0);
  }

  @Test
  void officerChoicesIncludeActiveEmployeesAndExcludeAuditors() throws Exception {
    var response =
        mvc.perform(get("/api/v1/lookups/officers").with(user("admin")))
            .andExpect(status().isOk())
            .andReturn();
    var choices = json.readTree(response.getResponse().getContentAsString());
    assertTrue(choices.toString().contains("wf.cso"));
    assertTrue(choices.toString().contains("wf.manager"));
    for (var choice : choices) assertNotEquals("AUDITOR", choice.get("role").asText());
  }
}
