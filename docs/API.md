# API

Base path: `/api/v1`. Sign in first. JSON fields use camelCase. OpenAPI at `/v3/api-docs` is generated from the controllers; Swagger UI is `/swagger-ui/index.html`.

## Authentication sequence

1. GET `/auth/csrf`; retain the session cookie and returned `headerName`/`token`.
2. POST `/auth/login` with `application/x-www-form-urlencoded` fields `username` and `password`, the session cookie and the CSRF header.
3. GET `/auth/csrf` again after login to obtain the rotated token.
4. GET `/auth/me` to obtain the employee and permissions.
5. Include the cookie on subsequent requests and the current CSRF header on POST, PUT and DELETE.
6. POST `/auth/logout` with the same protection; success returns 204.

`js/api.js` implements this for the frontend. Swagger's write requests need the CSRF header; use the browser application or a cookie-aware API client to exercise protected mutations.

## Resources

| Resource | Supported actions |
|---|---|
| customers | GET paginated list, GET /id, POST, PUT /id, DELETE /id |
| accounts, interactions, complaints, service-requests, tasks | GET paginated list, GET /id, POST, PUT /id |
| users, branches, departments | GET list, GET /id, POST, PUT /id; management permissions required for writes |
| addresses | GET list by customerId, GET /id, POST, PUT /id |
| documents | GET ?customerId=ID; POST multipart file + customerId; GET /id/download |
| customers/ID/activity | GET paginated customer audit history |
| notifications | GET own paginated list; POST /id/read |
| audit-logs | GET list and GET /id, AUDIT_VIEW required |
| lookups/officers | GET active non-auditor officers |
| lookups/types | GET account, interaction, complaint and request catalogs |
| lookups/roles | GET roles and permissions, USER_MANAGE required |
| reports/dashboard | GET statistics |
| reports/customers.csv | GET customer report |
| reports/complaints.csv | GET complaint report |
| reports/service-requests.csv | GET request report |
| reports/officer-performance.csv | GET officer report |

List parameters: `search`, `status`, `page` (zero based), `size` (1–100); linked resources also accept `customerId`. Standard page response includes `content`, `totalElements`, `totalPages`, `first`, `last`. GET errors are JSON. Validation errors return 400, unauthenticated 401, forbidden 403, missing 404, stale versions/unique/FK conflicts 409, oversize uploads 413.

Example create customer body:

```json
{
  "cif": "CIF-000100",
  "name": "Example Customer",
  "identityNumber": "TEST-PASSPORT-100",
  "mobile": "01700000100",
  "address": "Example address",
  "customerType": "INDIVIDUAL",
  "riskCategory": "LOW",
  "branchId": 1,
  "status": "ACTIVE"
}
```

For updates, GET the current record, edit its fields, and PUT it back including `version`. Workflow transitions are sequential and require an active operational officer after the initial stage. Complaint resolution / service completion notes are mandatory before finishing. New user passwords need at least 6 characters and at most 72 UTF-8 bytes. Password hashes and document storage paths are excluded from JSON responses.

## Password rotation

`POST /api/v1/auth/password` requires authentication and the session CSRF header. JSON fields: `currentPassword`, `newPassword`. Returns 204 and invalidates all sessions for that user. Wrong current password, reused password, fewer than 12 characters or more than 72 UTF-8 bytes returns 400. Login is rate-limited with 429 and `Retry-After: 60`. Passwords and hashes are excluded from API/audit output.

## Work ownership

GET complaints, service-requests and tasks accept `mine=true` to filter by the authenticated user; client-provided user IDs are not trusted for this filter. Existing work updates require the assignee or SUPER_ADMIN/ADMIN/BRANCH_MANAGER. Only these manager roles can reassign work or close complaints/requests. Read access remains shared according to existing view permissions. Completion notifies managers; audit records include STATUS_CHANGE. There is no live push: reload the page/list to fetch updated state.

## Form options

Signed-in employees can load dropdown values with `GET /api/v1/lookups/form-options`. Account types, interaction types, complaint categories, service request types and roles come from database tables. The API also returns the statuses and priorities used by server validation. Customer, branch, department and officer options use their existing record endpoints.
