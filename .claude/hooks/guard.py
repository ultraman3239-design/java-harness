import json
import re
import sys

CMD_BLOCK = [
    (r"\brm\s+-rf\s+/(?:\s|$)", "禁止删除根目录"),
    (r"\bgit\s+push\s+.*--force", "禁止 force push"),
    (r"\bDROP\s+TABLE\b", "禁止 DROP TABLE，请新增 Flyway 迁移"),
    (r"\bgit\s+reset\s+--hard", "禁止 reset --hard"),
    (r"\bgit\s+clean\s+-fd", "禁止 git clean -fd"),
    (r"\bkubectl\s+delete\s+(ns|namespace)", "禁止删除命名空间"),
]
PATH_BLOCK = [
    (r"(^|/)docs/generated/", "禁止手改 docs/generated/（生成物）"),
    (r"docs/api/openapi\.yaml$", "禁止手改 openapi.yaml（由 gen-api 生成）"),
    (r"src/main/resources/db/migration/V\d+__", "禁止改历史迁移，只能新增"),
    (r"(^|/)\.git/", "禁止写入 .git 目录"),
    (r"(^|/)\.env$", "禁止写入 .env 密钥文件"),
]
CONTENT_BLOCK = [
    (r"\bDROP\s+TABLE\b", "内容含 DROP TABLE"),
]


def check_command(cmd):
    for pattern, reason in CMD_BLOCK:
        if re.search(pattern, cmd, re.IGNORECASE):
            return reason
    return None


def check_file(file_path, content=""):
    for pattern, reason in PATH_BLOCK:
        if re.search(pattern, file_path):
            return reason
    for pattern, reason in CONTENT_BLOCK:
        if re.search(pattern, content or "", re.IGNORECASE):
            return reason
    return None


def evaluate(data):
    tool = data.get("tool_name", "")
    inp = data.get("tool_input", {})
    if tool == "Bash":
        return check_command(inp.get("command", ""))
    if tool in ("Write", "Edit", "MultiEdit"):
        reason = check_file(inp.get("file_path", ""), inp.get("content", ""))
        if reason:
            return reason
        for e in inp.get("edits", []):
            reason = check_file(e.get("file_path", ""), e.get("new_string", ""))
            if reason:
                return reason
    return None


if __name__ == "__main__":
    data = json.load(sys.stdin)
    reason = evaluate(data)
    if reason:
        print(json.dumps({"decision": "block", "reason": "harness guard: " + reason}, ensure_ascii=False))
    else:
        print(json.dumps({}))
