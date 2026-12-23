#!/usr/bin/env python3
"""代码校验：在仓库根目录运行 `python tools/check_code.py [页面路径 ...]`，例如 `linear/array`；不带参数检查全部。

1. 正文里每个 ```java 代码块的每一行，都必须按顺序出现在 `code/<页面路径>.java` 里（忽略缩进、空行与只有注释的行）；
   第一行写 `// 示意` 的代码块是伪代码，不参与比对。
2. 用 `java -ea` 直接运行 code/ 下对应的源文件，退出码必须为 0（文件里的 main 负责自测）。
"""
import concurrent.futures as cf
import pathlib
import re
import subprocess
import sys

for s in (sys.stdout, sys.stderr):
    s.reconfigure(encoding='utf-8', errors='replace')

root = pathlib.Path('.').resolve()
only = set(sys.argv[1:])
problems = []


def norm(text):
    """去掉注释与空白，只留代码本身，这样正文可以自由加注释。"""
    out = []
    for line in text.splitlines():
        line = re.sub(r'(^|\s)//.*$', '', line)
        line = re.sub(r'\s+', '', line)
        if line:
            out.append(line)
    return out


def contains(block, source):
    """block 是否为 source 的有序子序列（正文可以省略中间几行）。返回第一处对不上的行。"""
    it = iter(source)
    for line in block:
        if not any(line == s for s in it):
            return line
    return None


pages, files = 0, []
for md in sorted((root / 'docs').rglob('*.md')):
    key = md.relative_to(root / 'docs').as_posix()[:-3]
    if only and key not in only:
        continue
    blocks = re.findall(r'^```java[^\n]*\n([\s\S]*?)^```', md.read_text(encoding='utf-8'), re.M)
    blocks = [b for b in blocks if not b.lstrip().startswith('// 示意')]
    src = root / 'code' / (key + '.java')
    if blocks and not src.exists():
        problems.append(f'{key}: 有 Java 代码块，但缺少 code/{key}.java')
        continue
    if src.exists():
        files.append((key, src))
        code = norm(src.read_text(encoding='utf-8'))
        for i, b in enumerate(blocks, 1):
            miss = contains(norm(b), code)
            if miss:
                problems.append(f'{key}: 第 {i} 个 Java 代码块与 code/{key}.java 对不上，首个不匹配的行：{miss[:80]}')
        pages += 1


def run(item):
    key, src = item
    try:
        r = subprocess.run(['java', '-ea', '-Dfile.encoding=UTF-8', str(src)], capture_output=True, timeout=60)
    except subprocess.TimeoutExpired:
        return f'{key}: 运行超过 60 秒'
    if r.returncode:
        return f'{key}: 运行失败\n' + r.stderr.decode('utf-8', 'replace')[:800]


with cf.ThreadPoolExecutor(4) as ex:
    problems += [p for p in ex.map(run, files) if p]

print('code files', len(files))
print('\n'.join(problems) if problems else 'NO PROBLEMS')
sys.exit(1 if problems else 0)
