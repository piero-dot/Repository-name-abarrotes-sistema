#!/usr/bin/env bash
set -e
DB_HOST=${DB_HOST:-localhost}
DB_PORT=${DB_PORT:-3306}
DB_USER=${DB_USER:-root}
DB_NAME=${DB_NAME:-abarrotes_db}
mkdir -p backups
mysqldump -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p "$DB_NAME" > "backups/${DB_NAME}_$(date +%Y%m%d_%H%M%S).sql"
