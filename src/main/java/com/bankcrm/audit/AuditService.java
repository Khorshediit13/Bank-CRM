package com.bankcrm.audit;

import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.*;

@Service
public class AuditService {

  private final AuditLogRepository repo;
  private final AppUserRepository users;

  public AuditService(AuditLogRepository repo, AppUserRepository users) {
    this.repo = repo;
    this.users = users;
  }

  public void authentication(
      String action,
      jakarta.servlet.http.HttpServletRequest request,
      org.springframework.security.core.Authentication auth) {
    AuditLog entry = new AuditLog();
    entry.actor = auth == null ? "ANONYMOUS" : auth.getName();
    users.findByUsername(entry.actor).ifPresent(u -> entry.userId = u.id);
    entry.action = action;
    entry.module = "auth";
    entry.ipAddress = request.getRemoteAddr();
    String agent = request.getHeader("User-Agent");
    entry.userAgent = agent == null ? null : agent.substring(0, Math.min(agent.length(), 1000));
    repo.save(entry);
  }

  public void record(String action, String module, Long id, String oldValue, String newValue) {

    recordForCustomer(action, module, id, oldValue, newValue, null);
  }

  public void recordForCustomer(
      String action, String module, Long id, String oldValue, String newValue, Long customerId) {

    AuditLog a = new AuditLog();
    a.customerId = customerId;
    var auth = SecurityContextHolder.getContext().getAuthentication();

    a.actor = auth == null ? "SYSTEM" : auth.getName();
    users.findByUsername(a.actor).ifPresent(u -> a.userId = u.id);
    a.action = action;
    a.module = module;
    a.recordId = id;
    a.oldValue = oldValue;
    a.newValue = newValue;

    if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes s) {

      a.ipAddress = s.getRequest().getRemoteAddr();
      String ua = s.getRequest().getHeader("User-Agent");
      a.userAgent = ua == null ? null : ua.substring(0, Math.min(ua.length(), 1000));
    }

    repo.save(a);
  }
}
