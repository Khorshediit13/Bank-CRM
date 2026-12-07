package com.bankcrm.config;

import com.bankcrm.audit.AuditService;
import com.bankcrm.entity.AppUser;
import com.bankcrm.security.PasswordPolicy;
import com.bankcrm.security.RoleService;
import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
@Order(20)
@ConditionalOnProperty(name = "bankcrm.demo-team.enabled", havingValue = "true")
public class DemoTeamInitializer implements CommandLineRunner {
  private final EntityManager em;
  private final Environment env;
  private final PasswordEncoder encoder;
  private final RoleService roles;
  private final AuditService audit;

  public DemoTeamInitializer(
      EntityManager em,
      Environment env,
      PasswordEncoder encoder,
      RoleService roles,
      AuditService audit) {
    this.em = em;
    this.env = env;
    this.encoder = encoder;
    this.roles = roles;
    this.audit = audit;
  }

  @Transactional
  public void run(String... args) {
    var admin =
        em.createQuery("select u from AppUser u where u.username='admin'", AppUser.class)
            .getSingleResult();
    String[][] team = {
      {"cso", "Demo Customer Service", "CUSTOMER_SERVICE"},
      {"officer", "Demo Relationship Officer", "RELATIONSHIP_MANAGER"},
      {"manager", "Demo Branch Manager", "BRANCH_MANAGER"},
      {"auditor", "Demo Auditor", "AUDITOR"}
    };
    for (String[] row : team) {
      String username = "demo." + row[0];
      if (em.createQuery("select count(u) from AppUser u where u.username=:name", Long.class)
              .setParameter("name", username)
              .getSingleResult()
          > 0) continue;
      String password = env.getRequiredProperty("bankcrm.demo-team." + row[0] + "-password");
      PasswordPolicy.validate(password);
      AppUser user = new AppUser();
      user.username = username;
      user.employeeId = "DEMO-TEAM-" + row[0].toUpperCase(java.util.Locale.ROOT);
      user.name = row[1];
      user.role = row[2];
      user.status = "ACTIVE";
      user.branchId = admin.branchId;
      user.departmentId = admin.departmentId;
      user.passwordHash = encoder.encode(password);
      user.passwordChangeRequired = true;
      em.persist(user);
      em.flush();
      roles.assign(user.id, user.role);
      audit.record("CREATE", "users", user.id, null, "Local demonstration employee created");
    }
  }
}
