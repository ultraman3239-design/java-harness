#!/usr/bin/env python3
"""工具无关的 Harness hook 入口，stdin 收 JSON。

用法（各工具在自己的 hook 配置里调用）：
  echo '<hook JSON>' | python3 scripts/harness-hook.py pre
  echo '<hook JSON>' | python3 scripts/harness-hook.py post

事件:
  pre  -> 复用 .claude/hooks/guard.py 的拦截规则，命中则 decision:block
  post -> 复用 .claude/hooks/format.py，只格式化改动的 Java 文件

事件格式兼容 Claude Code（tool_name / tool_input）；其他工具按各自
hook 协议把命令或文件路径映射进来即可，核心规则在此文件与两个
.claude/hooks 模块中复用，不重复实现。
"""
import importlib.util
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
HOOKS = ROOT / ".claude" / "hooks"


def load(name):
    spec = importlib.util.spec_from_file_location(name, HOOKS / f"{name}.py")
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def main():
    event = sys.argv[1] if len(sys.argv) > 1 else "pre"
    data = json.load(sys.stdin)
    if event == "pre":
        reason = load("guard").evaluate(data)
        print(json.dumps(
            {"decision": "block", "reason": "harness guard: " + reason} if reason else {},
            ensure_ascii=False,
        ))
    elif event == "post":
        out = {}
        tool = data.get("tool_name", "")
        inp = data.get("tool_input", {})
        paths = []
        if tool in ("Edit", "Write"):
            paths = [inp.get("file_path", "")]
        elif tool == "MultiEdit":
            paths = [e.get("file_path", "") for e in inp.get("edits", [])]
        files = [p for p in paths if p.endswith(".java") and Path(p).exists()]
        if files:
            root = Path(files[0])
            while root.parent != root and not (root / "pom.xml").exists():
                root = root.parent
            if (root / "pom.xml").exists():
                import shutil
                import subprocess
                mvn = shutil.which("mvn")
                if mvn:
                    rel = ",".join(str(Path(p).resolve().relative_to(root.resolve())) for p in files)
                    try:
                        subprocess.run(
                            [mvn, "-q", "spotless:apply", f"-DspotlessFiles={rel}"],
                            cwd=root, check=False, capture_output=True, timeout=120,
                        )
                        out = {"hookSpecificOutput": {
                            "hookEventName": "PostToolUse",
                            "additionalContext": f"已格式化 {len(files)} 个 Java 文件",
                        }}
                    except (OSError, subprocess.TimeoutExpired):
                        pass
        print(json.dumps(out, ensure_ascii=False))
    else:
        print(json.dumps({"error": "unknown event: " + event}))


if __name__ == "__main__":
    main()
