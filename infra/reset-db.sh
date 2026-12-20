#!/usr/bin/env bash
# Deletes the PostgreSQL data volume and starts an empty database.
# The API recreates the schema with Flyway when it starts again.
# Caddy's certificates (caddy-data volume) are kept.
#
# Usage: infra/reset-db.sh [-y]   (-y skips the confirmation prompt)
set -euo pipefail

cd "$(dirname "$0")"

compose() {
  docker compose -f compose.yaml --env-file .env "$@"
}

# The project name is fixed in compose.yaml ("name: catzilla").
volume="catzilla_db-data"

if [[ "${1:-}" != "-y" ]]; then
  read -r -p "Permanently delete all data in the catzilla database? [y/N] " answer
  [[ "$answer" == [yY] ]] || { echo "Aborted."; exit 1; }
fi

api_was_running=false
if [[ -n "$(compose ps -q --status running api)" ]]; then
  api_was_running=true
fi

echo "Stopping api and db..."
compose stop api db
compose rm -f db

if docker volume inspect "$volume" >/dev/null 2>&1; then
  echo "Removing volume $volume..."
  docker volume rm "$volume"
fi

echo "Starting an empty database..."
compose up -d --wait db

if $api_was_running; then
  echo "Starting api (Flyway recreates the schema)..."
  compose up -d api
else
  echo "api was not running; start it (or restart it in your IDE) to recreate the schema."
fi

echo "Done."
