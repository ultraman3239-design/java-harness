#!/usr/bin/env bash
set -euo pipefail
export PATH="/usr/bin:/bin:$PATH"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mkdir -p .report

# 基线取 git HEAD 中已提交的契约；无 git/无历史时降级为当前文件（跳过检测）
if git rev-parse --git-dir >/dev/null 2>&1 && git cat-file -e HEAD:docs/api/openapi.yaml 2>/dev/null; then
  git show HEAD:docs/api/openapi.yaml > .report/openapi.head.yaml
  BASE=.report/openapi.head.yaml
else
  echo "no committed baseline; skip breaking check"
  exit 0
fi

if python3 scripts/check-breaking.py "$BASE" docs/api/openapi.yaml; then
  echo "breaking check: OK"
else
  echo "BREAKING CHANGE -> see output above"
  exit 1
fi
