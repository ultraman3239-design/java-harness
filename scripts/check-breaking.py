#!/usr/bin/env python3
"""对比两个 OpenAPI 文档，检测破坏性变更（breaking changes）。

用法:
  python3 scripts/check-breaking.py <baseline.yaml> <current.yaml>

退出码 0 = 无破坏性变更；1 = 检测到破坏性变更；2 = 文件/解析错误。
检测项:
  - 删除 path
  - 删除 HTTP method
  - 删除 response 状态码
  - schema 删除属性 / 属性改类型 / 属性改 format
  - 新增 required 字段 / 收窄 enum
"""
import sys

try:
    import yaml
except ImportError:
    print("需要 PyYAML: pip install pyyaml", file=sys.stderr)
    sys.exit(2)

METHODS = {"get", "post", "put", "patch", "delete", "head", "options", "trace"}
breaking = []


def schemas(doc):
    return (doc.get("components") or {}).get("schemas") or {}


def props(schema):
    return schema.get("properties") or {}


def compare_schema(name, old, new, path=""):
    p = f"{path}/{name}" if path else name
    if not isinstance(old, dict) or not isinstance(new, dict):
        if old != new:
            breaking.append(f"schema {p}: 定义变更 {old!r} -> {new!r}")
        return
    op, np = props(old), props(new)
    for key in set(op) - set(np):
        breaking.append(f"schema {p}: 删除字段 '{key}'")
    old_req = set(old.get("required") or [])
    new_req = set(new.get("required") or [])
    for key in new_req - old_req:
        breaking.append(f"schema {p}: 字段 '{key}' 变为必填")
    for key in set(op) & set(np):
        o, n = op[key], np[key]
        if not isinstance(o, dict) or not isinstance(n, dict):
            continue
        for attr in ("type", "format"):
            if o.get(attr) != n.get(attr):
                breaking.append(f"schema {p}.{key}: {attr} {o.get(attr)!r} -> {n.get(attr)!r}")
        oe, ne = o.get("enum"), n.get("enum")
        if oe and ne and set(ne) < set(oe):
            breaking.append(f"schema {p}.{key}: enum 收窄 {sorted(set(oe)-set(ne))}")
        # 递归内联对象
        if o.get("type") == "object" and n.get("type") == "object":
            compare_schema(key, o, n, p)


def main():
    if len(sys.argv) != 3:
        print(__doc__, file=sys.stderr)
        sys.exit(2)
    try:
        with open(sys.argv[1], encoding="utf-8") as f:
            old = yaml.safe_load(f) or {}
        with open(sys.argv[2], encoding="utf-8") as f:
            new = yaml.safe_load(f) or {}
    except Exception as e:
        print(f"解析失败: {e}", file=sys.stderr)
        sys.exit(2)

    op, np = old.get("paths") or {}, new.get("paths") or {}
    for path in set(op) - set(np):
        breaking.append(f"path: 删除 {path}")

    for path in set(op) & set(np):
        om, nm = op[path], np[path]
        for m in set(om) & set(nm):
            if m.lower() not in METHODS:
                continue
            ores = (om[m].get("responses") or {})
            nres = (nm[m].get("responses") or {})
            for code in set(ores) - set(nres):
                breaking.append(f"{m.upper()} {path}: 删除响应 {code}")

    os_, ns = schemas(old), schemas(new)
    for name in set(os_) & set(ns):
        compare_schema(name, os_[name], ns[name])

    if breaking:
        print("检测到破坏性变更:")
        for b in sorted(breaking):
            print("  - " + b)
        sys.exit(1)
    print("无破坏性变更")
    sys.exit(0)


if __name__ == "__main__":
    main()
