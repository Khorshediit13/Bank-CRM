package com.bankcrm.security;

import com.bankcrm.audit.AuditService;
import com.bankcrm.repository.AppUserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Objects;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class RequestSecurityFilter extends OncePerRequestFilter {
  public static final String VERSION = "BANKCRM_AUTH_VERSION";
  static final String EXPIRES_AT = "BANKCRM_AUTH_EXPIRES_AT";
  private final AppUserRepository users;
  private final RoleService roles;
  private final LoginAttemptLimiter limiter;
  private final AuditService audit;

  public RequestSecurityFilter(
      AppUserRepository users, RoleService roles, LoginAttemptLimiter limiter, AuditService audit) {
    this.users = users;
    this.roles = roles;
    this.limiter = limiter;
    this.audit = audit;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    if (req.getMethod().equals("POST")
        && req.getRequestURI().equals(req.getContextPath() + "/api/v1/auth/login")
        && !limiter.allow(req.getRemoteAddr(), req.getParameter("username"))) {
      audit.authentication("LOGIN_THROTTLED", req, null);
      res.setStatus(429);
      res.setHeader("Retry-After", "60");
      res.setContentType("application/json");
      res.getWriter()
          .write("{\"message\":\"Too many sign-in attempts. Wait one minute and retry.\"}");
      return;
    }
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
      var u = users.findByUsername(auth.getName()).orElse(null);
      var session = req.getSession(false);
      Object version = session == null ? null : session.getAttribute(VERSION);
      Object expiresAt = session == null ? null : session.getAttribute(EXPIRES_AT);
      if ((expiresAt instanceof java.time.Instant deadline && !deadline.isAfter(java.time.Instant.now()))
          || u == null
          || !"ACTIVE".equals(u.status)
          || u.temporaryPasswordExpired(java.time.Instant.now())
          || (version != null && !Objects.equals(version, u.securityVersion))) {
        SecurityContextHolder.clearContext();
        if (session != null) session.invalidate();
      } else {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (u.passwordChangeRequired && (path.startsWith("/api/") || path.startsWith("/v3/") || path.startsWith("/swagger-ui"))
            && !java.util.Set.of("/api/v1/auth/me", "/api/v1/auth/csrf", "/api/v1/auth/password", "/api/v1/auth/logout").contains(path)) {
          res.setStatus(403);
          res.setContentType("application/json");
          res.getWriter().write("{\"message\":\"Change your temporary password before continuing.\",\"code\":\"PASSWORD_CHANGE_REQUIRED\"}");
          return;
        }
        if (path.equals("/api/v1/auth/password") && req.getMethod().equals("POST")
            && !limiter.allowPasswordChange(u.username)) {
          res.setStatus(429);
          res.setHeader("Retry-After", "60");
          res.setContentType("application/json");
          res.getWriter().write("{\"message\":\"Too many password change attempts. Wait one minute and retry.\"}");
          return;
        }
        if (session != null && path.startsWith("/api/v1/")
            && !path.equals("/api/v1/auth/login") && !path.equals("/api/v1/auth/logout")) {
          synchronized (session) {
            String presentedId = req.getRequestedSessionId();
            if (presentedId != null && !presentedId.equals(session.getId())) {
              res.setStatus(401);
              res.setContentType("application/json");
              res.getWriter().write("{\"message\":\"This session key has expired. Please sign in again.\"}");
              return;
            }
            req.changeSessionId();
          }
        }
        req.getSession().setAttribute(VERSION, u.securityVersion);
        SecurityContextHolder.getContext()
            .setAuthentication(
                new UsernamePasswordAuthenticationToken(
                    u.username,
                    null,
                    roles.permissions(u.role).stream().map(SimpleGrantedAuthority::new).toList()));
      }
    }
    chain.doFilter(req, res);
  }
}
