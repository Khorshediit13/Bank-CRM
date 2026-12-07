# PDF security review

Scope: sections 21 (Security Requirements) and 22 (Audit Logging Requirements) of BankCRM_Test_Project_Architecture_Plan.pdf, plus the implemented login, upload and deployment surfaces. Java 21 and Spring Boot 3.x are retained. This is a code/configuration review with automated checks, not a penetration test or a guarantee of complete security.

| PDF condition | Implementation and evidence |
|---|---|
| HTTPS/TLS in deployment | NGINX TLS 1.2/1.3, canonical host redirect, unknown-host rejection, backend HTTPS enforcement, HSTS and Secure cookies in mysql profile. HttpsSecurityTest verifies redirect/HSTS; DeploymentGuardTest verifies unsafe startup rejection. Local NGINX/MySQL HTTPS staging and browser sign-in were verified. Public TLS deployment is pending a host and certificate. |
| Spring Security authentication | Server-side sessions; no public/default passwords; BCrypt credential comparison; generic failure messages; per-account/IP throttling; CSRF on login/logout/mutations; session ID rotation on login. |
| API role checks | Method permissions on business APIs, document/report authorization; DB role/deactivation refresh on every authenticated request; admin-only local API documentation, disabled documentation in deployment profile. Anonymous and auditor mutation checks exercise all business resources. |
| BCrypt/Argon2 passwords | BCrypt cost 12, minimum 6 characters (project policy) and maximum 72 UTF-8 bytes. Unique external bootstrap secret. Historical shared credentials retired. Self-service current-password verification and session-version invalidation after rotation/reset. |
| Server-side validation | Bean Validation and service validation for fields, references and workflows; query length bounds; unknown JSON rejection; server-only password hash/security version excluded from mass assignment. |
| Parameterized/JPA queries | JPA and bound query parameters, with fixed internal resource/table mappings. Injection-shaped search input is tested without changing data or query structure. |
| Protected secrets and logs | Environment/private ignored bootstrap file; no password/hash in JSON or audit snapshots; generic error bodies; SQL binding/exception detail logging disabled. NGINX access logs exclude query strings and referrers, and NGINX drops untrusted forwarding headers before supplying its own. Private config, data, backups and certificates excluded from source/archive. Operators must protect host storage and old Git history independently. |
| Session expiry | 15-minute inactivity timeout and 60-minute maximum sign-in duration, cookie-only sessions, HttpOnly and SameSite=Strict; Secure in deployment. Login and accepted authenticated API calls rotate the session ID. The browser queues API calls so it can use the replacement cookie. Password rotation revokes all user sessions on next request; logout clears session/cookie and client state. |
| Important-action audit | Actor ID/name, action/module/record, timestamp, remote IP/user agent and redacted old/new data. CRUD/workflows/assignments/roles are logged, plus login/failure/throttling/logout/password change and insecure-credential retirement. Authentication audit tests verify metadata and no plaintext password. |

## Additional safeguards

Documents are limited to 5 MB and PDF/PNG/JPEG. PDFBox parses PDFs, rejects encrypted, malformed, over-200-page and active/embedded content; images are decoded, pixel-limited and re-encoded to discard appended content/metadata. Filenames, paths and symlinks are checked, downloads are authorized and non-cacheable. This is content validation, not an antivirus service; add malware scanning/CDR for real customer-document deployment.

CSP restricts scripts/styles/forms to the same origin, disallows objects/framing, and uses no inline executable script. Referrer and permissions policies reduce browser exposure. Shared api.js handles CSRF and clears cached client state on expiry/logout. Passwords are never kept in browser storage.

## Dependencies and residual findings

Packaged runtime Maven dependencies were queried against OSV on 19 November 2026 (80 packages). Initial findings in Jackson, embedded Tomcat, commons-lang3 and Log4j were addressed using compatible patched versions: Jackson 2.21.7, Tomcat 10.1.61, commons-lang3 3.18.0 and Log4j 2.25.5. PDF validation uses PDFBox 3.0.8. This was a point-in-time review of the packaged dependencies.

