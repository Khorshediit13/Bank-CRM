package com.bankcrm.security;

import java.util.*;

public final class Permissions {

  public static final Set<String> ROLES =
      Set.of(
          "SUPER_ADMIN",
          "ADMIN",
          "BRANCH_MANAGER",
          "RELATIONSHIP_MANAGER",
          "CUSTOMER_SERVICE",
          "AUDITOR");

  public static Set<String> of(String role) {

    var p = new HashSet<>(Set.of("CUSTOMER_VIEW", "REPORT_VIEW"));

    if (role.equals("AUDITOR")) {
      p.add("AUDIT_VIEW");
      return p;
    }

    p.addAll(
        Set.of(
            "CUSTOMER_CREATE",
            "CUSTOMER_UPDATE",
            "ACCOUNT_MANAGE",
            "INTERACTION_MANAGE",
            "COMPLAINT_MANAGE",
            "REQUEST_MANAGE",
            "TASK_MANAGE",
            "DOCUMENT_MANAGE"));

    if (Set.of("SUPER_ADMIN", "ADMIN", "BRANCH_MANAGER").contains(role)) p.add("AUDIT_VIEW");

    if (Set.of("SUPER_ADMIN", "ADMIN").contains(role))
      p.addAll(Set.of("USER_MANAGE", "ORG_MANAGE", "CUSTOMER_DELETE"));

    return p;
  }
}
