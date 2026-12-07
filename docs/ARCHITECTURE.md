# Architecture

```mermaid
flowchart TD
  Browser[HTML / CSS / ES modules] -->|HTTPS and session cookie| Nginx[NGINX TLS and login rate limiting]
  Nginx --> App[Spring Boot / embedded Tomcat]
  App --> Security[Spring Security / RBAC / CSRF]
  Security --> Controllers[REST controllers]
  Controllers --> Service[CRM workflows and validation]
  Service --> JPA[JPA / repositories]
  Service --> Audit[Audit service]
  JPA --> DB[(MySQL)]
  Audit --> DB
  Controllers --> Files[Private document volume]
```

Session authentication uses HttpOnly, SameSite=Strict cookies, with Secure enabled for the HTTPS/MySQL deployment profile. Unsafe API requests require a CSRF token obtained from `/api/v1/auth/csrf`. A role/status refresh on each request applies employee deactivation and role changes to existing sessions.

`CrmService` centralizes validation and allowed state transitions. JPA foreign keys protect linked records. Each mutable record includes an optimistic version; PUT requires the version returned by GET. Flyway creates the database schema and lookup records. Physical customer deletion is blocked while related rows exist; inactive status is available instead.

## Role matrix

| Role | Read CRM/reports | Modify CRM | Audit logs | Users/org | Customer delete |
|---|---|---|---|---|---|
| SUPER_ADMIN | Yes | Yes | Yes | Yes | Yes |
| ADMIN | Yes | Yes | Yes | Yes, except super admins | Yes |
| BRANCH_MANAGER | Yes | Yes | Yes | No | No |
| RELATIONSHIP_MANAGER | Yes | Yes | No | No | No |
| CUSTOMER_SERVICE | Yes | Yes | No | No | No |
| AUDITOR | Yes | No | Yes | No | No |

Permissions are role based across this test-project workspace. Branches are organizational associations; this implementation does not claim branch-isolated tenancy. Notifications are limited to their recipient. The PDF does not prescribe branch row-level isolation.

## Relationship model

```mermaid
erDiagram
  branches ||--o{ users : employs
  departments ||--o{ users : organizes
  branches ||--o{ customers : serves
  customers ||--o{ accounts : holds
  customers ||--o{ customer_addresses : has
  customers ||--o{ customer_documents : provides
  customers ||--o{ interactions : contacts
  customers ||--o{ complaints : raises
  customers ||--o{ service_requests : requests
  users ||--o{ interactions : records
  users ||--o{ complaints : handles
  users ||--o{ tasks : owns
  users ||--o{ notifications : receives
  users ||--o{ audit_logs : performs
  users ||--o{ user_roles : assigned
  roles ||--o{ user_roles : grants
  roles ||--o{ role_permissions : includes
  permissions ||--o{ role_permissions : defines
```

## Future production model (design only)

```mermaid
flowchart TD
  Users --> Firewall --> WAF --> LB[Load balancer]
  LB --> App1[App server 1]
  LB --> App2[App server 2]
  App1 --> Pool[Database connection pools]
  App2 --> Pool
  Pool --> Primary[(MySQL primary)]
  Primary --> Replica[(MySQL replica)]
```

Moving to multiple application servers also requires a deliberate shared-session strategy and shared document storage; the current local session/file settings are for one application server. The PDF asks only for the one-server test deployment.
