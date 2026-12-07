package com.bankcrm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.bankcrm.audit.AuditService;
import com.bankcrm.entity.Customer;
import com.bankcrm.security.RoleService;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CrmServiceTest {
  @Mock EntityManager em;
  @Mock Validator validator;
  @Mock AuditService audit;
  @Mock PasswordEncoder passwords;
  @Mock RoleService roles;
  @InjectMocks CrmService service;

  @Test
  void missingRecordReturnsNotFound() {
    var error = assertThrows(ResponseStatusException.class, () -> service.get(Customer.class, 88L));
    assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    verifyNoInteractions(audit);
  }

  @Test
  void staleUpdateNeverWritesOrAudits() {
    Customer stored = new Customer();
    stored.id = 9L;
    stored.version = 4L;
    Customer incoming = new Customer();
    incoming.version = 3L;
    when(em.find(Customer.class, 9L)).thenReturn(stored);
    var error =
        assertThrows(
            ResponseStatusException.class,
            () -> service.save(Customer.class, 9L, incoming, "customers"));
    assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    verify(em, never()).persist(any());
    verify(em, never()).flush();
    verifyNoInteractions(audit);
  }
}
