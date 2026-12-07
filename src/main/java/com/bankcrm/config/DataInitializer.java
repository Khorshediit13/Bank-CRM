package com.bankcrm.config;

import com.bankcrm.entity.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@org.springframework.core.annotation.Order(0)
public class DataInitializer implements CommandLineRunner {

  private final EntityManager em;
  private final PasswordEncoder encoder;
  private final boolean demo;
  private final String bootstrap;

  public DataInitializer(
      EntityManager em,
      PasswordEncoder encoder,
      @Value("${bankcrm.seed:false}") boolean demo,
      @Value("${bankcrm.bootstrap-password:}") String bootstrap) {
    this.em = em;
    this.encoder = encoder;
    this.demo = demo;
    this.bootstrap = bootstrap;
  }

  @Override
  @Transactional
  public void run(String... args) {

    if (em.createQuery("select count(u) from AppUser u", Long.class).getSingleResult() > 0) return;

    com.bankcrm.security.PasswordPolicy.validate(bootstrap);

    Branch main = new Branch();
    main.code = "B001";
    main.name = "Principal Branch";
    main.address = "Motijheel, Dhaka";
    em.persist(main);

    Department dept = new Department();
    dept.name = "Customer Relations";
    em.persist(dept);

    AppUser admin = new AppUser();
    admin.employeeId = "EMP-001";
    admin.name = "System Administrator";
    admin.username = "admin";
    admin.email = "admin@example.test";
    admin.branchId = main.id;
    admin.departmentId = dept.id;
    admin.role = "SUPER_ADMIN";
    admin.passwordHash = encoder.encode(bootstrap);
    em.persist(admin);

    if (!demo) return;

    Branch second = new Branch();
    second.code = "B002";
    second.name = "Dhanmondi Branch";
    second.address = "Dhanmondi, Dhaka";
    em.persist(second);

    AppUser officer = new AppUser();
    officer.employeeId = "EMP-002";
    officer.name = "Nadia Rahman";
    officer.username = "officer";
    officer.email = "nadia@example.test";
    officer.branchId = main.id;
    officer.departmentId = dept.id;
    officer.role = "RELATIONSHIP_MANAGER";
    officer.passwordHash = encoder.encode(java.util.UUID.randomUUID().toString());
    em.persist(officer);

    AppUser auditor = new AppUser();
    auditor.employeeId = "EMP-003";
    auditor.name = "Audit Reviewer";
    auditor.username = "auditor";
    auditor.email = "audit@example.test";
    auditor.branchId = main.id;
    auditor.departmentId = dept.id;
    auditor.role = "AUDITOR";
    auditor.passwordHash = encoder.encode(java.util.UUID.randomUUID().toString());
    em.persist(auditor);

    String[] names = {
      "Arif Hasan",
      "Farhana Ahmed",
      "Meghna Trading Ltd.",
      "Tasnim Akter",
      "Rafiq Uddin",
      "Ayesha Siddiqua",
      "Delta Textiles Ltd.",
      "Mahmud Karim"
    };

    String[] subjects = {
      "Debit card replacement",
      "Statement delivery delayed",
      "Update contact details",
      "Cheque book collection",
      "Internet banking access",
      "Account certificate",
      "Resolve service charge query",
      "Annual relationship review"
    };

    for (int i = 0; i < names.length; i++) {

      Customer c = new Customer();
      c.cif = String.format("CIF-%06d", i + 1);
      c.name = names[i];
      c.identityNumber = "DEMO-ID-" + (1001 + i);
      c.dateOfBirth = LocalDate.of(1985 + i, 3, 12);
      c.gender = i % 2 == 0 ? "MALE" : "FEMALE";
      c.mobile = "0170000000" + i;
      c.email = "customer" + (i + 1) + "@example.test";
      c.address = "Demo address, Dhaka";
      c.occupation = i % 3 == 2 ? "Business" : "Service";
      c.customerType = i == 2 || i == 6 ? "BUSINESS" : "INDIVIDUAL";
      c.riskCategory = i == 6 ? "HIGH" : i % 3 == 0 ? "MEDIUM" : "LOW";
      c.branchId = i % 3 == 0 ? second.id : main.id;
      em.persist(c);

      Account a = new Account();
      a.customerId = c.id;
      a.accountNumber = "100200300" + (10 + i);
      a.accountType = c.customerType.equals("BUSINESS") ? "CURRENT" : "SAVINGS";
      a.balance = new BigDecimal(125000 + i * 38700);
      a.branchId = c.branchId;
      a.openingDate = LocalDate.now().minusMonths(6 + i);
      em.persist(a);

      Task t = new Task();
      t.customerId = c.id;
      t.assignedOfficerId = officer.id;
      t.subject = subjects[i];
      t.description = "Review the customer profile and confirm the next action.";
      t.dueDate = LocalDate.now().plusDays(i - 2);
      t.priority = i < 2 ? "HIGH" : "NORMAL";
      t.status = i == 7 ? "DONE" : "TODO";
      em.persist(t);

      Interaction in = new Interaction();
      in.customerId = c.id;
      in.employeeId = officer.id;
      in.interactionType = i % 2 == 0 ? "PHONE" : "BRANCH_VISIT";
      in.subject = "Relationship check-in";
      in.description = "Discussed current service needs and confirmed contact information.";
      in.interactionDate = LocalDate.now().minusDays(i);
      in.followUpDate = LocalDate.now().plusDays(i + 1);
      in.status = "FOLLOW_UP";
      em.persist(in);

      if (i < 5) {
        Complaint cp = new Complaint();
        cp.reference = "CMP-2026-00" + (i + 1);
        cp.customerId = c.id;
        cp.category = i % 2 == 0 ? "Card services" : "Service quality";
        cp.subject = subjects[i];
        cp.description = "Customer requested a review and timely follow-up.";
        cp.priority = i == 0 ? "URGENT" : "NORMAL";
        cp.assignedOfficerId = i == 0 ? null : officer.id;
        cp.status = new String[] {"OPEN", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED"}[i];
        cp.dueDate = LocalDate.now().plusDays(i - 1);
        cp.resolution = i >= 3 ? "Reviewed and confirmed with customer." : null;
        em.persist(cp);
      }

      if (i < 4) {
        ServiceRequest sr = new ServiceRequest();
        sr.reference = "SR-2026-00" + (i + 1);
        sr.customerId = c.id;
        sr.requestType =
            new String[] {"DEBIT_CARD", "STATEMENT", "MOBILE_CHANGE", "CHEQUE_BOOK"}[i];
        sr.subject = subjects[i];
        sr.description = "Process the requested customer service.";
        sr.assignedOfficerId = i == 0 ? null : officer.id;
        sr.status = new String[] {"CREATED", "ASSIGNED", "IN_PROGRESS", "COMPLETED"}[i];
        sr.dueDate = LocalDate.now().plusDays(i + 1);
        sr.resolution = i == 3 ? "Request fulfilled; customer notified." : null;
        em.persist(sr);
      }
    }

    AuditLog log = new AuditLog();
    log.actor = "SYSTEM";
    log.action = "SEED";
    log.module = "demo";
    log.newValue = "Synthetic demonstration records created";
    em.persist(log);
  }
}
