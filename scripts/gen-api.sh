#!/usr/bin/env bash
set -euo pipefail
export PATH="/usr/bin:/bin:$PATH"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mvn -q test -Dtest=OpenApiSpecGenerator -Dharness.gen=true -DfailIfNoTests=false
echo "docs/api/openapi.yaml regenerated"
