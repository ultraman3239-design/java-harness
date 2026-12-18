#!/usr/bin/env bash
set -euo pipefail
export PATH="/usr/bin:/bin:$PATH"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mvn -q test -Dtest=DbSchemaGenerator -Dharness.gen=true -DfailIfNoTests=false
echo "docs/generated/db-schema.md regenerated"
