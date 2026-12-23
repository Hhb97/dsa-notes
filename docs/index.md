<div class="hero">
<div class="eyebrow">DSA Notes · 数据结构与算法</div>
<h1>每一步都算得出来</h1>
<p>从复杂度、线性结构、树与图，到排序、动态规划和工程应用。每篇都用具体数据逐步推演，正文里的 Java 代码都经过实际运行和断言检查。</p>
<div class="hero-actions">
<a class="btn btn-primary" href="#/basic/roadmap">从学习路线开始</a>
<a class="btn btn-ghost" href="#/practice/interview">直接看面试题型</a>
</div>
</div>

<div id="reviewBox"></div>
<div id="home-stats"></div>

## 学习地图

<figure class="fig">
<svg viewBox="0 0 760 240" class="dg" role="img" aria-label="学习路线：打基础、线性结构、树与堆、图、排序与查找、算法思想、工程与面试">
<text class="ts" x="380" y="22" text-anchor="middle">上排学「数据怎么放」，下排学「问题怎么解」</text>
<a href="#/basic/roadmap"><rect class="b1" x="20" y="40" width="162" height="60" rx="10"/><text class="tb" x="101" y="62" text-anchor="middle" dominant-baseline="middle">① 打基础</text><text class="ts" x="101" y="84" text-anchor="middle" dominant-baseline="middle">复杂度、递归</text></a>
<a href="#/linear/array"><rect class="b2" x="206" y="40" width="162" height="60" rx="10"/><text class="tb" x="287" y="62" text-anchor="middle" dominant-baseline="middle">② 线性结构</text><text class="ts" x="287" y="84" text-anchor="middle" dominant-baseline="middle">数组、链表、哈希</text></a>
<a href="#/tree/binary-tree"><rect class="b3" x="392" y="40" width="162" height="60" rx="10"/><text class="tb" x="473" y="62" text-anchor="middle" dominant-baseline="middle">③ 树与堆</text><text class="ts" x="473" y="84" text-anchor="middle" dominant-baseline="middle">平衡树、B+ 树、堆</text></a>
<a href="#/graph/traversal"><rect class="b5" x="578" y="40" width="162" height="60" rx="10"/><text class="tb" x="659" y="62" text-anchor="middle" dominant-baseline="middle">④ 图</text><text class="ts" x="659" y="84" text-anchor="middle" dominant-baseline="middle">遍历、最短路</text></a>
<a href="#/sort/simple"><rect class="b1" x="113" y="148" width="162" height="60" rx="10"/><text class="tb" x="194" y="170" text-anchor="middle" dominant-baseline="middle">⑤ 排序与查找</text><text class="ts" x="194" y="192" text-anchor="middle" dominant-baseline="middle">快排、归并、二分</text></a>
<a href="#/paradigm/two-pointers"><rect class="b2" x="299" y="148" width="162" height="60" rx="10"/><text class="tb" x="380" y="170" text-anchor="middle" dominant-baseline="middle">⑥ 算法思想</text><text class="ts" x="380" y="192" text-anchor="middle" dominant-baseline="middle">双指针、回溯、DP</text></a>
<a href="#/practice/cache-skiplist"><rect class="b3" x="485" y="148" width="162" height="60" rx="10"/><text class="tb" x="566" y="170" text-anchor="middle" dominant-baseline="middle">⑦ 工程与面试</text><text class="ts" x="566" y="192" text-anchor="middle" dominant-baseline="middle">LRU、海量数据</text></a>
<line class="l" x1="182" y1="70" x2="206" y2="70" marker-end="url(#arr)"/>
<line class="l" x1="368" y1="70" x2="392" y2="70" marker-end="url(#arr)"/>
<line class="l" x1="554" y1="70" x2="578" y2="70" marker-end="url(#arr)"/>
<line class="l" x1="275" y1="178" x2="299" y2="178" marker-end="url(#arr)"/>
<line class="l" x1="461" y1="178" x2="485" y2="178" marker-end="url(#arr)"/>
<line class="l" x1="659" y1="100" x2="659" y2="124"/>
<line class="l" x1="659" y1="124" x2="194" y2="124"/>
<line class="l" x1="194" y1="124" x2="194" y2="148" marker-end="url(#arr)"/>
</svg>
<figcaption>图 1：七个阶段的推荐顺序，方块可点击</figcaption>
</figure>

## 按目标选路线

| 你想做什么 | 怎么读 |
| --- | --- |
| **第一次系统学** | [复杂度分析](#/basic/complexity) → [递归](#/basic/recursion) → [数组](#/linear/array) → [链表](#/linear/linked-list) → [栈与队列](#/linear/stack-queue) → [哈希表](#/linear/hash) → [二叉树](#/tree/binary-tree) |
| **准备面试，时间紧** | [双指针与滑动窗口](#/paradigm/two-pointers) → [二分查找](#/sort/binary-search) → [图的遍历](#/graph/traversal) → [回溯](#/paradigm/backtracking) → [动态规划入门](#/paradigm/dp-basics) → [面试题型](#/practice/interview) |
| **看懂数据库和中间件** | [B 树与 B+ 树](#/tree/b-tree) → [红黑树](#/tree/red-black) → [跳表与缓存淘汰](#/practice/cache-skiplist) → [布隆过滤器与 TopK](#/practice/big-data) |
| **攻克动态规划** | [递归](#/basic/recursion) → [回溯](#/paradigm/backtracking) → [DP 入门](#/paradigm/dp-basics) → [DP 进阶](#/paradigm/dp-advanced) |

<div id="home-cats"></div>

## 每篇怎么用

- **先看「一句话版本」**，再跟着「例子」在纸上重算一遍，表格里的每一步都能对上。
- **代码在仓库的 `code/` 目录**，路径与页面一致，JDK 17 下用 `java -ea -Dfile.encoding=UTF-8 code/sort/binary-search.java` 这样的命令直接运行。
- **自测题**默认折叠，先自己答再展开；标记掌握程度后，会按 1 / 3 / 7 / 14 / 30 天安排复习，进度只存在本机浏览器。
- 快捷键：<kbd>Ctrl</kbd> + <kbd>K</kbd> 或 <kbd>/</kbd> 打开全文搜索。

相关笔记站：[Java 后端笔记](https://hhb97.github.io/java-notes/)（集合源码、分布式 ID、限流）、[操作系统笔记](https://hhb97.github.io/os-notes/)、[大学数学笔记](https://hhb97.github.io/math-notes/)。
