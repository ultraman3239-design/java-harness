import json
import shutil
import subprocess
import sys
from pathlib import Path

data = json.load(sys.stdin)
tool = data.get("tool_name", "")
inp = data.get("tool_input", {})

paths = []
if tool in ("Edit", "Write"):
    paths = [inp.get("file_path", "")]
elif tool == "MultiEdit":
    paths = [e.get("file_path", "") for e in inp.get("edits", [])]
java_files = [p for p in paths if p.endswith(".java") and Path(p).exists()]

if not java_files:
    print(json.dumps({}))
    sys.exit(0)

root = Path(java_files[0])
while root.parent != root and not (root / "pom.xml").exists():
    root = root.parent

if (root / "pom.xml").exists():
    mvn = shutil.which("mvn")
    if not mvn:
        print(json.dumps({}))
        sys.exit(0)
    rel = ",".join(str(Path(p).resolve().relative_to(root.resolve())) for p in java_files)
    try:
        subprocess.run(
            [mvn, "-q", "spotless:apply", f"-DspotlessFiles={rel}"],
            cwd=root, check=False, capture_output=True, timeout=120,
        )
        print(json.dumps({"hookSpecificOutput": {
            "hookEventName": "PostToolUse",
            "additionalContext": f"已格式化 {len(java_files)} 个改动 Java 文件（未全量扫描）",
        }}, ensure_ascii=False))
    except (OSError, subprocess.TimeoutExpired):
        print(json.dumps({}))
else:
    print(json.dumps({}))