Two findings remain for Spring Web MVC 6.2.19:

- GHSA-j9f9-w8pj-32f8 / CVE-2026-47890: SSE fragment handling. This app has no SSE/fragment endpoints.
- GHSA-pc63-qcmh-9cmg / CVE-2026-47884: XsltView path restrictions. This app has no XSLT view configuration.

Spring Security 6.5.11 also has published advisories for unused DPoP, WebAuthn and AesBytesEncryptor CBC functionality. This project uses form/session authentication and BCrypt, not those mechanisms. No applicable public patched 6.x version was available in Maven Central during the review. Retaining PDF-required Boot 3.x does not make these dependency findings disappear: obtain a supported patched vendor build or agree and test a framework upgrade before production approval. Re-scan before every deployment. OSV results are a point-in-time known-vulnerability check, not an analysis of all source, test/build tools or container images.

Sources: [Spring advisories](https://spring.io/security/), [Tomcat security](https://tomcat.apache.org/security-10.html), [Jackson 2.21.7](https://github.com/FasterXML/jackson/wiki/Jackson-Release-2.21.7), [Log4j security](https://logging.apache.org/security.html), [Spring session management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html), [OWASP uploads](https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html).

## Verification results

The final H2 suite passed 48 tests with no failures/errors/skips. The preceding 45-test suite also passed with isolated MySQL business integration tests (HTTPS context remains H2). Three additional H2 regression checks verify disabled-user session revocation, username limits and absence of registered XSLT views/resolvers or declared SSE/fragment handlers. A fresh packaged app passed 61 HTTP/security checks. Frontend unit checks passed. Current submission verification and reproducible commands are in [TESTING.md](TESTING.md). Existing customer data was not used for tests.

## Acceptance boundaries

The real deployment's DNS/TLS certificates, firewall, DB network encryption, file/backup access control, monitoring/alerting, retention and restore rehearsal have not been executed on this Windows laptop. The app's in-memory login limiter is designed for one instance; distributed deployments need shared enforcement. Audit records are application-level records, not tamper-proof external storage. These operational items and remaining dependency findings must be resolved for production approval. No GitHub commit or push was performed.

## Agreed laptop demonstration scope — 21 November 2026

The user explicitly selected Java 21 / Spring Boot 3.x and a laptop-only internship demo. The demo/local profiles bind only to loopback; publishing to a LAN or Internet is outside this scope. Real-domain TLS/certificates and Linux hosting acceptance are therefore not prerequisites for this local demonstration. They remain mandatory before deployment.

The two MVC dependency advisories have not been patched or suppressed. Source review and a regression test find no XSLT view/resolver or declared SSE/view-fragment handler in this application. This reduces applicability for the present demo; it is not proof that the framework is vulnerability-free. Changes adding those features must stop and reassess the dependency choice. The framework major version has not been changed, and no enterprise entitlement is assumed.

Official applicability and fixed-version references: [CVE-2026-47890](https://spring.io/security/cve-2026-47890/) and [CVE-2026-47884](https://spring.io/security/cve-2026-47884/).

The result is a tested local demonstration with explicit residual dependency risk, not a claim of 100% security. Restart the original Eclipse application to apply its migrations and credential upgrade; the actual customer database was not opened or replaced during verification.

## Assignment access update — 21 November 2026

Work records now enforce assignee-or-manager writes; reassignment and complaint/request closure require a manager role. Personal work queries derive ownership from the server-side authenticated principal. Read access remains shared under CUSTOMER_VIEW and is not branch-isolated. Opt-in demo-team initialization runs only in the demo profile and requires private per-user passwords; existing usernames are preserved. Fifty-one tests and 58 separate-session HTTP checks passed for this release. Previously documented dependency limitations remain.
