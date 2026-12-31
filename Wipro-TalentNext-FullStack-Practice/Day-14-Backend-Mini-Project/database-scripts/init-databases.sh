#!/bin/sh
set -eu

case "${MYSQL_USER:-}" in
  ""|*[!A-Za-z0-9_]*)
    echo "MYSQL_USER must contain only letters, digits, or underscores" >&2
    exit 1
    ;;
esac

mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS course_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS marks_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
GRANT ALL PRIVILEGES ON course_db.* TO '${MYSQL_USER}'@'%';
GRANT ALL PRIVILEGES ON marks_db.* TO '${MYSQL_USER}'@'%';
FLUSH PRIVILEGES;
SQL
