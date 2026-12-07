package com.bankcrm;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bankcrm.repository.AppUserRepository;
import com.bankcrm.security.LoginAttemptLimiter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityHardeningTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired JdbcTemplate jdbc;
  @Autowired AppUserRepository users;
  @Autowired LoginAttemptLimiter limiter;
  @Autowired org.springframework.context.ApplicationContext context;
  private static final String PASSWORD = "TestOnly!Admin-2026";

  @Test
  void temporaryPasswordBlocksWorkUntilChanged() throws Exception {
    var account = users.findByUsername("admin").orElseThrow();
    account.passwordChangeRequired = true;
    account.temporaryPasswordExpiresAt = java.time.Instant.now().plusSeconds(60);
    users.saveAndFlush(account);
    var session = signIn();
    mvc.perform(get("/api/v1/auth/me").session(session))
      .andExpect(status().isOk()).andExpect(jsonPath("$.user.passwordChangeRequired").value(true));
    for (String path : List.of("customers", "reports/dashboard", "notifications", "users"))
      mvc.perform(get("/api/v1/" + path).session(session)).andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
    mvc.perform(post("/api/v1/auth/password").session(session).with(csrf())
      .contentType("application/json").content(json.writeValueAsString(Map.of(
        "currentPassword", PASSWORD, "newPassword", "S7!qV2"))))
      .andExpect(status().isNoContent());
    assertFalse(users.findByUsername("admin").orElseThrow().passwordChangeRequired);
    assertTrue(session.isInvalid());
    assertNull(account.temporaryPasswordExpiresAt);
  }

  @Test
  void expiredTemporaryPasswordRejectsExistingAndNewSessions() throws Exception {
    var session = signIn();
    var account = users.findByUsername("admin").orElseThrow();
    account.passwordChangeRequired = true;
    account.temporaryPasswordExpiresAt = java.time.Instant.now().minusSeconds(60);
    users.saveAndFlush(account);

    mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isUnauthorized());
    assertTrue(session.isInvalid());
    mvc.perform(post("/api/v1/auth/login").with(csrf())
            .param("username", "admin").param("password", PASSWORD))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").value("Invalid username or password"));
  }

  @Test
  void mvcDoesNotEnableTheFeaturesInOutstandingAdvisories() {
    assertTrue(
        context.getBeansOfType(org.springframework.web.servlet.view.xslt.XsltView.class).isEmpty());
    assertTrue(
        context
            .getBeansOfType(org.springframework.web.servlet.view.xslt.XsltViewResolver.class)
            .isEmpty());
    var mapping =
        context.getBean(
            "requestMappingHandlerMapping",
            org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
                .class);
    mapping
        .getHandlerMethods()
        .forEach(
            (route, method) -> {
              if (!method.getBeanType().getPackageName().startsWith("com.bankcrm")) return;
              String returnType = method.getMethod().getGenericReturnType().getTypeName();
              for (String unsupported :
                  List.of(
                      "SseEmitter",
                      "ResponseBodyEmitter",
                      "ServerSentEvent",
                      "FragmentsRendering",
                      "ModelAndView",
                      "XsltView")) assertFalse(returnType.contains(unsupported), method.toString());
              assertFalse(
                  route
                      .getProducesCondition()
                      .getProducibleMediaTypes()
                      .contains(org.springframework.http.MediaType.TEXT_EVENT_STREAM));
            });
  }

  @Test
  void successiveAuthenticatedApiRequestsRotateSessionId() throws Exception {
    var session = signIn();
    String before = session.getId();
    mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isOk());
    String replacement = session.getId();
    assertNotEquals(before, replacement);
    mvc.perform(get("/api/v1/customers").session(session)).andExpect(status().isOk());
    assertNotEquals(replacement, session.getId());
  }

  @Test
  void authenticatedSessionExpiresEvenWhenRecentlyUsed() throws Exception {
    var session = signIn();
    assertInstanceOf(java.time.Instant.class, session.getAttribute("BANKCRM_AUTH_EXPIRES_AT"));
    session.setAttribute("BANKCRM_AUTH_EXPIRES_AT", java.time.Instant.now().minusSeconds(1));
    mvc.perform(get("/api/v1/auth/me").session(session)).andExpect(status().isUnauthorized());
    assertTrue(session.isInvalid());
  }

  @Test
  void disablingAUserRevokesTheirExistingSession() throws Exception {
    var session = signIn();
    var user = users.findByUsername("admin").orElseThrow();
    user.status = "INACTIVE";
    users.saveAndFlush(user);
    mvc.perform(get("/api/v1/customers").session(session)).andExpect(status().isUnauthorized());
    assertTrue(session.isInvalid());
  }

  @Test
  @WithMockUser(username = "admin")
  void usernamesMustFitTheLoginLimit() throws Exception {
    var user = users.findByUsername("officer").orElseThrow();
    var data = json.convertValue(user, LinkedHashMap.class);
    data.put("username", "a".repeat(61));
    mvc.perform(
            put("/api/v1/users/" + user.id)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(data)))
        .andExpect(status().isBadRequest());
  }

  @AfterEach
  void clearLimiter() {
    ((Map<?, ?>) ReflectionTestUtils.getField(limiter, "attempts")).clear();
  }

  private MockHttpSession signIn() throws Exception {
    var session = new MockHttpSession();
    String before = session.getId();
    mvc.perform(
            post("/api/v1/auth/login")
                .session(session)
                .with(csrf())
                .param("username", "admin")
                .param("password", PASSWORD)
                .header("User-Agent", "Security test"))
        .andExpect(status().isOk());
    assertNotEquals(before, session.getId());
    return session;
  }

  @Test
  void protectedResourcesRejectAnonymous() throws Exception {
    for (String module :
        List.of(
            "customers",
            "accounts",
            "interactions",
            "complaints",
            "service-requests",
            "tasks",
            "users",
            "audit-logs",
            "notifications"))
      mvc.perform(get("/api/v1/" + module)).andExpect(status().isUnauthorized());
  }

  @Test
  void oldDemoPasswordsAreRejected() throws Exception {
    for (String value : List.of("1234", "BankCRM!2026Demo"))
      mvc.perform(
              post("/api/v1/auth/login")
                  .with(csrf())
                  .param("username", "admin")
                  .param("password", value))
          .andExpect(status().isUnauthorized());
  }

  @Test
  void loginNeedsCsrfAndIsThrottledWithoutNginx() throws Exception {
    mvc.perform(post("/api/v1/auth/login").param("username", "admin").param("password", PASSWORD))
        .andExpect(status().isForbidden());
    for (int i = 0; i < 10; i++)
      mvc.perform(
              post("/api/v1/auth/login")
                  .with(csrf())
                  .param("username", "missing-account")
                  .param("password", "wrong"))
          .andExpect(status().isUnauthorized());
    mvc.perform(
            post("/api/v1/auth/login")
                .with(csrf())
                .param("username", "missing-account")
                .param("password", "wrong"))
        .andExpect(status().isTooManyRequests())
        .andExpect(header().string("Retry-After", "60"));
  }

  @Test
  void passwordChangeRevokesBothSessions() throws Exception {
    var first = signIn();
    var second = signIn();
    mvc.perform(
            post("/api/v1/auth/password")
                .session(first)
                .with(csrf())
                .contentType("application/json")
                .content(
                    json.writeValueAsString(
                        Map.of("currentPassword", PASSWORD, "newPassword", "ChangedUnique!2026"))))
        .andExpect(status().isNoContent());
    assertTrue(first.isInvalid());
    mvc.perform(get("/api/v1/auth/me").session(second)).andExpect(status().isUnauthorized());
    assertTrue(second.isInvalid());
    assertEquals(
        1,
        jdbc.queryForObject(
            "select count(*) from audit_logs where action='PASSWORD_CHANGE' and"
                + " new_value='Credential updated'",
            Integer.class));
  }

  @Test
  void passwordChangeNeedsCurrentPasswordAndPolicy() throws Exception {
    var session = signIn();
    mvc.perform(
            post("/api/v1/auth/password")
                .session(session)
                .with(csrf())
                .contentType("application/json")
                .content(
                    json.writeValueAsString(
                        Map.of("currentPassword", "wrong", "newPassword", "ChangedUnique!2026"))))
        .andExpect(status().isBadRequest());
    mvc.perform(
            post("/api/v1/auth/password")
                .session(session)
                .with(csrf())
                .contentType("application/json")
                .content(
                    json.writeValueAsString(
                        Map.of("currentPassword", PASSWORD, "newPassword", "1234"))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void successfulLoginAuditHasRequestMetadataAndNoSecrets() throws Exception {
    var session = signIn();
    mvc.perform(get("/api/v1/auth/me").session(session))
        .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
        .andExpect(jsonPath("$.user.securityVersion").doesNotExist());
    var event =
        jdbc.queryForMap(
            "select user_id,ip_address,user_agent,new_value from audit_logs where action='LOGIN'"
                + " order by id desc limit 1");
    assertNotNull(event.get("user_id"));
    assertEquals("127.0.0.1", event.get("ip_address"));
    assertEquals("Security test", event.get("user_agent"));
    assertNull(event.get("new_value"));
    mvc.perform(post("/api/v1/auth/logout").session(session)).andExpect(status().isForbidden());
    mvc.perform(post("/api/v1/auth/logout").session(session).with(csrf()))
        .andExpect(status().isNoContent());
    assertTrue(session.isInvalid());
  }

  @Test
  @WithMockUser(username = "auditor")
  void auditorCannotMutateAnyBusinessModule() throws Exception {
    for (String module :
        List.of(
            "customers",
            "accounts",
            "interactions",
            "complaints",
            "service-requests",
            "tasks",
            "users",
            "branches",
            "departments",
            "addresses"))
      mvc.perform(
              post("/api/v1/" + module).with(csrf()).contentType("application/json").content("{}"))
          .andExpect(status().isForbidden());
    mvc.perform(
            multipart("/api/v1/documents")
                .file(new MockMultipartFile("file", "a.pdf", "application/pdf", "%PDF-".getBytes()))
                .param("customerId", "1")
                .with(csrf()))
        .andExpect(status().isForbidden());
    mvc.perform(get("/v3/api-docs")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "admin")
  void queryInjectionDoesNotReturnOtherRecords() throws Exception {
    mvc.perform(get("/api/v1/customers").param("search", "' OR 1=1 --"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(0));
    mvc.perform(
            post("/api/v1/customers")
                .with(csrf())
                .contentType("application/json")
                .content("{\"unexpectedField\":true}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(username = "admin")
  void secureHeadersAndNoCaching() throws Exception {
    mvc.perform(get("/api/v1/customers"))
        .andExpect(header().string("X-Content-Type-Options", "nosniff"))
        .andExpect(header().string("Referrer-Policy", "no-referrer"))
        .andExpect(
            header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
        .andExpect(
            header()
                .string(
                    "Content-Security-Policy",
                    org.hamcrest.Matchers.containsString("form-action 'self'")));
  }

  @Test
  @WithMockUser(username = "admin")
  void forgedCredentialFieldsCannotChangeStoredSecurityState() throws Exception {
    var u = users.findByUsername("officer").orElseThrow();
    String before = u.passwordHash;
    long version = u.securityVersion;
    var data = json.convertValue(u, LinkedHashMap.class);
    data.put("passwordHash", "forged");
    data.put("securityVersion", 999999);
    mvc.perform(
            put("/api/v1/users/" + u.id)
                .with(csrf())
                .contentType("application/json")
                .content(json.writeValueAsString(data)))
        .andExpect(status().isOk());
    assertEquals(before, u.passwordHash);
    assertEquals(version, u.securityVersion);
  }
}
