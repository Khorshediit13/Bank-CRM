# BankCRM

## Build from source

Use Java 21. From the project directory run `mvnw.cmd clean package` on Windows or `./mvnw clean package` on Linux/macOS. Windows users can then open `Start-BankCRM.cmd` for the local H2 demo. See [RUN-GUIDE.md](RUN-GUIDE.md) for setup steps and [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) for the MySQL and HTTPS deployment.

A Java 21 / Spring Boot 3.5.16 modular monolith implementing the BankCRM Test Project Architecture Plan. Vanilla JavaScript, HTML and CSS frontend; Spring Security sessions, JPA, Flyway, MySQL, OpenAPI, JUnit and Mockito.

## Start in Eclipse

1. Open this project as **Maven → Existing Maven Projects**. Do not create a new Web Project.
2. **Window → Preferences → Java → Installed JREs**: choose a JDK 21 installation. Set the project compiler to Java 21.
3. Right-click the project → **Maven → Update Project**. Wait for dependencies to finish downloading.
4. Right-click `src/main/java/com/bankcrm/BankcrmApplication.java` → **Run As → Java Application**. Do not use Run on Server. Embedded Tomcat starts automatically.
5. Open **http://localhost:8080**. If another project uses 8080, stop that other process or set `PORT` for this project.

Without an explicit profile, the application uses the `demo` profile: persistent local H2 data and synthetic records, bound to 127.0.0.1. This is the quickest local demonstration; the MySQL setup below is the intended PDF database configuration.

The admin username is `admin`. Before the first start, supply a unique `BOOTSTRAP_PASSWORD` (at least 6 characters, at most 72 UTF-8 bytes) in Eclipse Run Configurations → Environment. Alternatively, for the local demo only, create `config/local-secrets.properties` in the project root containing `bankcrm.bootstrap-password=YOUR_UNIQUE_PASSWORD`. This file is ignored by Git and is not included in the distribution. When running in Eclipse, set the run configuration's working directory to the project root.

After login, use **Change password** in the top bar. Enter the current password and a new unique password. All existing sessions are invalidated; sign in again. The bootstrap value does not overwrite an already customized password.

The insecure historical passwords `1234` and `BankCRM!2026Demo` are retired at startup. An admin using either value is upgraded to the external bootstrap password. Other users using either value are disabled and assigned unusable random credentials; an admin must assign them unique passwords and reactivate them. Fresh demo employee accounts also have random passwords, with no shared public login.

Demo data remains in `data/bankcrm-full.mv.db`; uploaded documents remain in `data/documents`. The security upgrade adds a session-version column through Flyway without replacing your records. This application does not implement transfers, deposits or other real banking transactions.

See [Security review](docs/SECURITY-REVIEW.md) for PDF requirements, verification evidence and remaining production deployment conditions.

### Session keys

Each accepted authenticated API request rotates the session ID and sends the replacement in its cookie. The browser queues API calls and coordinates across tabs when Web Locks is available. Other clients should serialize API calls and use the updated session cookie from each response. Login creates a fresh ID and logout invalidates the session.

### Employee access and recovery

An authorized administrator provisions employees under **Employees & users** and assigns a role. Generate a temporary password in the employee form, copy it before saving, then deliver it directly to the verified employee over an approved private channel. Sign-in is available to provisioned employees. Employees who forget their password contact the administrator for a reset.

A temporary password issued through employee management expires after 24 hours and requires a new password at first sign-in. A reset revokes prior sessions and is recorded in Audit logs. Existing demo credentials issued before the expiry feature retain their original validity until changed or reset. Employees can change their own password from the workspace.

The local demo uses password sign-in. A bank deployment should use its approved employee identity provider with phishing-resistant MFA and centralized account lifecycle controls.

## Run with MySQL on your laptop

For a fresh installation, use a dedicated schema. If the server already contains an older two-table schema, leave it intact and use a new schema for Flyway.

1. Start the **MySQL Server service**. MySQL Workbench does not need to remain open.
2. Open `deploy/mysql-local.sql` in Workbench, replace its password placeholder, then execute it using your database administrator account. It creates `bankcrm_full` and a project-specific user.
3. In Eclipse: **Run → Run Configurations → Java Application → BankcrmApplication → Environment**. Add:

| Variable | Value |
|---|---|
| SPRING_PROFILES_ACTIVE | local |
| DB_USERNAME | bankcrm |
| DB_PASSWORD | The password you chose in step 2 |
| BOOTSTRAP_PASSWORD | Your new admin password, at least 6 characters and at most 72 UTF-8 bytes |

