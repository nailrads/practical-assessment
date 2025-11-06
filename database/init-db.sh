#!/bin/bash
set -e

# Database initialization script for Organization Data Export Service
# Usage: ./init-db.sh [database_name] [username] [password]

DB_NAME=${1:-org_db}
DB_USER=${2:-testuser}
DB_PASS=${3:-testpass}
DB_HOST=${4:-localhost}

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

echo "Creating database: $DB_NAME"

# Drop and create database
mysql -h "$DB_HOST" --protocol=TCP -u"$DB_USER" -p"$DB_PASS" <<EOF
DROP DATABASE IF EXISTS $DB_NAME;
CREATE DATABASE $DB_NAME;
EOF

# Run schema creation
echo "Creating schema..."
mysql -h "$DB_HOST" --protocol=TCP -u"$DB_USER" -p"$DB_PASS" "$DB_NAME" < "$SCRIPT_DIR/schema.sql"

# Run data insertion
echo "Inserting data..."
mysql -h "$DB_HOST" --protocol=TCP -u"$DB_USER" -p"$DB_PASS" "$DB_NAME" < "$SCRIPT_DIR/data-sample.sql"

echo ""
echo "Database setup completed!"
echo "Please run 'mvn clean generate-sources' to generate jOOQ classes"

