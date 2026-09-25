package com.bankcrm;

import com.bankcrm.repository.AccountRepository;
import com.bankcrm.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Week2DemoTests {
    @Autowired org.springframework.web.context.WebApplicationContext context;
    MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired CustomerRepository customers;
    private final String customer = "{\"name\":\"Demo Customer\",\"email\":\"demo@example.com\",\"phone\":\"01700000000\",\"address\":\"Dhaka\"}";
    private final String account = "{\"accountNumber\":\"DEMO-1001\",\"accountType\":\"Savings\",\"balance\":1000}";

    @BeforeEach
    void clearTestDatabase() {
        mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context).apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity()).build();
        accounts.deleteAll();
        customers.deleteAll();
    }

    @Test
    void anonymousUsersCanOnlySeeLoginAndCsrf() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(get("/api/customers")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/accounts")).andExpect(status().isUnauthorized());
        mvc.perform(get("/customers.html")).andExpect(redirectedUrl("/index.html"));
    }

    @Test
    void loginCreatesSessionAndLogoutInvalidatesIt() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf()).param("username", "admin").param("password", "wrong"))
                .andExpect(status().isUnauthorized());
        var result = mvc.perform(post("/api/auth/login").with(csrf()).param("username", "admin").param("password", "BankCRM!2026Demo"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.authenticated").value(true)).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals(1800, session.getMaxInactiveInterval());
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.username").value("admin"));
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
    }

    @Test
    @WithMockUser
    void writesRequireCsrf() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(customer)).andExpect(status().isForbidden());
        assertEquals(0, customers.count());
    }

    @Test
    @WithMockUser
    void customerAccountWorkflowPreservesRelationship() throws Exception {
        mvc.perform(post("/api/customers").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(customer)).andExpect(status().isOk());
        long id = customers.findAll().getFirst().getId();
        mvc.perform(post("/api/accounts/customer/" + id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(account))
                .andExpect(status().isOk()).andExpect(jsonPath("$.customer.id").value(id));
        mvc.perform(get("/api/accounts/customer/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$[0].accountNumber").value("DEMO-1001"));
        mvc.perform(delete("/api/customers/" + id).with(csrf())).andExpect(status().isConflict());
        assertTrue(customers.existsById(id));
        mvc.perform(delete("/api/accounts/" + accounts.findAll().getFirst().getId()).with(csrf())).andExpect(status().isOk());
        mvc.perform(delete("/api/customers/" + id).with(csrf())).andExpect(status().isOk());
        assertEquals(0, customers.count());
    }

    @Test
    @WithMockUser
    void invalidCustomerAndMissingRecordsAreRejected() throws Exception {
        mvc.perform(post("/api/customers").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(customer.replace("demo@example.com", "bad"))).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/customers/99999").with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post("/api/accounts/customer/99999").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(account)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void duplicateAndInvalidAccountsAreRejected() throws Exception {
        mvc.perform(post("/api/customers").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(customer)).andExpect(status().isOk());
        long id = customers.findAll().getFirst().getId();
        mvc.perform(post("/api/accounts/customer/" + id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(account.replace("1000}", "-1}"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/accounts/customer/" + id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(account)).andExpect(status().isOk());
        mvc.perform(post("/api/accounts/customer/" + id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(account)).andExpect(status().isConflict());
        assertEquals(1, accounts.count());
    }

    @Test
    @WithMockUser
    void suppliedCustomerIdCannotOverwriteExistingRecord() throws Exception {
        mvc.perform(post("/api/customers").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(customer)).andExpect(status().isOk());
        long id = customers.findAll().getFirst().getId();
        String another = customer.replace("{", "{\"id\":" + id + ",").replace("Demo Customer", "Second Customer");
        mvc.perform(post("/api/customers").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(another)).andExpect(status().isOk());
        assertEquals(2, customers.count());
        assertEquals("Demo Customer", customers.findById(id).orElseThrow().getName());
    }
}