4. Apply → Run. Open http://localhost:8080. Sign in as `admin` using your bootstrap password.
5. This profile creates the initial admin, Principal Branch and Customer Relations department, without fictional customer records. Create employees and customers from the UI. The bootstrap password is used only when the database contains no users; changing the variable later does not reset existing passwords.

If your MySQL port or host differs, add `DB_URL=jdbc:mysql://localhost:3306/bankcrm_full?serverTimezone=UTC` with the correct values. Keep credentials in environment variables, not Git.

## Command line

With JDK 21 and Maven:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

After packaging:

```powershell
java -jar target/bankcrm-1.0.0.jar
```

Use the same environment variables as the Eclipse instructions for MySQL. `PORT` overrides 8080. The Maven wrapper downloads Maven on its first run.

## Features

- Session login/logout, BCrypt, six roles, API permissions, immediate role/deactivation enforcement, 15-minute idle timeout, 60-minute maximum sign-in duration and CSRF protection.
- Customer register, search/filter/pagination, identity and risk data, multiple addresses and a linked profile.
- Customer accounts: Savings, Current, DPS, FDR and Loan reference records.
- Phone/email/branch visit/SMS/meeting interaction history and follow-up dates.
- Complaints: OPEN → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED.
- Service requests: CREATED → ASSIGNED → IN_PROGRESS → COMPLETED → CLOSED; all nine request types.
- Tasks: TODO → IN_PROGRESS → DONE; owners, priorities, due dates and assignment notifications.
- Employees/users, branches, departments, role changes and last login.
- Customer documents: PDF/PNG/JPEG uploads up to 5 MB, authorized download, metadata and audit events.
- Audit logs and customer activity history with user ID, timestamps, IP, user agent and non-confidential before/after values.
- Dashboard statistics; customer, complaint, service request and officer-performance CSV reports.

## Code layout

```text
src/main/java/com/bankcrm/
  BankcrmApplication.java
  controller/       REST endpoints and permission checks
  service/          Validation, workflows and persistence orchestration
  repository/       JPA queries
  entity/           Persisted data and validation constraints
  security/         Authentication, role permissions and session protection
  audit/            Audit event creation
  config/           Initial bootstrap and role mapping
  exception/        Consistent API errors
src/main/resources/
  application*.yml
  db/migration/     Versioned schema and lookup data
  static/
    index.html
    login.html
    html/           Module page entry points
    css/app.css
    images/
    js/
      api.js        One shared HTTP client, CSRF and downloads
      auth.js       Login screen
      app.js        Shell/navigation
      forms.js      Shared forms and workflow controls
      table.js      Shared lists, filters and pagination
      profile.js    Linked customer details
      modules/      Separate field/column definitions for each entity
src/test/java/      Integration and Mockito unit tests
deploy/            MySQL, NGINX and backup setup
docs/              Requirements, architecture, API, test and handover notes
```

Separate resources keep presentation, styling and behavior independent. All fetch calls, including CSV/document downloads, use `js/api.js` and `/api/v1`. Customer and account endpoints remain distinct REST resources; a shared client avoids duplicated networking code. Module HTML files load the common renderer and select the appropriate page. To add an entity, add its backend resource plus a `js/modules` definition rather than duplicate all form/network code.

## Demo walkthrough

1. Sign in as admin and review the dashboard.
2. Create a customer with a unique CIF and NID/passport.
3. Open their profile; add an address, account, interaction and document.
4. Create a complaint, assign an officer, advance each workflow stage, and enter a resolution before resolving.
5. Create a service request and follow the analogous completion workflow.
6. Assign a follow-up task. Sign in as that officer to see notifications.
7. Export a report and inspect Audit logs / customer Activity.
8. Sign in as auditor to demonstrate read-only access.

## Documentation and verification

- [PDF requirement mapping](docs/REQUIREMENTS.md)
- [Architecture and permissions](docs/ARCHITECTURE.md)
- [API contract](docs/API.md)
- [Tests and remaining environment checks](docs/TESTING.md)
- [Linux / NGINX / backup instructions](docs/DEPLOYMENT.md)
- [Upgrade and Git handover](docs/HANDOVER.md)

OpenAPI JSON: `/v3/api-docs`; Swagger UI: `/swagger-ui/index.html`, after signing in. For interactive writes supply a current CSRF header as described in API.md.

## Officer assignment demonstration — 21 November 2026

See [বাংলা step-by-step demonstration](docs/DEMO-WORKFLOW-BN.md). Complaint/request/task pages have My assigned work and All workspace work filters, explicit owner labels and refresh controls. Only the assignee or a manager can update existing work; only managers can reassign and close complaints/requests. Completion notifications are sent to managers. Local demo employees use unique private credentials; see the guide.
