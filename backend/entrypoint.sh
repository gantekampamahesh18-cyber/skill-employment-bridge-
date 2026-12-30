#!/bin/sh
set -eu
if [ -n "${DB_HOST:-}" ]; then
  export DB_URL="jdbc:mysql://${DB_HOST}/skill_bridge_db?sslMode=REQUIRED"
fi
exec java -jar /app/app.jar
