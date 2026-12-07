#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
backup_dir="backups/$(date -u +%Y%m%dT%H%M%SZ)"
mkdir -p "$backup_dir"
chmod 700 "$backup_dir"
umask 077
docker compose stop app
trap 'docker compose start app' EXIT
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" exec mysqldump --single-transaction --no-tablespaces -u "$MYSQL_USER" "$MYSQL_DATABASE"' > "$backup_dir/database.sql"
docker compose run --rm -T --no-deps --entrypoint tar app -czf - -C /app/data documents > "$backup_dir/documents.tar.gz"
printf 'Backup created: %s\n' "$backup_dir"
