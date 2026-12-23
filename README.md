# DSA Notes · 数据结构与算法笔记

在线阅读：https://hhb97.github.io/dsa-notes/

7 个阶段、29 篇笔记：打基础、线性结构、树与堆、图、排序与查找、算法思想、工程与面试。每篇包含具体数据的逐步推演、SVG 图解、可运行的 Java 代码、常见坑与自测题。纯静态，无构建步骤。

## 目录

| 路径 | 内容 |
| --- | --- |
| `docs/` | Markdown 正文，`docs/<分类>/<页面>.md` |
| `code/` | 与页面同路径的 Java 17 单文件程序，`main` 里用断言自测 |
| `assets/nav.js` | 目录与阅读顺序 |
| `tools/` | 索引生成与校验脚本 |

## 本地预览

```bash
python -m http.server 8000      # 打开 http://localhost:8000
```

## 新增或修改笔记

1. 按 [WRITING_GUIDE.md](WRITING_GUIDE.md) 写 `code/<路径>.java` 与 `docs/<路径>.md`，新页面在 `assets/nav.js` 登记；
2. 运行下面四条命令（CI 会运行后三条）；
3. 改了 `assets/` 下的文件，把 `index.html` 里的 `?v=` 加一。

```bash
python tools/build_index.py     # 重建搜索索引
python tools/check.py           # 页面结构、链接、索引是否最新
python tools/svgcheck.py docs   # 图解排版
python tools/check_code.py      # 正文代码与源文件一致，且全部运行通过（需要 JDK 17）
```
