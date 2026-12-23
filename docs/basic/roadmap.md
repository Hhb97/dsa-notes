---
level: 基础
tags: [学习路线, 刷题方法, 复习计划, 题型识别]
summary: 按依赖关系安排七个分类的学习顺序，给出一份算得清工作量的八周计划，以及一道题从初见到真正会做的完整流程。
---

# 学习路线与刷题方法

> [!ABSTRACT] 一句话版本
> - 顺序由依赖关系决定：先复杂度和递归，再线性结构、排序，然后是树、图和算法思想，卡住时往前补一层。
> - 一道题至少做四次：初见，然后第 2、7、21 天各重做一次；**关掉题解能独立写出来**才算会。
> - 看题先看数据范围，它能直接划掉大部分解法。

## 一、为什么要排顺序

直接从题库第 1 题往后刷，常见的情况是：做到最短路时发现不会用堆，回头学堆又发现不清楚完全二叉树的下标关系，一道题牵出三个缺口。

本站的七个分类就是按「谁用到谁」排的。下图挑出了最关键的几条依赖：

<figure class="fig">
<svg viewBox="0 0 760 400" class="dg" role="img" aria-label="图 1：从数组、哈希表、链表、栈与队列、递归出发，指向依赖它们的后续内容">
<rect class="b1" x="15" y="20" width="115" height="44"/>
<text class="tb" x="72.5" y="35" text-anchor="middle" dominant-baseline="middle">数组</text>
<text class="ts" x="72.5" y="52" text-anchor="middle" dominant-baseline="middle">随机访问 O(1)</text>
<rect class="b1" x="15" y="85" width="115" height="44"/>
<text class="tb" x="72.5" y="100" text-anchor="middle" dominant-baseline="middle">哈希表</text>
<text class="ts" x="72.5" y="117" text-anchor="middle" dominant-baseline="middle">按值查找 O(1)</text>
<rect class="b1" x="15" y="150" width="115" height="44"/>
<text class="tb" x="72.5" y="165" text-anchor="middle" dominant-baseline="middle">链表</text>
<text class="ts" x="72.5" y="182" text-anchor="middle" dominant-baseline="middle">改指针 O(1)</text>
<rect class="b1" x="15" y="215" width="115" height="44"/>
<text class="tb" x="72.5" y="230" text-anchor="middle" dominant-baseline="middle">栈与队列</text>
<text class="ts" x="72.5" y="247" text-anchor="middle" dominant-baseline="middle">先进先出</text>
<rect class="b1" x="15" y="300" width="115" height="44"/>
<text class="tb" x="72.5" y="315" text-anchor="middle" dominant-baseline="middle">递归</text>
<text class="ts" x="72.5" y="332" text-anchor="middle" dominant-baseline="middle">返回值的约定</text>
<rect class="b2" x="220" y="20" width="115" height="44"/>
<text class="tb" x="277.5" y="35" text-anchor="middle" dominant-baseline="middle">双指针与二分</text>
<text class="ts" x="277.5" y="52" text-anchor="middle" dominant-baseline="middle">按下标移动</text>
<rect class="b2" x="220" y="85" width="115" height="44"/>
<text class="tb" x="277.5" y="100" text-anchor="middle" dominant-baseline="middle">LRU 缓存</text>
<text class="ts" x="277.5" y="117" text-anchor="middle" dominant-baseline="middle">get / put O(1)</text>
<rect class="b2" x="220" y="280" width="115" height="44"/>
<text class="tb" x="277.5" y="295" text-anchor="middle" dominant-baseline="middle">二叉树</text>
<text class="ts" x="277.5" y="312" text-anchor="middle" dominant-baseline="middle">左右子树</text>
<rect class="b2" x="220" y="345" width="115" height="44"/>
<text class="tb" x="277.5" y="360" text-anchor="middle" dominant-baseline="middle">回溯</text>
<text class="ts" x="277.5" y="377" text-anchor="middle" dominant-baseline="middle">选择与撤销</text>
<rect class="b3" x="425" y="245" width="115" height="44"/>
<text class="tb" x="482.5" y="260" text-anchor="middle" dominant-baseline="middle">堆</text>
<text class="ts" x="482.5" y="277" text-anchor="middle" dominant-baseline="middle">取最值 O(log n)</text>
<rect class="b3" x="425" y="300" width="115" height="44"/>
<text class="tb" x="482.5" y="315" text-anchor="middle" dominant-baseline="middle">平衡树</text>
<text class="ts" x="482.5" y="332" text-anchor="middle" dominant-baseline="middle">高度 O(log n)</text>
<rect class="b3" x="425" y="355" width="115" height="44"/>
<text class="tb" x="482.5" y="370" text-anchor="middle" dominant-baseline="middle">动态规划</text>
<text class="ts" x="482.5" y="387" text-anchor="middle" dominant-baseline="middle">重复子问题</text>
<rect class="b5" x="630" y="215" width="115" height="44"/>
<text class="tb" x="687.5" y="230" text-anchor="middle" dominant-baseline="middle">图的遍历</text>
<text class="ts" x="687.5" y="247" text-anchor="middle" dominant-baseline="middle">BFS 求步数</text>
<rect class="b5" x="630" y="300" width="115" height="44"/>
<text class="tb" x="687.5" y="315" text-anchor="middle" dominant-baseline="middle">Dijkstra</text>
<text class="ts" x="687.5" y="332" text-anchor="middle" dominant-baseline="middle">每次取最近点</text>
<line class="l" x1="130" y1="42" x2="217" y2="42" marker-end="url(#arr)"/>
<text class="ts" x="175" y="35" text-anchor="middle">按下标取</text>
<line class="l" x1="130" y1="107" x2="217" y2="107" marker-end="url(#arr)"/>
<text class="ts" x="175" y="100" text-anchor="middle">查节点</text>
<line class="l" x1="130" y1="172" x2="217" y2="120" marker-end="url(#arr)"/>
<text class="ts" x="192" y="168" text-anchor="middle">移到表头</text>
<line class="l" x1="130" y1="228" x2="627" y2="228" marker-end="url(#arr)"/>
<text class="ts" x="380" y="221" text-anchor="middle">队列按层推进</text>
<line class="l" x1="130" y1="316" x2="217" y2="302" marker-end="url(#arr)"/>
<text class="ts" x="175" y="300" text-anchor="middle">子树</text>
<line class="l" x1="130" y1="330" x2="217" y2="362" marker-end="url(#arr)"/>
<text class="ts" x="168" y="365" text-anchor="middle">撤销</text>
<line class="l" x1="335" y1="295" x2="422" y2="270" marker-end="url(#arr)"/>
<text class="ts" x="378" y="268" text-anchor="middle">完全二叉</text>
<line class="l" x1="335" y1="310" x2="422" y2="320" marker-end="url(#arr)"/>
<text class="ts" x="385" y="332" text-anchor="middle">有序</text>
<line class="l" x1="335" y1="367" x2="422" y2="377" marker-end="url(#arr)"/>
<text class="ts" x="382" y="390" text-anchor="middle">加记忆化</text>
<line class="l" x1="540" y1="270" x2="627" y2="315" marker-end="url(#arr)"/>
<text class="ts" x="592" y="278" text-anchor="middle">取堆顶</text>
<line class="l" x1="687" y1="259" x2="687" y2="297" marker-end="url(#arr)"/>
<text class="ts" x="694" y="282">边带权</text>
</svg>
<figcaption>图 1：箭头表示「后者直接用到前者」，线上的小字是具体用到了哪一点</figcaption>
</figure>

