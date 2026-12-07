# Upgrade handover

This is the full PDF-scoped implementation, replacing the earlier customer/account-only source. The original Git repository/history and previous MySQL schema are retained. The old application.properties is not used by the new version; configuration is through application YAML and environment variables. A separate source backup is taken before installing the replacement.

The default local demo stores records in persistent H2. The MySQL local profile defaults to `bankcrm_full`. Use a fresh schema for a new installation. A previously migrated schema can be selected with `DB_URL`.

After installing:

1. In Eclipse right-click the project → Refresh (no F5 needed).
2. Right-click → Maven → Update Project.
3. Confirm JDK 21 and run BankcrmApplication as a Java Application.
4. Use README instructions for demo or MySQL.
5. Review changed files in GitHub Desktop. Commit source, documentation, migrations and tests; do not commit .env, data/, target/, backups/ or certificates.
6. Commit and Push origin when you decide to publish. No GitHub commit or push is performed automatically by this delivery.

Before supervisor acceptance, walk through each module and record observations in TESTING.md. A passing automated suite is evidence for those tested cases, not a guarantee that every deployment or input is defect-free.

## Security upgrade, 19 November 2026

Stop the running app, Refresh the Eclipse project, run Maven → Update Project, then run with JDK 21 and the project root as working directory. The original laptop has a private `config/local-secrets.properties` bootstrap password; distributed copies require their own secret. The first secured start applies Flyway V3 and retires known insecure credentials without replacing customer data. Use Change password after signing in. See SECURITY-REVIEW.md and README.md; do not restore the removed DemoPasswordUpgrade class, which reintroduced a weak password.
