#!/usr/bin/env bash
set -euo pipefail
export PATH="/usr/bin:/bin:$PATH"

BASE="${API_BASE:-http://localhost:8080}"
for i in 1 2 3; do
  curl -sS -X POST "$BASE/api/v1/orders" \
    -H 'Content-Type: application/json' \
    -d "{\"orderNo\":\"SEED-$i\",\"amount\":$((i * 100)).00}" > /dev/null
done
echo "seeded 3 orders via $BASE"
