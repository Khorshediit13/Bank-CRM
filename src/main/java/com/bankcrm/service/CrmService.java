package com.bankcrm.service;

import com.bankcrm.audit.AuditService;
import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.security.Permissions;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import java.lang.reflect.*;
import java.time.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CrmService {

  private final com.bankcrm.security.RoleService roles;
  private final EntityManager em;
  private final Validator validator;
  private final AuditService audit;
  private final PasswordEncoder passwords;

  public CrmService(
      EntityManager em,
      Validator validator,
      AuditService audit,
      PasswordEncoder passwords,
      com.bankcrm.security.RoleService roles) {
    this.roles = roles;
    this.em = em;
    this.validator = validator;
    this.audit = audit;
    this.passwords = passwords;
  }

  public <T extends BaseRecord> T get(Class<T> type, long id) {
    T item = em.find(type, id);
    if (item == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
    return item;
  }

  public <T extends BaseRecord> T save(Class<T> type, Long id, T input, String module) {

    T target;
    String oldStatus = null;
    String before = null;

    if (id == null) {
      try {
        target = type.getDeclaredConstructor().newInstance();
      } catch (Exception e) {
        throw new IllegalStateException(e);
      }
    } else {
      target = get(type, id);
      if (input.version == null || !Objects.equals(target.version, input.version))
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "This record changed. Refresh before saving again.");
      oldStatus = stringField(target, "status");
      before = snapshot(target);
    }

    authorizeWorkChange(target, input, id);

    if (input instanceof AppUser u) prepareUser((AppUser) target, u, id);

    for (Field f : type.getDeclaredFields()) {

      if (Modifier.isStatic(f.getModifiers())
          || Set.of("passwordHash", "password", "lastLogin", "securityVersion", "passwordChangeRequired", "temporaryPasswordExpiresAt")
              .contains(f.getName())) continue;

      try {
        f.set(target, f.get(input));
      } catch (IllegalAccessException e) {
        throw new IllegalStateException(e);
      }
    }

    validate(target, id, oldStatus);

    var violations = validator.validate(target);
    if (!violations.isEmpty())
      throw new IllegalArgumentException(
          violations.stream()
              .map(v -> v.getPropertyPath() + ": " + v.getMessage())
              .sorted()
              .findFirst()
              .orElse("Invalid input"));

    if (id == null) em.persist(target);
    em.flush();

    if (target instanceof AppUser u) {
      roles.assign(u.id, u.role);
      if (((AppUser) input).password != null && !((AppUser) input).password.isBlank())
        audit.record(id == null ? "PASSWORD_ISSUED" : "PASSWORD_RESET", "users", u.id, null,
            "Temporary credential issued with 24-hour expiry");
    }

    Long customerId = target instanceof Customer ? target.id : longField(target, "customerId");

    audit.recordForCustomer(
        id == null ? "CREATE" : "UPDATE", module, target.id, before, snapshot(target), customerId);

    if (oldStatus != null && !Objects.equals(oldStatus, stringField(target, "status")))
      audit.recordForCustomer(
          "STATUS_CHANGE", module, target.id, oldStatus, stringField(target, "status"), customerId);

    Long assigned = longField(target, "assignedOfficerId");

    if (assigned != null) {
      Notification n = new Notification();
      n.userId = assigned;
      n.module = module;
      n.recordId = target.id;
      n.message =
          "Record #"
              + target.id
              + " "
              + module
              + " "
              + (id == null ? "assigned" : "updated")
              + " · "
              + stringField(target, "status");
      em.persist(n);
    }

    String finalStatus = stringField(target, "status");
    if (oldStatus != null
        && !Objects.equals(oldStatus, finalStatus)
        && Set.of("RESOLVED", "COMPLETED", "DONE").contains(finalStatus)) {
      for (AppUser manager :
          em.createQuery(
                  "select u from AppUser u where u.status='ACTIVE' and u.role in"
                      + " ('SUPER_ADMIN','ADMIN','BRANCH_MANAGER')",
                  AppUser.class)
              .getResultList()) {
        if (Objects.equals(manager.id, assigned)) continue;
        Notification notice = new Notification();
        notice.userId = manager.id;
        notice.module = module;
        notice.recordId = target.id;
        notice.message =
            module + " #" + target.id + " is " + finalStatus + " — review the completed work";
        em.persist(notice);
      }
    }
    return target;
  }

  public AppUser currentUser() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in");
    return em.createQuery("select u from AppUser u where u.username=:name", AppUser.class)
        .setParameter("name", auth.getName())
        .getSingleResult();
  }

  public static boolean workManager(AppUser user) {
    return Set.of("SUPER_ADMIN", "ADMIN", "BRANCH_MANAGER").contains(user.role);
  }

  public <T> Specification<T> assignedToMe(Specification<T> base, boolean mine) {
    if (!mine) return base;
    Long id = currentUser().id;
    return base.and((root, query, cb) -> cb.equal(root.get("assignedOfficerId"), id));
  }

  private void authorizeWorkChange(BaseRecord target, BaseRecord input, Long id) {
    if (!(input instanceof Complaint || input instanceof ServiceRequest || input instanceof Task))
      return;
    if (id == null) return;
    var actor = currentUser();
    if (workManager(actor)) return;
    if (!Objects.equals(longField(target, "assignedOfficerId"), actor.id))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Only the assigned officer or a manager can update this work");
    if (!Objects.equals(
        longField(target, "assignedOfficerId"), longField(input, "assignedOfficerId")))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Ask a manager to reassign this work");
    if ("CLOSED".equals(stringField(input, "status")))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "A manager must review and close this record");
  }

  private static Long longField(Object obj, String name) {
    try {
      return (Long) obj.getClass().getField(name).get(obj);
    } catch (Exception e) {
      return null;
    }
  }

  private static String snapshot(BaseRecord obj) {

    var map = new TreeMap<String, Object>();

    for (String field :
        List.of(
            "status",
            "role",
            "branchId",
            "departmentId",
            "assignedOfficerId",
            "priority",
            "riskCategory",
            "customerType",
            "accountType",
            "interactionType",
            "requestType",
            "dueDate",
            "followUpDate"))
      try {
        map.put(field, obj.getClass().getField(field).get(obj));
      } catch (Exception ignored) {
      }

    return map.toString();
  }

  private void prepareUser(AppUser target, AppUser input, Long id) {

    var principal = SecurityContextHolder.getContext().getAuthentication();

    var actor =
        em.createQuery("select u from AppUser u where u.username=:name", AppUser.class)
            .setParameter("name", principal.getName())
            .getSingleResult();

    if (input.role == null || !Permissions.ROLES.contains(input.role))
      throw new IllegalArgumentException("Invalid role");

    if (!actor.role.equals("SUPER_ADMIN")
        && (input.role.equals("SUPER_ADMIN") || (id != null && target.role.equals("SUPER_ADMIN"))))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Only a super administrator can manage super administrators");

    if (id != null
        && target.username.equals(actor.username)
        && (!Objects.equals(input.role, target.role)
            || !Objects.equals(input.status, target.status)
            || !Objects.equals(input.username, target.username)))
      throw new IllegalArgumentException("You cannot change your own role, status, or username");

    if (input.password != null && !input.password.isBlank()) {

      if (id != null && target.username.equals(actor.username))
        throw new IllegalArgumentException("Use Change password to update your own password");
      com.bankcrm.security.PasswordPolicy.validate(input.password, input.username, input.employeeId);

      target.passwordHash = passwords.encode(input.password);
      target.passwordChangeRequired = true;
      target.temporaryPasswordExpiresAt = java.time.Instant.now().plus(java.time.Duration.ofDays(1));
      target.securityVersion++;

    } else if (id == null)
      throw new IllegalArgumentException("A password is required for new users");
  }

  private static String stringField(Object obj, String name) {
    try {
      Object v = obj.getClass().getField(name).get(obj);
      return v == null ? null : v.toString();
    } catch (Exception e) {
      return null;
    }
  }

  private void choice(String value, String field, List<String> allowed) {
    if (value == null || !allowed.contains(value))
      throw new IllegalArgumentException("Invalid " + field);
  }

  private void catalogChoice(String value, String field, String table) {
    // Call sites supply only fixed catalog table names. The submitted code is a bound value.
    if (value == null || em.createNativeQuery("select code from " + table + " where code = :code")
        .setParameter("code", value).getResultList().stream().noneMatch(value::equals))
      throw new IllegalArgumentException("Invalid " + field);
  }

  private void reference(Class<? extends BaseRecord> type, Long id, boolean required) {
    if (id == null) {
      if (required) throw new IllegalArgumentException(type.getSimpleName() + " is required");
      return;
    }
    get(type, id);
  }

  private void officer(Long id, boolean required) {
    reference(AppUser.class, id, required);
    if (id != null) {
      var u = get(AppUser.class, id);
      if (!u.status.equals("ACTIVE") || u.role.equals("AUDITOR"))
        throw new IllegalArgumentException("Select an active operational officer");
    }
  }

  private void workflow(String current, String next, List<String> states) {

    int i = next == null ? -1 : states.indexOf(next);
    if (i < 0) throw new IllegalArgumentException("Invalid status");

    if (current == null && i != 0)
      throw new IllegalArgumentException("New records must start as " + states.getFirst());

    if (current != null && !current.equals(next) && states.indexOf(current) + 1 != i)
      throw new IllegalArgumentException("Follow the workflow: " + String.join(" → ", states));
  }

  private void validate(BaseRecord record, Long id, String old) {

    if (record instanceof CustomerAddress a) {
      reference(Customer.class, a.customerId, true);
      choice(a.addressType, "address type", FormOptions.ADDRESS_TYPE);
    }

    if (record instanceof Branch b) choice(b.status, "branch status", FormOptions.STATUS);

    if (record instanceof AppUser u) {
      reference(Branch.class, u.branchId, true);
      reference(Department.class, u.departmentId, true);
      choice(u.status, "user status", FormOptions.STATUS);
      if (u.username == null || !u.username.matches("[a-zA-Z0-9._-]{3,60}"))
        throw new IllegalArgumentException(
            "Username must be 3–60 letters, digits, dots, underscores or hyphens");
    }

    if (record instanceof Customer c) {
      if (c.gender != null && !c.gender.isBlank())
        choice(c.gender, "gender", FormOptions.GENDER);
      reference(Branch.class, c.branchId, true);
      choice(c.riskCategory, "risk category", FormOptions.RISK);
      choice(c.status, "customer status", FormOptions.STATUS);
      choice(c.customerType, "customer type", FormOptions.CUSTOMER_TYPE);
    }

    if (record instanceof Account a) {
      reference(Customer.class, a.customerId, true);
      reference(Branch.class, a.branchId, true);
      catalogChoice(a.accountType, "account type", "account_types");
      choice(a.status, "account status", FormOptions.ACCOUNT_STATUS);
      if (a.currency == null || !a.currency.matches("[A-Z]{3}"))
        throw new IllegalArgumentException("Use a three-letter currency code");
    }

    if (record instanceof Interaction i) {
      reference(Customer.class, i.customerId, true);
      officer(i.employeeId, true);
      catalogChoice(i.interactionType, "interaction type", "interaction_types");
      choice(i.priority, "priority", FormOptions.PRIORITY);
      choice(i.status, "interaction status", FormOptions.INTERACTION_STATUS);
      if (i.followUpDate != null
          && i.interactionDate != null
          && i.followUpDate.isBefore(i.interactionDate))
        throw new IllegalArgumentException("Follow-up cannot precede the interaction");
    }

    if (record instanceof Complaint c) {
      catalogChoice(c.category, "complaint category", "complaint_categories");
      reference(Customer.class, c.customerId, true);
      officer(c.assignedOfficerId, !"OPEN".equals(c.status));
      choice(c.priority, "priority", FormOptions.PRIORITY);
      workflow(old, c.status, FormOptions.COMPLAINT);
      if (Set.of("RESOLVED", "CLOSED").contains(c.status)
          && (c.resolution == null || c.resolution.isBlank()))
        throw new IllegalArgumentException("A resolution is required");
    }

    if (record instanceof ServiceRequest r) {
      reference(Customer.class, r.customerId, true);
      officer(r.assignedOfficerId, !"CREATED".equals(r.status));
      choice(r.priority, "priority", FormOptions.PRIORITY);
      catalogChoice(r.requestType, "request type", "service_request_types");
      workflow(old, r.status, FormOptions.REQUEST);
      if (Set.of("COMPLETED", "CLOSED").contains(r.status)
          && (r.resolution == null || r.resolution.isBlank()))
        throw new IllegalArgumentException("Completion notes are required");
    }

    if (record instanceof Task t) {
      reference(Customer.class, t.customerId, false);
      officer(t.assignedOfficerId, true);
      choice(t.priority, "priority", FormOptions.PRIORITY);
      workflow(old, t.status, FormOptions.TASK);
    }
  }

  public void deleteCustomer(long id) {
    var c = get(Customer.class, id);
    em.remove(c);
    em.flush();
    audit.recordForCustomer("DELETE", "customers", id, c.status, null, id);
  }

  public static <T> Specification<T> search(
      Class<T> type, String query, String status, Long customerId) {
    if (query != null && query.length() > 200)
      throw new IllegalArgumentException("Search must be at most 200 characters");
    if (status != null && status.length() > 50)
      throw new IllegalArgumentException("Invalid status filter");
    return (root, q, cb) -> {
      var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();

      if (query != null && !query.isBlank()) {

        String term =
            "%"
                + query
                    .toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_")
                + "%";

        var terms = new ArrayList<jakarta.persistence.criteria.Predicate>();

        for (String name :
            List.of(
                "name",
                "cif",
                "mobile",
                "email",
                "subject",
                "reference",
                "accountNumber",
                "code",
                "username",
                "actor",
                "action",
                "module"))
          try {
            type.getField(name);
            terms.add(cb.like(cb.lower(root.get(name)), term, '\\'));
          } catch (NoSuchFieldException ignored) {
          }

        if (!terms.isEmpty())
          predicates.add(cb.or(terms.toArray(jakarta.persistence.criteria.Predicate[]::new)));
      }

      if (status != null && !status.isBlank())
        try {
          type.getField("status");
          predicates.add(cb.equal(root.get("status"), status));
        } catch (NoSuchFieldException ignored) {
        }

      if (customerId != null)
        try {
          type.getField("customerId");
          predicates.add(cb.equal(root.get("customerId"), customerId));
        } catch (NoSuchFieldException ignored) {
        }

      return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
    };
  }

  public static Pageable page(int page, int size) {
    return PageRequest.of(
        Math.max(0, page),
        Math.max(1, Math.min(100, size)),
        Sort.by(Sort.Direction.DESC, "createdAt", "id"));
  }
}
