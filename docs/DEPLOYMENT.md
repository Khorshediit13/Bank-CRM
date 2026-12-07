# Linux deployment and backups

The supplied deployment is one Spring Boot instance and one MySQL instance behind NGINX. Only ports 80/443 are published; MySQL has no host port mapping.

## Deployment

1. Install Docker Engine and the Docker Compose plugin on a Linux host.
2. Copy the source project to the host. Copy `.env.example` to `.env` and replace every placeholder with independently chosen passwords. Do not commit `.env`.
3. Obtain a TLS certificate for your actual hostname. Place its full chain at `deploy/certs/fullchain.pem` and private key at `deploy/certs/privkey.pem`. Restrict private-key access. No certificate is supplied.
4. Replace **every** `bankcrm.example.test` occurrence in `deploy/nginx.conf` with your actual hostname, including the redirect destination. Allow HTTPS and restricted administrative SSH in the host firewall; do not expose 3306 or 8080.
5. Run `docker compose up --build -d`. Check `docker compose ps` and `docker compose logs app`.
6. Open `https://YOUR_HOSTNAME`. Sign in as admin with BOOTSTRAP_PASSWORD; create employee users. The deployment profile does not seed demo customers or public demo passwords.

NGINX overwrites forwarded client headers; the mysql profile processes forwarded headers only behind this private proxy topology. Do not publish the app port directly when relying on that setting. Login rate limiting is enforced both in the application and NGINX. The application limit is per account and IP, resets after one minute and is local to the single process; restarting clears it. Use shared rate-limit storage if scaling to multiple app instances. Application data is stored in named volumes, not the container image.

## Consistent backups

From the project directory on Linux:

```bash
bash deploy/backup.sh
```

The script temporarily stops the app, dumps MySQL, archives uploaded documents, and restarts the app. Schedule during a maintenance window. Copy the resulting `backups/TIMESTAMP` directory to access-controlled off-host storage. Retention, encryption and restore frequency should follow the organization's agreed policy.

## Restore rehearsal

Use an isolated deployment, with the same schema/application version. Confirm your target before running restore commands. From the project root:

```bash
docker compose stop app
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql -u "$MYSQL_USER" "$MYSQL_DATABASE"' < backups/TIMESTAMP/database.sql
docker compose run --rm -T --no-deps --entrypoint tar app -xzf - -C /app/data < backups/TIMESTAMP/documents.tar.gz
docker compose start app
```

Verify login, row counts, customer profiles and sample document downloads. The SQL dump restores its tables; use it only on the intended restore target. Linux/NGINX/TLS and backup restore execution require a deployment host and were not executed on the Windows development machine.

## Security acceptance before public deployment

The `mysql` profile requires HTTPS, secure session cookies and disabled demo data. HTTP on `demo`/`local` is restricted to loopback. Never expose those profiles or the backend port to the Internet. Secure-cookie and HSTS behavior was tested at the application layer; a real host, certificate, reverse proxy and firewall still require operational validation.

The Compose database runs on a private internal network. Configure a verified TLS JDBC connection if the database moves across hosts or untrusted networks; the supplied internal-network JDBC URL does not provide database transport encryption. Restrict database, backup, local secret and certificate permissions. OS/container image updates, backup encryption and restore rehearsal are deployment responsibilities.

Review `SECURITY-REVIEW.md` before public use: the Spring 3.x dependency line retains two scanner findings for unused MVC features and vendor-only security patches for other unused Spring Security features. Move to a supported patched vendor release or plan a tested framework upgrade before production approval. Do not treat this project as penetration-tested or certified banking software.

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