由图可以得到两个实用结论：

- **递归是最大的分岔口**。二叉树、回溯、动态规划都从它长出来，这一页没弄懂就往后走，后面每一页都会卡。
- **卡住时顺着箭头往回找**。写不出 Dijkstra，先确认自己能不能徒手写出堆的上浮和下沉；写不出 LRU，先确认双向链表的删除写得对不对。

## 二、七个分类各学到什么程度

| 分类 | 先学的页面 | 过关标准：不看资料能做到 |
| --- | --- | --- |
| ① 打基础 | [复杂度分析](#/basic/complexity)、[递归](#/basic/recursion) | 给一段双层循环说出复杂度和理由；画出 fib(5) 的递归树 |
| ② 线性结构 | [数组](#/linear/array)、[链表](#/linear/linked-list)、[栈与队列](#/linear/stack-queue)、[哈希表](#/linear/hash) | 5 分钟内写对反转链表；说清哈希冲突怎么处理 |
| ③ 树与堆 | [二叉树](#/tree/binary-tree)、[堆](#/tree/heap) | 写出四种遍历；解释建堆为什么是 O(n) |
| ④ 图 | [DFS 与 BFS](#/graph/traversal)、[最短路](#/graph/shortest-path) | 用 BFS 求无权最短步数；说出 Dijkstra 为什么怕负权边 |
| ⑤ 排序与查找 | [归并与快排](#/sort/merge-quick)、[二分查找](#/sort/binary-search) | 写出 lowerBound，并用不变量解释每个边界 |
| ⑥ 算法思想 | [双指针](#/paradigm/two-pointers)、[回溯](#/paradigm/backtracking)、[动态规划入门](#/paradigm/dp-basics) | 说清状态含义，再写转移方程 |
| ⑦ 工程与面试 | [缓存与跳表](#/practice/cache-skiplist)、[面试题型](#/practice/interview) | 边讲边写，10 分钟写出 LRU |

第一遍可以跳过的内容：[KMP](#/linear/string-match) 的 next 数组推导、[红黑树](#/tree/red-black)的插入修复、[DP 进阶](#/paradigm/dp-advanced)里的状态压缩。它们难度高、又很少被后面的页面依赖，放到第二遍收益更大。

## 三、一份算得清工作量的八周计划

假设每周能拿出 11～12 小时。29 个页面和 49 道新题这样分配：

| 周 | 读哪些页面 | 当周新题的方向 |
| --- | --- | --- |
| 1 | 本页、[复杂度](#/basic/complexity)、[递归](#/basic/recursion)、[数组](#/linear/array) | 数组原地操作、简单递归 |
| 2 | [链表](#/linear/linked-list)、[栈与队列](#/linear/stack-queue)、[哈希表](#/linear/hash)、[字符串匹配](#/linear/string-match) | 反转链表、括号匹配、单调栈 |
| 3 | [简单排序](#/sort/simple)、[归并与快排](#/sort/merge-quick)、[线性排序](#/sort/linear)、[二分](#/sort/binary-search) | 手写快排、左右边界、答案二分 |
| 4 | [二叉树](#/tree/binary-tree)、[BST 与 AVL](#/tree/bst-avl)、[堆](#/tree/heap) | 遍历、最近公共祖先、TopK |
| 5 | [双指针](#/paradigm/two-pointers)、[回溯](#/paradigm/backtracking)、[字典树与并查集](#/tree/trie-union-find) | 滑动窗口、子集与排列 |
| 6 | [DFS 与 BFS](#/graph/traversal)、[最短路](#/graph/shortest-path)、[生成树与拓扑排序](#/graph/mst-topo) | 岛屿类、课程表、最短路 |
| 7 | [贪心与分治](#/paradigm/greedy-divide)、[DP 入门](#/paradigm/dp-basics)、[DP 进阶](#/paradigm/dp-advanced) | 打家劫舍、背包、编辑距离 |
| 8 | [红黑树](#/tree/red-black)、[B+ 树](#/tree/b-tree)、[缓存与跳表](#/practice/cache-skiplist)、[海量数据](#/practice/big-data)、[面试题型](#/practice/interview) | 不加新题，只重做和模拟面试 |

新题并不多，因为**重做也要占时间**。工作日每天 1 道、周六 2 道，第 2、7、21 天各重做一次，每天的任务量是这样的：

<figure class="fig">
<svg viewBox="0 0 760 190" class="dg" role="img" aria-label="图 2：八周日历，每格写着当天新题数加重做题数，第四到第七周的周六为 2 加 5">
<text class="ts" x="116" y="22" text-anchor="middle">周一</text>
<text class="ts" x="190" y="22" text-anchor="middle">周二</text>
<text class="ts" x="264" y="22" text-anchor="middle">周三</text>
<text class="ts" x="338" y="22" text-anchor="middle">周四</text>
<text class="ts" x="412" y="22" text-anchor="middle">周五</text>
<text class="ts" x="486" y="22" text-anchor="middle">周六</text>
<text class="ts" x="560" y="22" text-anchor="middle">周日</text>
<text class="ts" x="675" y="22" text-anchor="middle">每周 新题 / 重做</text>
<text class="ts" x="12" y="54">第 1 周</text>
<rect class="b1" x="80" y="34" width="72" height="30"/>
<text class="tm" x="116" y="49" text-anchor="middle" dominant-baseline="middle">1 + 0</text>
<rect class="b1" x="154" y="34" width="72" height="30"/>
<text class="tm" x="190" y="49" text-anchor="middle" dominant-baseline="middle">1 + 0</text>
<rect class="b1" x="228" y="34" width="72" height="30"/>
<text class="tm" x="264" y="49" text-anchor="middle" dominant-baseline="middle">1 + 1</text>
<rect class="b1" x="302" y="34" width="72" height="30"/>
<text class="tm" x="338" y="49" text-anchor="middle" dominant-baseline="middle">1 + 1</text>
<rect class="b1" x="376" y="34" width="72" height="30"/>
<text class="tm" x="412" y="49" text-anchor="middle" dominant-baseline="middle">1 + 1</text>
<rect class="b1" x="450" y="34" width="72" height="30"/>
<text class="tm" x="486" y="49" text-anchor="middle" dominant-baseline="middle">2 + 1</text>
<rect class="b" x="524" y="34" width="72" height="30"/>
<text class="tm" x="560" y="49" text-anchor="middle" dominant-baseline="middle">0 + 1</text>
<text class="tm" x="675" y="49" text-anchor="middle" dominant-baseline="middle">7 / 5</text>
<text class="ts" x="12" y="92">第 2、3 周</text>
<rect class="b1" x="80" y="72" width="72" height="30"/>
<text class="tm" x="116" y="87" text-anchor="middle" dominant-baseline="middle">1 + 3</text>
<rect class="b1" x="154" y="72" width="72" height="30"/>
<text class="tm" x="190" y="87" text-anchor="middle" dominant-baseline="middle">1 + 1</text>
<rect class="b1" x="228" y="72" width="72" height="30"/>
<text class="tm" x="264" y="87" text-anchor="middle" dominant-baseline="middle">1 + 2</text>
<rect class="b1" x="302" y="72" width="72" height="30"/>
<text class="tm" x="338" y="87" text-anchor="middle" dominant-baseline="middle">1 + 2</text>
<rect class="b1" x="376" y="72" width="72" height="30"/>
<text class="tm" x="412" y="87" text-anchor="middle" dominant-baseline="middle">1 + 2</text>
<rect class="b3" x="450" y="72" width="72" height="30"/>
<text class="tm" x="486" y="87" text-anchor="middle" dominant-baseline="middle">2 + 3</text>
<rect class="b" x="524" y="72" width="72" height="30"/>
<text class="tm" x="560" y="87" text-anchor="middle" dominant-baseline="middle">0 + 1</text>
<text class="tm" x="675" y="87" text-anchor="middle" dominant-baseline="middle">7 / 14</text>
<text class="ts" x="12" y="130">第 4～7 周</text>
<rect class="b3" x="80" y="110" width="72" height="30"/>
<text class="tm" x="116" y="125" text-anchor="middle" dominant-baseline="middle">1 + 4</text>
<rect class="b1" x="154" y="110" width="72" height="30"/>
<text class="tm" x="190" y="125" text-anchor="middle" dominant-baseline="middle">1 + 2</text>
<rect class="b1" x="228" y="110" width="72" height="30"/>
<text class="tm" x="264" y="125" text-anchor="middle" dominant-baseline="middle">1 + 3</text>
<rect class="b1" x="302" y="110" width="72" height="30"/>
<text class="tm" x="338" y="125" text-anchor="middle" dominant-baseline="middle">1 + 3</text>
<rect class="b1" x="376" y="110" width="72" height="30"/>
<text class="tm" x="412" y="125" text-anchor="middle" dominant-baseline="middle">1 + 3</text>
<rect class="b3" x="450" y="110" width="72" height="30"/>
<text class="tm" x="486" y="125" text-anchor="middle" dominant-baseline="middle">2 + 5</text>
<rect class="b" x="524" y="110" width="72" height="30"/>
<text class="tm" x="560" y="125" text-anchor="middle" dominant-baseline="middle">0 + 1</text>
<text class="tm" x="675" y="125" text-anchor="middle" dominant-baseline="middle">7 / 21</text>
<text class="ts" x="12" y="168">第 8 周</text>
<rect class="b" x="80" y="148" width="72" height="30"/>
<text class="tm" x="116" y="163" text-anchor="middle" dominant-baseline="middle">0 + 4</text>
<rect class="b" x="154" y="148" width="72" height="30"/>
<text class="tm" x="190" y="163" text-anchor="middle" dominant-baseline="middle">0 + 2</text>
<rect class="b" x="228" y="148" width="72" height="30"/>
<text class="tm" x="264" y="163" text-anchor="middle" dominant-baseline="middle">0 + 2</text>
<rect class="b" x="302" y="148" width="72" height="30"/>
<text class="tm" x="338" y="163" text-anchor="middle" dominant-baseline="middle">0 + 2</text>
<rect class="b" x="376" y="148" width="72" height="30"/>
<text class="tm" x="412" y="163" text-anchor="middle" dominant-baseline="middle">0 + 2</text>
<rect class="b" x="450" y="148" width="72" height="30"/>
<text class="tm" x="486" y="163" text-anchor="middle" dominant-baseline="middle">0 + 4</text>
<rect class="b" x="524" y="148" width="72" height="30"/>
<text class="tm" x="560" y="163" text-anchor="middle" dominant-baseline="middle">0 + 0</text>
<text class="tm" x="675" y="163" text-anchor="middle" dominant-baseline="middle">0 / 16</text>
</svg>
<figcaption>图 2：前 7 周每周 7 道新题，每题在第 2、7、21 天后各重做一次；格子里是「新题 + 重做」，橙色为当天合计 5 道及以上</figcaption>
</figure>

按「新题 40 分钟，第 2、7 天重写 15 分钟，第 21 天口述 5 分钟」估算，第 4～7 周每周是 7×40 + 14×15 + 7×5 = 525 分钟，约 8.8 小时，再加 2～3 小时读页面，正好 11～12 小时。每天只有半小时的话，不要砍掉重做，把八周拉长到十六周。

第 1 周只有 5 次重做，第 4 周涨到 21 次，所以前两周觉得轻松是正常的，别急着加新题。

## 四、一道题怎么做

**初见：限时 25 分钟独立想。** 前 5 分钟只做三件事：用自己的话复述题意、手算一个小样例、看数据范围。想不出最优解就先写暴力，暴力能帮你看清哪里在重复计算。

**卡住：只看思路，不看代码。** 读到「哦，用前缀和」就停，自己写。直接看代码会产生「我懂了」的错觉，因为看懂和写出是两种能力。

**写完：复述三句话。** 这三句写不出来，说明还没懂：

1. 识别信号：题面里哪个词提示了这种做法。
2. 不变量：循环过程中始终成立的是什么。
3. 错在哪：第一次写错的那一行，以及原因。

**重做：从空白文件开始。** 不看旧代码。写不出或要翻笔记，就把这道题的计数清零，从第 2 天重新排。

## 五、从约束认题型

| 题面里的约束或字眼 | 首先考虑 | 去哪一页 |
| --- | --- | --- |
| n ≤ 20 左右 | 枚举子集、回溯、状态压缩 | [回溯](#/paradigm/backtracking)、[DP 进阶](#/paradigm/dp-advanced) |
| n ≤ 500 左右 | O(n³)：区间 DP、Floyd | [DP 进阶](#/paradigm/dp-advanced)、[最短路](#/graph/shortest-path) |
| n ≤ 10⁵，要求子数组 / 子串 | 滑动窗口、前缀和 | [双指针](#/paradigm/two-pointers) |
| 数组已排序 | 二分、相向双指针 | [二分](#/sort/binary-search) |
| 值域很大但只问「最小的可行值」 | 在答案上二分 | [二分](#/sort/binary-search) |
| 「最少几步」且每步代价相同 | BFS | [DFS 与 BFS](#/graph/traversal) |
| 「第 k 大」「前 k 个」 | 堆、快速选择 | [堆](#/tree/heap) |
| 「下一个更大的」 | 单调栈 | [栈与队列](#/linear/stack-queue) |
| 「有先后依赖」 | 拓扑排序 | [拓扑排序](#/graph/mst-topo) |
| 「多少种方案」「最大价值」 | 动态规划 | [DP 入门](#/paradigm/dp-basics) |

表格给的是第一个该试的方向，不是答案。例如同样是「子数组」，元素可以为负时滑动窗口就不成立了，要换前缀和。怎样由 n 推出可接受的复杂度，见[复杂度分析](#/basic/complexity)。

## 例子：一道题走完四次

以「求和为 k 的子数组个数」（力扣 560）为例，数组 `[1, 2, -1, 3, -2, 4]`，k = 3，答案是 3。下面是一份示范记录：

| 时间 | 做了什么 | 留下的笔记 |
| --- | --- | --- |
| 第 0 天 | 先写暴力 O(n²)；试滑动窗口，发现有 −1、−2，右移 right 时和不一定变大；看提示「前缀和」后写出 | 信号：子数组 + 和 + **有负数** |
| 第 2 天 | 空白重写，忘了放初始的 `{0: 1}`，结果成了 1，漏掉两个从下标 0 开始的子数组 | 错在哪：空前缀也是一个前缀 |
| 第 7 天 | 12 分钟写对，并口述「先查再放」的原因 | 不变量：表里只有当前位置之前的前缀 |
| 第 21 天 | 只口述思路和复杂度，2 分钟 | 过关，移出列表 |

真正有价值的是右边一列。考前翻 49 道题的完整代码翻不完，翻 49 条「信号 + 错因」不到半小时。

## 深化：该按分类刷，还是随机刷

两种都要，但用在不同阶段。

**学新内容时按分类刷**。连做 4 道滑动窗口，才能看出「右端扩张、左端收缩」的骨架是同一个，变的只是合法条件。

**重做时要打乱**。按分类刷有个副作用：点开「滑动窗口」标签下的题，你已经知道答案是滑动窗口了，跳过的正好是面试里最难的那一步，即**判断用什么方法**。上面的日历自带打乱效果，例如第 5 周周三的任务是：

- 1 道本周新题（双指针或回溯）；
- 第 5 周周一的题（隔 2 天）；
- 第 4 周周三的题（隔 7 天，二叉树或堆）；
- 第 2 周周三的题（隔 21 天，链表、栈或哈希表）。

四道题来自三个分类，做之前遮住标签，先花 1 分钟写下「我打算用什么方法、依据是哪个词」，再动手。判断错了比代码写错更值得记录。

第 2、7、21 天这几个间隔是方便排日程的经验值，改成 3、10、30 也可以。关键是间隔逐次拉长，并且每次都从空白开始。

## 常见坑

| 浪费时间的做法 | 为什么没效果 | 换成 |
| --- | --- | --- |
| 以刷题数量为目标 | 300 道看过题解的题，不如 50 道能独立写出的 | 只统计「第 21 天仍能写出」的题数 |
| 一道题死磕三小时 | 缺的往往是没见过的模型，硬想想不出来 | 25 分钟没有进展就看思路 |
| 看懂题解就算做完 | 没有经历过边界错误，下次照样错 | 关掉题解重写，并跑空输入、单元素 |
| 背模板，不懂不变量 | 条件一变就不知道该改哪一行 | 能说出每个 `+1`、`-1` 的理由 |
| 一上来啃红黑树、KMP | 花两天，后面的页面几乎用不上 | 第一遍了解性质，第二遍再推导 |
| 只在 IDE 里写 | 面试白板没有补全和自动报错 | 每周至少 2 道在纯文本里写 |

> [!WARNING] 换语言、换题单、换笔记软件都不算进度
> 工具选一次就固定下来。本站代码统一用 Java 17，如果你用别的语言，把代码翻译一遍本身就是很好的练习。

## 自测题

> [!QUESTION] 为什么递归要排在二叉树和动态规划之前？
> 二叉树的高度、翻转等题都是「假设左右子树已经算好，再合并」；自顶向下的动态规划就是给递归加上缓存。递归的返回值约定没想清楚，这两类题只能靠背。

> [!QUESTION] 每周 7 道新题，稳定后每周要重做多少次？为什么？
> 21 次。每道题在第 2、7、21 天各重做一次，稳定后每周有 7 道题进入每个间隔，7 × 3 = 21。从第 4 周开始达到这个数。

> [!QUESTION] 题目 n ≤ 10⁵，你想到一个 O(n²) 的解法，下一步该做什么？
> 先估算：n² = 10¹⁰，按每秒约 10⁸ 次简单操作要上百秒，不可行，不必写完整。然后找重复计算在哪，看能否用哈希表、前缀和、单调栈或排序把一层循环降到 O(1) 或 O(log n)。

> [!QUESTION] 重做一道题时翻了一眼笔记才写出来，该怎么记？
> 当作没过，从第 2 天的间隔重新排。提示越少，练到的才越是「自己想起来」的能力。同时记下忘掉的是哪一点：是方法没认出来，还是边界写错了。

> [!QUESTION] 只剩两周就要面试，八周计划怎么压缩？
> 按依赖保留主干：复杂度、数组、链表、哈希表、栈、二分、二叉树、堆、双指针、BFS / DFS、DP 入门，约 11 页；每天 2 道新题，只保留第 2 天和第 7 天两次重做。红黑树、B+ 树只准备口述性质，不练手写。
