#!/usr/bin/env bash
set -euo pipefail
export PATH="/usr/bin:/bin:$PATH"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mkdir -p .report
cp docs/api/openapi.yaml .report/openapi.baseline.yaml
./scripts/gen-api.sh
if diff -u .report/openapi.baseline.yaml docs/api/openapi.yaml > .report/contract-diff.txt; then
  echo "contract in sync"
else
  echo "CONTRACT DRIFT detected -> .report/contract-diff.txt"
  exit 1
fi
