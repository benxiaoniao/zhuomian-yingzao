# 把「令 X = "…"<换行>+ "…"」/「返回 "…"<换行>+ "…"」这类多行拼接包进括号
# （W12：行首 + 续行要整段进括号）
import re, sys, pathlib

def fix_file(p: pathlib.Path):
    lines = p.read_text(encoding="utf-8").splitlines(keepends=True)
    out = []
    i = 0
    changed = 0
    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        # 注释/空行跳过
        m = re.match(r'^(\s*)(令\s+\S+\s*=\s*|返回\s+)(.*)$', stripped)
        if m and not stripped.startswith("返回 [") and not stripped.startswith("返回 {") \
           and not stripped.startswith("返回 ") and stripped[6:].startswith("[") is False:
            pass
        if re.match(r'^(\s*)(令\s+[^=]+\s*=\s*)(.*)$', line) or re.match(r'^(\s*)(返回\s+)(.*)$', line):
            # 只处理裸拼接的（目标不是 [ 或 { 开头的字面量 —— 那些括号里本来就随便换行）
            body = re.match(r'^(\s*)(令\s+[^=]+\s*=\s*|返回\s+)(.*)$', line)
            if body:
                rest = body.group(3).strip()
                if rest.startswith("[") or rest.startswith("{") or rest.startswith("("):
                    out.append(line); i += 1; continue
                group = [line]
                j = i + 1
                while j < len(lines) and lines[j].strip().startswith("+"):
                    group.append(lines[j])
                    j += 1
                if len(group) > 1:
                    head = group[0]
                    mm = re.match(r'^(\s*)(令\s+[^=]+\s*=\s*|返回\s+)(.*)$', head.rstrip("\r\n"))
                    indent, kw, expr = mm.group(1), mm.group(2), mm.group(3)
                    eol0 = "\r\n" if head.endswith("\r\n") else "\n"
                    group[0] = f"{indent}{kw}({expr}{eol0}"
                    last = group[-1].rstrip("\r\n")
                    eol = "\r\n" if group[-1].endswith("\r\n") else "\n"
                    group[-1] = f"{last}){eol}"
                    out.extend(group)
                    changed += 1
                    i = j
                    continue
        out.append(line)
        i += 1
    if changed:
        p.write_text("".join(out), encoding="utf-8", newline="")
    return changed

total = 0
for f in sys.argv[1:]:
    n = fix_file(pathlib.Path(f))
    print(f"{f}: {n} 处")
    total += n
print(f"共 {total} 处")
