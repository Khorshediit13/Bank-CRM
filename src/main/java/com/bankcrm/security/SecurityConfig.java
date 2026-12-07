package com.bankcrm.security;

import com.bankcrm.audit.AuditService;
import com.bankcrm.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  UserDetailsService userDetailsService(AppUserRepository users, RoleService roles) {
    return name -> {
      var u =
          users
              .findByUsername(name)
              .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
      return User.withUsername(u.username)
          .password(u.passwordHash)
          .authorities(roles.permissions(u.role).toArray(String[]::new))
          .disabled(!"ACTIVE".equals(u.status))
          .credentialsExpired(u.temporaryPasswordExpired(java.time.Instant.now()))
          .build();
    };
  }

  @Bean
  SecurityFilterChain filterChain(
      HttpSecurity http,
      AppUserRepository users,
      AuditService audit,
      RoleService roles,
      LoginAttemptLimiter limiter,
      @Value("${bankcrm.security.require-https:false}") boolean https)
      throws Exception {
    if (https) http.requiresChannel(c -> c.anyRequest().requiresSecure());
    http.authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/",
                        "/index.html",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/html/**",
                        "/login.html",
                        "/api/v1/auth/csrf",
                        "/api/v1/auth/login",
                        "/error")
                    .permitAll()
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .hasAuthority("USER_MANAGE")
                    .anyRequest()
                    .authenticated())
        .csrf(c -> c.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
        .requestCache(c -> c.requestCache(new NullRequestCache()))
        .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
        .formLogin(
            f ->
                f.loginPage("/")
                    .loginProcessingUrl("/api/v1/auth/login")
                    .successHandler(
                        (req, res, auth) -> {
                          users
                              .findByUsername(auth.getName())
                              .ifPresent(
                                  u -> {
                                    u.lastLogin = java.time.Instant.now();
                                    users.save(u);
                                    req.getSession()
                                        .setAttribute(
                                            RequestSecurityFilter.VERSION, u.securityVersion);
                                  });
                          req.getSession().setAttribute(
                              RequestSecurityFilter.EXPIRES_AT,
                              java.time.Instant.now().plus(java.time.Duration.ofHours(1)));
                          audit.authentication("LOGIN", req, auth);
                          res.setContentType("application/json");
                          res.getWriter().write("{\"authenticated\":true}");
                        })
                    .failureHandler(
                        (req, res, e) -> {
                          audit.authentication("LOGIN_FAILED", req, null);
                          res.setStatus(401);
                          res.setContentType("application/json");
                          res.getWriter().write("{\"message\":\"Invalid username or password\"}");
                        }))
        .logout(
            l ->
                l.logoutUrl("/api/v1/auth/logout")
                    .addLogoutHandler((req, res, auth) -> audit.authentication("LOGOUT", req, auth))
                    .deleteCookies("JSESSIONID")
                    .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
        .exceptionHandling(
            e ->
                e.authenticationEntryPoint(
                        (req, res, ex) -> {
                          res.setStatus(401);
                          res.setContentType("application/json");
                          res.getWriter().write("{\"message\":\"Please sign in\"}");
                        })
                    .accessDeniedHandler(
                        (req, res, ex) -> {
                          res.setStatus(403);
                          res.setContentType("application/json");
                          res.getWriter()
                              .write(
                                  "{\"message\":\"Permission denied or session token expired."
                                      + " Refresh and try again.\"}");
                        }))
        .headers(
            h ->
                h.contentSecurityPolicy(
                        c ->
                            c.policyDirectives(
                                "default-src 'self'; script-src 'self'; style-src 'self'; img-src"
                                    + " 'self' data:; object-src 'none'; base-uri 'self';"
                                    + " frame-ancestors 'none'; form-action 'self'"))
                    .referrerPolicy(
                        c -> c.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                    .permissionsPolicyHeader(
                        c -> c.policy("camera=(), microphone=(), geolocation=()")))
        .addFilterBefore(
            new RequestSecurityFilter(users, roles, limiter, audit),
            UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }
}
