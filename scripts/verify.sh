#!/usr/bin/env bash
set -uo pipefail
export PATH="/usr/bin:/bin:$PATH"
MODE="${1:-fast}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mkdir -p .report
RESULT=".report/verify.json"
LAYERS="[]"
FAIL=0

add_layer() {
  local name="$1" status="$2" dur="$3"
  LAYERS=$(MODE="$MODE" NAME="$name" STATUS="$status" DUR="$dur" LAYERS="$LAYERS" python3 -c '
import json, os
arr = json.loads(os.environ["LAYERS"])
arr.append({"name": os.environ["NAME"], "status": os.environ["STATUS"], "durationSec": int(os.environ["DUR"])})
print(json.dumps(arr, ensure_ascii=False))')
}

run() {
  local name="$1"; shift
  local start; start=$(date +%s)
  printf '==> %s\n' "$name"
  if "$@" > ".report/${name}.log" 2>&1; then
    local status="PASS"
  else
    local status="FAIL"; FAIL=1
  fi
  local dur; dur=$(( $(date +%s) - start ))
  add_layer "$name" "$status" "$dur"
  printf '    %s (%ss) -> .report/%s.log\n' "$status" "$dur" "$name"
}

run L0_format mvn -q spotless:check
run L0_compile mvn -q -DskipTests compile
run L1_unit mvn -q test

if [ "$MODE" = "all" ]; then
  run L2_integration mvn -q verify
  run L3_contract ./scripts/check-contract.sh
  run L3_breaking ./scripts/check-breaking.sh
fi

MODE="$MODE" FAIL="$FAIL" LAYERS="$LAYERS" RESULT="$RESULT" python3 -c '
import json, os
report = {"mode": os.environ["MODE"],
          "result": "PASS" if os.environ["FAIL"] == "0" else "FAIL",
          "layers": json.loads(os.environ["LAYERS"])}
with open(os.environ["RESULT"], "w", encoding="utf-8") as f:
    json.dump(report, f, ensure_ascii=False, indent=2)
    f.write("\n")'
echo "Report: $RESULT"
exit "$FAIL"
