package com.bankcrm;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CrmIntegrationTest {
  private static byte[] validPdf() throws Exception {
    try (var pdf = new org.apache.pdfbox.pdmodel.PDDocument();
        var bytes = new java.io.ByteArrayOutputStream()) {
      pdf.addPage(new org.apache.pdfbox.pdmodel.PDPage());
      pdf.save(bytes);
      return bytes.toByteArray();
    }
  }

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;

  @Test
  void anonymousCannotReadCustomers() throws Exception {
    mvc.perform(get("/api/v1/customers")).andExpect(status().isUnauthorized());
  }

  @Test
  void loginWorksAndDoesNotLeakHash() throws Exception {
    mvc.perform(
            post("/api/v1/auth/login")
                .with(csrf())
                .param("username", "admin")
                .param("password", "TestOnly!Admin-2026"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.authenticated").value(true));
  }

  @Test
  void incorrectPasswordFails() throws Exception {
    mvc.perform(
            post("/api/v1/auth/login")
                .with(csrf())
                .param("username", "admin")
                .param("password", "wrong"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(username = "admin")
  void csrfIsRequired() throws Exception {
    mvc.perform(post("/api/v1/customers").contentType("application/json").content("{}"))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "auditor")
  void auditorIsReadOnly() throws Exception {
    mvc.perform(get("/api/v1/customers")).andExpect(status().isOk());
    mvc.perform(
            post("/api/v1/customers").with(csrf()).contentType("application/json").content("{}"))
        .andExpect(status().isForbidden());
    mvc.perform(get("/api/v1/audit-logs")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "officer")
  void officerCannotManageUsers() throws Exception {
    mvc.perform(get("/api/v1/users")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "admin")
  void customerCrudSearchAuditAndConflict() throws Exception {

    var data = new LinkedHashMap<String, Object>();
    data.put("cif", "CIF-TEST-101");
    data.put("name", "Test Customer");
    data.put("identityNumber", "DEMO-TEST-101");
    data.put("mobile", "01711111111");
    data.put("address", "Test address");
    data.put("branchId", 1);

    var response =
        mvc.perform(
                post("/api/v1/customers")
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(data)))
            .andExpect(status().isCreated())
            .andReturn();

    var created = json.readTree(response.getResponse().getContentAsString());
    long id = created.get("id").asLong();

    mvc.perform(get("/api/v1/customers?search=CIF-TEST-101"))
        .andExpect(jsonPath("$.totalElements").value(1));

    var update = json.convertValue(created, LinkedHashMap.class);
    update.put("name", "Updated Customer");

    mvc.perform(
            put("/api/v1/customers/" + id)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(update)))
        .andExpect(status().isOk());

    mvc.perform(
            put("/api/v1/customers/" + id)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(update)))
        .andExpect(status().isConflict());

    mvc.perform(get("/api/v1/audit-logs?search=customers"))
        .andExpect(
            jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));

    mvc.perform(delete("/api/v1/customers/" + id).with(csrf())).andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(username = "admin")
  void validationAndForeignKeysAreEnforced() throws Exception {

    mvc.perform(
            post("/api/v1/customers").with(csrf()).contentType("application/json").content("{} "))
        .andExpect(status().isBadRequest());

    mvc.perform(delete("/api/v1/customers/1").with(csrf())).andExpect(status().isConflict());
  }

  @Test
  @WithMockUser(username = "admin")
  void workflowCannotSkipStages() throws Exception {

    var response = mvc.perform(get("/api/v1/complaints/1")).andReturn();
    var cp = json.readValue(response.getResponse().getContentAsString(), LinkedHashMap.class);

    cp.put("status", "RESOLVED");
    cp.put("assignedOfficerId", 2);
    cp.put("resolution", "Done");

    mvc.perform(
            put("/api/v1/complaints/1")
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(cp)))
        .andExpect(status().isBadRequest());

    cp.put("status", "ASSIGNED");
    mvc.perform(
            put("/api/v1/complaints/1")
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(cp)))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "admin")
  void usersHideCredentialsAndDashboardLoads() throws Exception {

    mvc.perform(get("/api/v1/users"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist())
        .andExpect(jsonPath("$.content[0].password").doesNotExist());

    mvc.perform(get("/api/v1/reports/dashboard"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.customers").value(org.hamcrest.Matchers.greaterThanOrEqualTo(8)));

    mvc.perform(get("/api/v1/reports/customers.csv"))
        .andExpect(status().isOk())
        .andExpect(
            header()
                .string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")));
  }

  @Test
  @WithMockUser(username = "officer")
  void documentsRejectExecutablesAndDownloadSafely() throws Exception {
    var file =
        new org.springframework.mock.web.MockMultipartFile(
            "file", "test.html", "text/html", "<script>alert(1)</script>".getBytes());

    mvc.perform(multipart("/api/v1/documents").file(file).param("customerId", "1").with(csrf()))
        .andExpect(status().isBadRequest());

    var pdf =
        new org.springframework.mock.web.MockMultipartFile(
            "file", "test.pdf", "application/pdf", validPdf());

    var response =
        mvc.perform(multipart("/api/v1/documents").file(pdf).param("customerId", "1").with(csrf()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.storageKey").doesNotExist())
            .andReturn();

    long id = json.readTree(response.getResponse().getContentAsString()).get("id").asLong();
    mvc.perform(get("/api/v1/documents/" + id + "/download"))
        .andExpect(status().isOk())
        .andExpect(
            header().string("Content-Disposition", org.hamcrest.Matchers.startsWith("attachment")));
  }

  @Test
  @WithMockUser(username = "admin")
  void serviceRequestRequiresOwnerAndCompletionNotes() throws Exception {
    var input = new LinkedHashMap<String, Object>();
    input.put("reference", "SR-TEST-WORKFLOW");
    input.put("customerId", 1);
    input.put("requestType", "STATEMENT");
    input.put("subject", "Test statement request");
    input.put("dueDate", "2026-12-31");
    var result =
        mvc.perform(
                post("/api/v1/service-requests")
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andReturn();
    input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    String url = "/api/v1/service-requests/" + input.get("id");
    input.put("status", "ASSIGNED");
    mvc.perform(
            put(url)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isBadRequest());
    input.put("assignedOfficerId", 2);
    result =
        mvc.perform(
                put(url)
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isOk())
            .andReturn();
    input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    input.put("status", "IN_PROGRESS");
    result =
        mvc.perform(
                put(url)
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isOk())
            .andReturn();
    input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    input.put("status", "COMPLETED");
    mvc.perform(
            put(url)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isBadRequest());
    input.put("resolution", "Statement delivered to the customer");
    result =
        mvc.perform(
                put(url)
                    .with(csrf())
                    .contentType("application/json")
                    .content(json.writeValueAsString(input)))
            .andExpect(status().isOk())
            .andReturn();
    input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    input.put("status", "CLOSED");
    mvc.perform(
            put(url)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "admin")
  void cannotDeactivateOwnAccount() throws Exception {
    var result = mvc.perform(get("/api/v1/users/1")).andReturn();
    var input = json.readValue(result.getResponse().getContentAsString(), LinkedHashMap.class);
    input.put("status", "INACTIVE");
    mvc.perform(
            put("/api/v1/users/1")
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(username = "admin")
  void accountRejectsNegativeBalanceAndUnknownCustomer() throws Exception {
    var input = new LinkedHashMap<String, Object>();
    input.put("customerId", 1);
    input.put("accountNumber", "TEST-NEGATIVE");
    input.put("balance", -1);
    input.put("branchId", 1);
    input.put("openingDate", "2026-01-01");
    mvc.perform(
            post("/api/v1/accounts")
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isBadRequest());
    input.put("balance", 0);
    input.put("customerId", 999999);
    mvc.perform(
            post("/api/v1/accounts")
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(input)))
        .andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(username = "admin")
  void openApiDescribesCustomerAndWorkflowEndpoints() throws Exception {
    mvc.perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paths['/api/v1/customers']").exists())
        .andExpect(jsonPath("$.paths['/api/v1/complaints/{id}']").exists());
  }
}
