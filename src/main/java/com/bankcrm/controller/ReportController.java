package com.bankcrm.controller;

import com.bankcrm.audit.AuditService;
import com.bankcrm.entity.*;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAuthority('REPORT_VIEW')")
public class ReportController {

  private final EntityManager em;
  private final AuditService audit;

  public ReportController(EntityManager em, AuditService audit) {
    this.em = em;
    this.audit = audit;
  }

  private long count(String jpql) {
    return em.createQuery(jpql, Long.class).getSingleResult();
  }

  @GetMapping("/dashboard")
  public Map<String, Object> dashboard() {

    var m = new LinkedHashMap<String, Object>();

    m.put("interactions", count("select count(i) from Interaction i"));
    m.put("activities", count("select count(a) from AuditLog a"));
    m.put("customers", count("select count(c) from Customer c"));
    m.put("accounts", count("select count(c) from Account c"));

    m.put(
        "openComplaints",
        count("select count(c) from Complaint c where c.status not in ('RESOLVED','CLOSED')"));

    m.put(
        "openRequests",
        count(
            "select count(c) from ServiceRequest c where c.status not in ('COMPLETED','CLOSED')"));

    m.put("pendingTasks", count("select count(c) from Task c where c.status <> 'DONE'"));

    m.put(
        "overdueTasks",
        em.createQuery(
                "select count(c) from Task c where c.status <> 'DONE' and c.dueDate < :today",
                Long.class)
            .setParameter("today", LocalDate.now())
            .getSingleResult());

    m.put(
        "complaintStatuses",
        em.createQuery(
                "select c.status,count(c) from Complaint c group by c.status", Object[].class)
            .getResultList());

    m.put(
        "customerRisks",
        em.createQuery(
                "select c.riskCategory,count(c) from Customer c group by c.riskCategory",
                Object[].class)
            .getResultList());

    m.put(
        "officerPerformance",
        em.createQuery(
                "select u.name,(select count(c) from Complaint c where"
                    + " c.assignedOfficerId=u.id),(select count(r) from ServiceRequest r where"
                    + " r.assignedOfficerId=u.id),(select count(t) from Task t where"
                    + " t.assignedOfficerId=u.id and t.status='DONE') from AppUser u where"
                    + " u.status='ACTIVE' and u.role<>'AUDITOR'",
                Object[].class)
            .getResultList());

    return m;
  }

  @GetMapping(value = "/{module}.csv", produces = "text/csv")
  public ResponseEntity<String> export(@PathVariable String module) {

    List<Object[]> rows;
    String header;

    switch (module) {
      case "customers" -> {
        header = "CIF,Name,Mobile,Type,Risk,Status";
        rows =
            em.createQuery(
                    "select c.cif,c.name,c.mobile,c.customerType,c.riskCategory,c.status from"
                        + " Customer c order by c.id",
                    Object[].class)
                .getResultList();
      }

      case "complaints" -> {
        header = "Reference,Subject,Priority,Status,Due date,Assigned officer ID";
        rows =
            em.createQuery(
                    "select c.reference,c.subject,c.priority,c.status,c.dueDate,c.assignedOfficerId"
                        + " from Complaint c order by c.id",
                    Object[].class)
                .getResultList();
      }

      case "service-requests" -> {
        header = "Reference,Subject,Type,Status,Due date,Assigned officer ID";
        rows =
            em.createQuery(
                    "select"
                        + " c.reference,c.subject,c.requestType,c.status,c.dueDate,c.assignedOfficerId"
                        + " from ServiceRequest c order by c.id",
                    Object[].class)
                .getResultList();
      }

      case "officer-performance" -> {
        header = "Officer,Complaints assigned,Requests assigned,Tasks completed";
        rows = (List<Object[]>) dashboard().get("officerPerformance");
      }

      default ->
          throw new org.springframework.web.server.ResponseStatusException(
              HttpStatus.NOT_FOUND, "Report not found");
    }

    StringBuilder csv = new StringBuilder(header + "\r\n");
    for (Object[] row : rows) {
      csv.append(
              Arrays.stream(row)
                  .map(ReportController::cell)
                  .collect(java.util.stream.Collectors.joining(",")))
          .append("\r\n");
    }

    audit.record("EXPORT", module, null, null, "rows=" + rows.size());

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bankcrm-" + module + ".csv")
        .body(csv.toString());
  }

  static String cell(Object value) {
    String s = value == null ? "" : value.toString();
    if (!s.isEmpty()
        && ("=+-@".indexOf(s.stripLeading().isEmpty() ? ' ' : s.stripLeading().charAt(0)) >= 0
            || Character.isWhitespace(s.charAt(0)))) s = "'" + s;
    return "\"" + s.replace("\"", "\"\"") + "\"";
  }
}
