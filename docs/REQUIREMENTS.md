# PDF requirement mapping

Source: BankCRM_Test_Project_Architecture_Plan.pdf, six pages. The PDF defines a test project; its two-app/WAF/replica topology is explicitly future architecture, not a required live deployment.

| PDF sections | Implementation | Verification |
|---|---|---|
| 1–4, 18, 25: stack and modular monolith | Java 21, Spring Boot 3.5.16, Maven, Spring Security/JPA, MySQL, embedded Tomcat; separate controller/service/repository/security/audit packages | Maven build and MySQL integration suite |
| 5, 11–12: authentication, users and RBAC | Session login/logout; six roles; DB-backed permissions; password hashing; user/role/status/branch/department fields | Authentication, CSRF, role restrictions, self-deactivation protection and role-change tests |
| 6: customer management | All listed identity, personal, contact, type, risk, branch and status fields; linked accounts/interactions/complaints/requests/tasks/addresses/documents/activity | CRUD, search, stale version, FK and address/activity tests |
| 7: accounts | Customer-linked account number/type/balance/currency/status/branch/opening date; all five types | Account validation and FK tests |
| 8: interactions | All five types, customer, employee, subject, description, dates, priority/status | CRUD API, server validation, lookup FK |
| 9: complaints | Required fields and all five ordered stages, assigned officer, resolution requirement | Full workflow and skip-stage rejection tests |
| 10: requests | Nine request types and all five ordered stages, owner and completion notes | Full request workflow tests |
| 5, 23: tasks/follow-ups | Owners, optional customer, subject/description, priority/due date, ordered status, in-app notification | Assignment and notification ownership tests |
| 5, 11: organization | Branch and department administration; employee accounts and last login | CRUD APIs and role enforcement |
| 13–14: relational schema | All 21 named tables, migration history and relationship constraints | Table/catalog assertions on H2 and MySQL |
| 15–16: networking | Docker/Linux NGINX TLS → one app → one private MySQL; future scaling documented | Configuration supplied; real Linux/TLS deployment remains environment acceptance |
| 17, 20: frontend | HTML entry files, separate CSS, ES modules, per-entity definitions, one shared API client | All module imports and HTML asset paths checked; HTTP asset tests |
| 19: REST | `/api/v1` resources, customer GET/list/POST/PUT/DELETE, server search/filter/pagination | MockMvc integration tests and OpenAPI generation |
| 21: security | CSRF, BCrypt, server validation, JPA parameters, method authorization, idle expiry, protected documents, no credential response/logging | Authentication/authorization, invalid input, secret omission, document type checks |
| 22: audit | user_id, action/module/record, non-confidential before/after values, IP/user agent/time; customer updates, workflow, assignment, role and login events | Customer activity and role/workflow audit assertions |
| 23 phases 8–9: dashboard/reports | Customer/account/interaction/activity and workload counts; complaint distribution; customer/complaint/request/officer CSV | Dashboard and CSV integration tests |
| 23 phase 10: tests/deployment/backups | JUnit + Mockito, MySQL tests, OpenAPI, Linux/NGINX setup, paired DB/document backup script | See TESTING.md and DEPLOYMENT.md |

## Tables

`users`, `roles`, `permissions`, `user_roles`, `role_permissions`, `branches`, `departments`, `customers`, `customer_addresses`, `customer_documents`, `accounts`, `account_types`, `interactions`, `interaction_types`, `complaints`, `complaint_categories`, `service_requests`, `service_request_types`, `tasks`, `notifications`, `audit_logs`.

## Explicit design choices

- Session authentication is one of the PDF's permitted alternatives; JWT is not required.
- One role is assigned to each employee in the UI; `user_roles` records the relationship, and `role_permissions` provides the authority set. Role administration is through employee role assignment; arbitrary permission editing is not exposed.
- Account balance is maintained as a reference value. There is no payment or core-banking integration.
- Notifications are in-app assignment/update notifications. Email/SMS delivery, antivirus scanning and external identity verification are not claimed.
- Audit snapshots deliberately omit NID/passport, addresses, passwords and uploaded file contents. Status, ownership, type, priority and role changes are retained.
- UI folders use `static/html`, `static/css`, `static/js` to preserve the supervisor's requested separation; these provide the same modules as the suggested frontend tree.
- H2 is an optional local demo/test convenience; the `local` and `mysql` profiles use MySQL.
