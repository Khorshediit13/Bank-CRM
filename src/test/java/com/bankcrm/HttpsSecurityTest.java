package com.bankcrm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "bankcrm.security.require-https=true",
      "bankcrm.seed=false",
      "server.servlet.session.cookie.secure=true",
      "spring.datasource.url=jdbc:h2:mem:tls;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
    })
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HttpsSecurityTest {
  @Autowired MockMvc mvc;

  @Test
  void deploymentRedirectsHttpAndAddsHstsOnHttps() throws Exception {
    mvc.perform(get("/api/v1/auth/csrf"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("https://localhost/api/v1/auth/csrf"));
    mvc.perform(get("/api/v1/auth/csrf").secure(true))
        .andExpect(status().isOk())
        .andExpect(
            header()
                .string(
                    "Strict-Transport-Security", org.hamcrest.Matchers.containsString("max-age=")));
  }
}
