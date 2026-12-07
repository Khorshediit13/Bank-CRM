package com.bankcrm;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FullPlanTest {
  @Autowired MockMvc mvc;
  @Autowired JdbcTemplate jdbc;
  @Autowired ObjectMapper json;

  @Test
  void allPlanTablesExist() {
    for (String table :
        List.of(
            "users",
            "roles",
            "permissions",
            "user_roles",
            "role_permissions",
            "branches",
            "departments",
            "customers",
            "customer_addresses",
            "customer_documents",
            "accounts",
            "account_types",
            "interactions",
            "interaction_types",
            "complaints",
            "complaint_categories",
            "service_requests",
            "service_request_types",
            "tasks",
            "notifications",
            "audit_logs"))
      assertNotNull(jdbc.queryForObject("select count(*) from " + table, Long.class));
    assertEquals(6, jdbc.queryForObject("select count(*) from roles", Integer.class));
    assertEquals(3, jdbc.queryForObject("select count(*) from user_roles", Integer.class));
  }

  @Test
  @WithMockUser(username = "admin")
  void addressAndCustomerActivity() throws Exception {
    var result =
        mvc.perform(
                post("/api/v1/addresses")
                    .with(csrf())
                    .contentType("application/json")
                    .content(
                        "{\"customerId\":1,\"addressType\":\"PERMANENT\",\"addressLine\":\"Test"
                            + " address\",\"city\":\"Dhaka\",\"country\":\"Bangladesh\"}"))
            .andExpect(status().isCreated())
            .andReturn();
    var data = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    data.put("city", "Khulna");
    mvc.perform(
            put("/api/v1/addresses/" + data.get("id"))
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(data)))
        .andExpect(status().isOk());
    mvc.perform(get("/api/v1/addresses?customerId=1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThan(0)));
    mvc.perform(get("/api/v1/customers/1/activity"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].userId").value(1));
  }

  @Test
  @WithMockUser(username = "auditor")
  void auditorCannotModifyAddresses() throws Exception {
    mvc.perform(
            post("/api/v1/addresses").with(csrf()).contentType("application/json").content("{}"))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "admin")
  void taskAssignmentsNotifyOnlyOwner() throws Exception {
    mvc.perform(
            post("/api/v1/tasks")
                .with(csrf())
                .contentType("application/json")
                .content(
                    "{\"subject\":\"Verify"
                        + " notification\",\"customerId\":1,\"assignedOfficerId\":2,\"dueDate\":\"2027-01-01\"}"))
        .andExpect(status().isCreated());
    var notification =
        jdbc.queryForObject("select max(id) from notifications where user_id=2", Long.class);
    mvc.perform(post("/api/v1/notifications/" + notification + "/read").with(csrf()))
        .andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(username = "officer")
  void ownNotificationsCanBeAcknowledged() throws Exception {
    mvc.perform(
            post("/api/v1/tasks")
                .with(csrf())
                .contentType("application/json")
                .content(
                    "{\"subject\":\"Read"
                        + " notification\",\"assignedOfficerId\":2,\"dueDate\":\"2027-01-01\"}"))
        .andExpect(status().isCreated());
    var id = jdbc.queryForObject("select max(id) from notifications where user_id=2", Long.class);
    mvc.perform(get("/api/v1/notifications"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].userId").value(2));
    mvc.perform(post("/api/v1/notifications/" + id + "/read").with(csrf()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.readAt").isNotEmpty());
  }

  @Test
  @WithMockUser(username = "admin")
  void lookupCatalogsAndRoleMatrixLoad() throws Exception {
    mvc.perform(get("/api/v1/lookups/types"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.account_types.length()").value(5));
    mvc.perform(get("/api/v1/lookups/roles")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "admin")
  @org.springframework.transaction.annotation.Transactional
  void databaseCatalogOptionIsReturnedAndAcceptedByAccountApi() throws Exception {
    jdbc.update("insert into account_types(code,name) values (?,?)", "TEST_ACCOUNT_TYPE", "Test account type");
    mvc.perform(get("/api/v1/lookups/form-options"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.account_types[5][0]").value("TEST_ACCOUNT_TYPE"))
        .andExpect(jsonPath("$.complaint[0]").value("OPEN"))
        .andExpect(jsonPath("$.role.length()").value(6));

    mvc.perform(post("/api/v1/accounts").with(csrf())
            .contentType("application/json")
            .content(json.writeValueAsString(Map.of(
                "customerId", 1, "accountNumber", "TEST-DYNAMIC-OPTION",
                "accountType", "TEST_ACCOUNT_TYPE", "branchId", 1,
                "openingDate", "2026-11-27", "balance", 0, "currency", "BDT", "status", "ACTIVE"))))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.accountType").value("TEST_ACCOUNT_TYPE"));
  }

  @Test
  void publicFrontendAssetsAndProtectedApi() throws Exception {
    for (String url :
        List.of(
            "/", "/html/customers.html", "/js/api.js", "/js/modules/accounts.js", "/css/app.css"))
      mvc.perform(get(url)).andExpect(status().isOk());
    mvc.perform(get("/api/v1/notifications")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/v1/customers/1/activity")).andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(username = "admin")
  void complaintCompletesAllStagesAndAudits() throws Exception {
    var input = new LinkedHashMap<String, Object>();
    input.put("reference", "CMP-" + UUID.randomUUID());
    input.put("customerId", 1);
    input.put("category", "Other");
    input.put("subject", "Workflow verification");
    input.put("description", "Test case");
    input.put("dueDate", "2027-01-01");
    var result =
        mvc.perform(
                post("/api/v1/complaints")
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andReturn();
    input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    String url = "/api/v1/complaints/" + input.get("id");
    input.put("assignedOfficerId", 2);
    for (String stage : List.of("ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED")) {
      input.put("status", stage);
      if (stage.equals("RESOLVED")) {
        mvc.perform(
                put(url)
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isBadRequest());
        input.put("resolution", "Customer confirmed resolution");
      }
      result =
          mvc.perform(
                  put(url)
                      .with(csrf())
                      .contentType("application/json")
                      .content(json.writeValueAsString(input)))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.status").value(stage))
              .andReturn();
      input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    }
    assertEquals(
        9,
        jdbc.queryForObject(
            "select count(*) from audit_logs where module='complaints' and record_id=?",
            Integer.class,
            input.get("id")));
  }

  @Test
  @WithMockUser(username = "admin")
  void roleChangesHaveBeforeAfterAndJoinRecords() throws Exception {
    var response = mvc.perform(get("/api/v1/users/2")).andReturn();
    var input = json.readValue(response.getResponse().getContentAsString(), LinkedHashMap.class);
    input.put("role", "CUSTOMER_SERVICE");
    response =
        mvc.perform(
                put("/api/v1/users/2")
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isOk())
            .andReturn();
    assertEquals(
        "CUSTOMER_SERVICE",
        jdbc.queryForObject(
            "select r.name from roles r join user_roles ur on ur.role_id=r.id where ur.user_id=2",
            String.class));
    assertTrue(
        jdbc.queryForObject(
                "select count(*) from audit_logs where module='users' and record_id=2 and old_value"
                    + " like '%RELATIONSHIP_MANAGER%' and new_value like '%CUSTOMER_SERVICE%'",
                Integer.class)
            > 0);
    input = json.readValue(response.getResponse().getContentAsString(), LinkedHashMap.class);
    input.put("role", "RELATIONSHIP_MANAGER");
    mvc.perform(
            put("/api/v1/users/2")
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isOk());
  }
}
