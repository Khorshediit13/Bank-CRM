# Verification and demo

## Automated tests

With JDK 21, run the following from the project root:

```powershell
.\mvnw.cmd clean verify
```

The submission source passed 56 Maven tests with no failures, errors or skips. Tests cover customer and account validation, lookup catalogs, complaint and service-request transitions, role restrictions, audit events, document validation and session rotation/expiry.

To reproduce frontend checks with Node.js:

```powershell
node --experimental-default-type=module scripts/frontend-test.mjs
```

The default test datasource is isolated H2. If testing with MySQL, use a dedicated disposable schema. The suite creates and updates fixtures.

## Local HTTPS verification

The local demonstration used NGINX and Spring Boot over HTTPS with a separate database service. After the demonstration database was moved to XAMPP MariaDB, 25 HTTPS checks passed. They exercised sign-in, backend dropdown options, customer search, account and interaction creation, complaint and service-request closure, and audit log access. phpMyAdmin showed all 21 project tables plus the Flyway history table. The repository uses the deployment configuration documented in DEPLOYMENT.md for a fresh installation.

## Supervisor walkthrough

1. Start the application using README.md or RUN-GUIDE.md.
2. Sign in as admin and show the dashboard and employee roles.
3. Create a synthetic customer and confirm the record through search.
4. Add an account and show the Account Type options returned by the backend.
5. Assign a complaint, record the resolution and close it. Find the status history in Audit logs.
6. Sign in as an auditor and confirm the account can view records without changing them.

## Deployment acceptance

Linux host deployment, public firewall and paired database/document backup restore require verification on the intended host. See DEPLOYMENT.md.
