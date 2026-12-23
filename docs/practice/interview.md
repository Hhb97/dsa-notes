---
level: 进阶
tags: [面试, 题型识别, 答题思路, 复杂度速查, 追问]
summary: 考前速查：题面信号对应什么方法、现场从澄清到测试的答题步骤、常见追问，以及全部结构与排序的复杂度表和 14 道自测题。
---

# 面试高频题型与答题思路

> [!ABSTRACT] 一句话版本
> - 先从题面找信号（有序、连续子数组、第 k 大、最少步数、方案数），再决定方法，别凭印象套题。
> - 答题固定五步：**澄清 → 暴力 → 优化 → 写码 → 自测**，每一步都说出来。
> - 追问考的是边界：数据放不下内存、有重复、有负数、频繁修改时，你的方案哪一步先失效。

## 一、信号到方法：速查表

| 题面里的信号 | 方法 | 代表题 | 详见 |
| --- | --- | --- | --- |
| 找配对、去重、计数，不要求有序 | 哈希表 | 两数之和（力扣 1） | [哈希表](#/linear/hash) |
| 有序数组，或「最大值最小」 | 二分 | 首尾位置（34） | [二分查找](#/sort/binary-search) |
| 有序数组找两数、三数 | 相向双指针 | 三数之和（15） | [双指针](#/paradigm/two-pointers) |
| 连续子数组 / 子串的最长、最短 | 滑动窗口 | 无重复最长子串（3） | [双指针](#/paradigm/two-pointers) |
| 子数组和恰好为 k，可能有负数 | 前缀和 + 哈希表 | 和为 k 的子数组（560） | [前缀和](#/paradigm/two-pointers) |
| 括号匹配、最近的未处理元素 | 栈 | 有效的括号（20） | [栈与队列](#/linear/stack-queue) |
| 左右第一个更大 / 更小 | 单调栈 | 每日温度（739） | [栈与队列](#/linear/stack-queue) |
| 链表找中点、判环、原地反转 | 快慢指针、改指针 | 环形链表（141）、反转链表（206） | [链表](#/linear/linked-list) |
| 树的深度、路径、公共祖先 | 递归，后序合并 | 最近公共祖先（236） | [二叉树](#/tree/binary-tree) |
| 第 k 大、前 k 个、数据流 | 堆、快速选择 | 第 k 大元素（215） | [堆](#/tree/heap) |
| 前缀匹配、单词搜索提示 | 字典树 | 实现 Trie（208） | [字典树](#/tree/trie-union-find) |
| 动态连通、分组合并 | 并查集 | 省份数量（547） | [并查集](#/tree/trie-union-find) |
| 每步代价相同的最少步数 | BFS | 腐烂的橘子（994） | [BFS](#/graph/traversal) |
| 网格里数连通块 | DFS / BFS | 岛屿数量（200） | [图的遍历](#/graph/traversal) |
| 带非负权的最短路 | Dijkstra | 网络延迟时间（743） | [最短路](#/graph/shortest-path) |
| 先后依赖、能否全部完成 | 拓扑排序 | 课程表（207） | [拓扑排序](#/graph/mst-topo) |
| 列出所有方案，n 约 20 以内 | 回溯 | 子集（78）、全排列（46） | [回溯](#/paradigm/backtracking) |
| 区间重叠、合并 | 按端点排序 + 扫描 | 合并区间（56） | [贪心](#/paradigm/greedy-divide) |
| 只问方案数、最值，不要求列出 | 动态规划 | 爬楼梯（70）、编辑距离（72） | [DP 入门](#/paradigm/dp-basics) |
| 设计 O(1) 的 get / put | 哈希 + 双向链表 | LRU 缓存（146） | [缓存与跳表](#/practice/cache-skiplist) |
| 数据放不进内存 | 分片、位图、布隆过滤器 | 海量 TopK | [海量数据](#/practice/big-data) |

两个信号冲突时，以**数据范围**为准。例如「列出所有子集」配 n = 10⁵，一定是理解错了题意，因为光输出就有 2ⁿ 项。估算方法见[复杂度分析](#/basic/complexity)。

## 二、答题五步

按 45 分钟、一道中等题估算，时间只是参考：

| 步骤 | 大约用时 | 做什么 | 说出来的话 |
| --- | --- | --- | --- |
| 澄清 | 3 分钟 | 输入范围、有无重复 / 负数 / 空、返回什么 | 「数组可能为空吗？空的时候返回 0 可以吗？」 |
| 暴力 | 3 分钟 | 讲思路和复杂度，不急着写 | 「枚举所有买卖日是 O(n²)，n 到 10⁵ 会超时」 |
| 优化 | 8 分钟 | 指出重复计算，换掉它 | 「每个卖出日都在重新找最低价，可以边走边记」 |
| 写码 | 15 分钟 | 先写主干，变量名有含义 | 「lowest 是到今天为止的最低价」 |
| 自测 | 6 分钟 | 用小样例逐行走，再测边界 | 「空数组不进循环，返回 0」 |

剩下的时间留给追问。最容易丢分的不是没想出最优解，而是**沉默地写了十分钟，写完才发现理解错了题意**。先说思路，面试官点头后再动手。

想不出优化时，按顺序问自己三个问题：

1. 哪个量在被**重复计算**？能不能用变量、前缀和或哈希表记下来？
2. **排序**之后会不会变简单？代价只是 O(n log n)。
3. 能不能**固定一个维度**，只枚举另一个？

## 例子：完整走一遍「买卖股票」

> 给出每天的股价，只能买一次、卖一次，先买后卖，求最大收益。不赚钱就不买，返回 0。（力扣 121）

**澄清**：能否同一天买卖？可以，收益为 0，不影响答案。样例取 `[5, 2, 6, 1, 4, 3]`。

**暴力**：枚举买入日和卖出日，6 天有 15 种组合，O(n²)。

**优化**：固定卖出日，最优买入价就是它**之前的最低价**。这个值可以边走边维护，不用每次重找。

```java
static int maxProfit(int[] prices) {
    int lowest = Integer.MAX_VALUE, best = 0;
    for (int p : prices) {
        lowest = Math.min(lowest, p);
        best = Math.max(best, p - lowest);
    }
    return best;
}
```

<figure class="fig">
<svg viewBox="0 0 760 250" class="dg" role="img" aria-label="图 1：股价 5 2 6 1 4 3 的柱状图，标出每天为止的最低价与最大收益">
<rect class="b1" x="130" y="50" width="60" height="120"/>
<text class="tb" x="160" y="110" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tm" x="160" y="190" text-anchor="middle">第 1 天</text>
<text class="tm" x="160" y="214" text-anchor="middle">5</text>
<text class="tm" x="160" y="238" text-anchor="middle">0</text>
<rect class="b3" x="225" y="122" width="60" height="48"/>
<text class="tb" x="255" y="146" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tm" x="255" y="190" text-anchor="middle">第 2 天</text>
<text class="tm" x="255" y="214" text-anchor="middle">2</text>
<text class="tm" x="255" y="238" text-anchor="middle">0</text>
<rect class="b2" x="320" y="26" width="60" height="144"/>
<text class="tb" x="350" y="98" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tm" x="350" y="190" text-anchor="middle">第 3 天</text>
<text class="tm" x="350" y="214" text-anchor="middle">2</text>
<text class="tm" x="350" y="238" text-anchor="middle">4</text>
<rect class="b1" x="415" y="146" width="60" height="24"/>
<text class="tb" x="445" y="158" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tm" x="445" y="190" text-anchor="middle">第 4 天</text>
<text class="tm" x="445" y="214" text-anchor="middle">1</text>
<text class="tm" x="445" y="238" text-anchor="middle">4</text>
<rect class="b1" x="510" y="74" width="60" height="96"/>
<text class="tb" x="540" y="122" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="tm" x="540" y="190" text-anchor="middle">第 5 天</text>
<text class="tm" x="540" y="214" text-anchor="middle">1</text>
<text class="tm" x="540" y="238" text-anchor="middle">4</text>
<rect class="b1" x="605" y="98" width="60" height="72"/>
<text class="tb" x="635" y="134" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tm" x="635" y="190" text-anchor="middle">第 6 天</text>
<text class="tm" x="635" y="214" text-anchor="middle">1</text>
<text class="tm" x="635" y="238" text-anchor="middle">4</text>
<line class="l" x1="115" y1="170" x2="695" y2="170"/>
<text class="ts" x="20" y="214">到今天的最低价</text>
<text class="ts" x="20" y="238">目前最大收益</text>
<line class="la" x1="255" y1="118" x2="314" y2="40" marker-end="url(#arr-a)"/>
<text class="ta" x="262" y="70" text-anchor="middle">+4</text>
</svg>
<figcaption>图 1：从左往右扫一遍，每天只更新「到今天为止的最低价」和「今天卖能赚多少」。第 3 天取得最大收益 4</figcaption>
</figure>

**自测**：样例得 4（2 买 6 卖）；空数组得 0；一直下跌的 `[9, 5, 1]` 得 0。这里能暴露一个典型错误：直接用「最高价 − 最低价」会得到 6 − 1 = 5，但最低价 1 出现在最高价 6 之后，根本买不到。

时间 O(n)，空间 O(1)。如果是在自己的电脑上，还可以用暴力解验证：

```java
int[] a = r.ints(r.nextInt(9), 0, 10).toArray();
assert maxProfit(a) == maxProfitBrute(a);      // 对拍：快解法与暴力比对
```

随机生成长度 0～8 的小数组跑上万次，边界错误基本藏不住。本站的代码都用这种方式校验。

## 三、两段值得背熟的短代码

**TopK**：求最大的 k 个，用**小顶堆**。堆里留着目前最大的 k 个，堆顶是门槛，新元素比门槛大才进来。

```java
PriorityQueue<Integer> heap = new PriorityQueue<>();
for (int x : a) {
    if (heap.size() < k) heap.offer(x);
    else if (x > heap.peek()) {
        heap.poll();
        heap.offer(x);
    }
}
```

`[4, 9, 1, 7, 3, 8]`、k = 3：前三个 {4, 9, 1} 入堆，门槛 1；7 换掉 1，门槛 4；3 不够；8 换掉 4，剩 {7, 8, 9}。时间 O(n log k)，空间 O(k)，数据可以逐个到来。

**合并区间**：按左端点排序后，新区间只可能与结果的**最后一段**重叠。

```java
Arrays.sort(in, (x, y) -> Integer.compare(x[0], y[0]));
List<int[]> out = new ArrayList<>();
for (int[] cur : in) {
    if (out.isEmpty() || out.get(out.size() - 1)[1] < cur[0]) {
        out.add(cur.clone());
    } else {
        int[] last = out.get(out.size() - 1);
        last[1] = Math.max(last[1], cur[1]);
    }
}
```

<figure class="fig">
<svg viewBox="0 0 760 226" class="dg" role="img" aria-label="图 2：五个区间按左端点排序后合并为 1 到 6、8 到 12、14 到 15">
<text class="tm" x="102" y="20" text-anchor="middle">1</text>
<text class="tm" x="144" y="20" text-anchor="middle">2</text>
<text class="tm" x="186" y="20" text-anchor="middle">3</text>
<text class="tm" x="228" y="20" text-anchor="middle">4</text>
<text class="tm" x="270" y="20" text-anchor="middle">5</text>
<text class="tm" x="312" y="20" text-anchor="middle">6</text>
<text class="tm" x="354" y="20" text-anchor="middle">7</text>
<text class="tm" x="396" y="20" text-anchor="middle">8</text>
<text class="tm" x="438" y="20" text-anchor="middle">9</text>
<text class="tm" x="480" y="20" text-anchor="middle">10</text>
<text class="tm" x="522" y="20" text-anchor="middle">11</text>
<text class="tm" x="564" y="20" text-anchor="middle">12</text>
<text class="tm" x="606" y="20" text-anchor="middle">13</text>
<text class="tm" x="648" y="20" text-anchor="middle">14</text>
<text class="tm" x="690" y="20" text-anchor="middle">15</text>
<rect class="b1" x="102" y="32" width="126" height="22"/>
<text class="tm" x="165" y="43" text-anchor="middle" dominant-baseline="middle">[1,4]</text>
<rect class="b1" x="186" y="60" width="126" height="22"/>
<text class="tm" x="249" y="71" text-anchor="middle" dominant-baseline="middle">[3,6]</text>
<rect class="b1" x="396" y="88" width="84" height="22"/>
<text class="tm" x="438" y="99" text-anchor="middle" dominant-baseline="middle">[8,10]</text>
<rect class="b1" x="438" y="116" width="126" height="22"/>
<text class="tm" x="501" y="127" text-anchor="middle" dominant-baseline="middle">[9,12]</text>
<rect class="b1" x="648" y="144" width="42" height="22"/>
<text class="tm" x="669" y="155" text-anchor="middle" dominant-baseline="middle">[14,15]</text>
<line class="ld" x1="102" y1="180" x2="690" y2="180"/>
<rect class="b2" x="102" y="192" width="210" height="26"/>
<text class="tm" x="207" y="205" text-anchor="middle" dominant-baseline="middle">[1,6]</text>
<rect class="b2" x="396" y="192" width="168" height="26"/>
<text class="tm" x="480" y="205" text-anchor="middle" dominant-baseline="middle">[8,12]</text>
<rect class="b2" x="648" y="192" width="42" height="26"/>
<text class="tm" x="669" y="205" text-anchor="middle" dominant-baseline="middle">[14,15]</text>
</svg>
<figcaption>图 2：按左端点排序后依次放上时间轴：蓝色与前一段重叠就并进去，断开就另起一段，下方绿色为结果</figcaption>
</figure>

两处细节常被追问：右端点要取 `max`，因为 `[1, 9]` 可以完全包住 `[2, 3]`；比较器用 `Integer.compare` 而不是相减，因为 `x[0] - y[0]` 在一正一负且绝对值很大时会溢出。

## 四、常见追问

| 你的答案 | 追问 | 回答要点 |
| --- | --- | --- |
| 哈希表 O(1) | 最坏呢？ | 全部冲突时退化；JDK 8 起 `HashMap` 的长链会转红黑树，见[哈希表](#/linear/hash) |
| 快排 O(n log n) | 什么时候变 O(n²)？怎么避免？ | 每次切分极不均匀，如有序数组取首元素；随机基准、三数取中、三路划分 |
| 堆求 TopK | 100 亿个数、内存 1 GB 呢？ | 堆只占 O(k)，流式读即可；多机则各出 TopK 再合并。求**出现次数**最多的才需要先按哈希分片 |
| 递归遍历 | 树退化成链呢？ | 深度 O(n)，可能栈溢出，改显式栈，见[递归](#/basic/recursion) |
| Dijkstra | 有负权边呢？ | 「已确定的点不会再变近」不再成立，改用 Bellman-Ford |
| 前缀和 O(1) 查询 | 数组会修改呢？ | 每次修改要重建 O(n)，改用树状数组，查改都是 O(log n) |
| 二维 DP | 空间能省吗？ | 只依赖上一行就用滚动数组；若要还原方案，则仍需保留决策 |
| LRU | 多线程呢？ | `get` 也会改链表，读写都要加锁；或分段加锁，牺牲全局精确顺序 |

回答追问的句式是「**哪个前提变了 → 原方案哪一步失效 → 换成什么 → 代价是什么**」。直接报一个新算法名，往往会引出下一个更难的追问。

## 五、复杂度速查

**数据结构**（平均；最坏不同的单独注明，L 为单词长度）：

| 结构 | 查找 | 插入 | 删除 | 备注 |
| --- | --- | --- | --- | --- |
| [数组](#/linear/array) | 按下标 O(1)，按值 O(n) | 中间 O(n)，末尾均摊 O(1) | 中间 O(n)，末尾 O(1) | 有序时按值 O(log n) |
| [链表](#/linear/linked-list) | O(n) | 已知位置 O(1) | 已知前驱 O(1) | 双向链表已知节点即可删 |
| [栈、队列](#/linear/stack-queue) | 只看端点 O(1) | O(1) | O(1) | 数组实现时为均摊 |
| [哈希表](#/linear/hash) | O(1)，最坏 O(n) | O(1)，最坏 O(n) | O(1)，最坏 O(n) | 无序 |
| [二叉搜索树](#/tree/bst-avl) | O(log n)，最坏 O(n) | 同左 | 同左 | 顺序插入会退化成链 |
| [AVL](#/tree/bst-avl)、[红黑树](#/tree/red-black) | O(log n) | O(log n) | O(log n) | 最坏也成立 |
| [B+ 树](#/tree/b-tree) | O(log n) | O(log n) | O(log n) | 高度低，磁盘 IO 少 |
| [堆](#/tree/heap) | 堆顶 O(1)，任意值 O(n) | O(log n) | 堆顶 O(log n) | 建堆 O(n) |
| [字典树](#/tree/trie-union-find) | O(L) | O(L) | O(L) | 与单词总数无关 |
| [并查集](#/tree/trie-union-find) | 均摊近似 O(1) | 合并同左 | 不支持 | 路径压缩 + 按秩合并 |
| [跳表](#/practice/cache-skiplist) | O(log n)，最坏 O(n) | 同左 | 同左 | 期望值，靠随机层高 |

**排序**：

| 算法 | 最好 | 平均 | 最坏 | 额外空间 | 稳定 |
| --- | --- | --- | --- | --- | --- |
| [冒泡](#/sort/simple) | O(n)，需提前退出 | O(n²) | O(n²) | O(1) | 是 |
| [选择](#/sort/simple) | O(n²) | O(n²) | O(n²) | O(1) | 否 |
| [插入](#/sort/simple) | O(n) | O(n²) | O(n²) | O(1) | 是 |
| [希尔](#/sort/simple) | O(n log n) | 取决于增量 | 折半增量 O(n²) | O(1) | 否 |
| [归并](#/sort/merge-quick) | O(n log n) | O(n log n) | O(n log n) | O(n) | 是 |
| [快排](#/sort/merge-quick) | O(n log n) | O(n log n) | O(n²) | 栈 O(log n)，最坏 O(n) | 否 |
| [堆排](#/tree/heap) | O(n log n) | O(n log n) | O(n log n) | O(1) | 否 |
| [计数](#/sort/linear) | O(n + k) | O(n + k) | O(n + k) | O(n + k) | 是 |
| [基数](#/sort/linear) | O(d(n + r)) | O(d(n + r)) | O(d(n + r)) | O(n + r) | 是 |
| [桶](#/sort/linear) | O(n) | 均匀时 O(n) | O(n²) | O(n) | 取决于桶内排序 |

k 为值域大小，d 为位数，r 为进制。堆排的最好情况按元素互不相同计。

**图**（V 个点、E 条边，邻接表）：DFS、BFS、拓扑排序都是 O(V + E)；Dijkstra 用二叉堆是 O((V + E) log V)；Bellman-Ford 是 O(V·E)；Floyd 是 O(V³)；Kruskal 是 O(E log E)。

## 深化：从「一次交易」追问到「最多 k 次」

买卖股票是很适合练追问的题，条件每放宽一点，方法就换一次。仍用 `[5, 2, 6, 1, 4, 3]`。

**不限次数**（力扣 122）：把每段上涨都吃掉，累加所有正的日差，4 + 3 = 7。这是贪心，成立的原因是任何一次「第 i 天买、第 j 天卖」都能拆成相邻两天的差之和，去掉负的只会更好。

**最多 k 次**（力扣 188）：贪心失效，因为次数成了稀缺资源，要决定用在哪一段。这时需要把「用了几次、手里有没有」记进状态，变成动态规划：

```java
static int maxProfitK(int[] prices, int k) {
    int[] hold = new int[k + 1], cash = new int[k + 1];
    Arrays.fill(hold, Integer.MIN_VALUE / 2);
    for (int p : prices) {
        for (int j = 1; j <= k; j++) {
            hold[j] = Math.max(hold[j], cash[j - 1] - p);
            cash[j] = Math.max(cash[j], hold[j] + p);
        }
    }
    return cash[k];
}
```

`hold[j]` 是第 j 次买入后手里的最大余额，`cash[j]` 是最多完成 j 次交易的最大收益。k = 2 时：

| 股价 | hold[1] | cash[1] | hold[2] | cash[2] |
| --- | --- | --- | --- | --- |
| 5 | −5 | 0 | −5 | 0 |
| 2 | −2 | 0 | −2 | 0 |
| 6 | −2 | 4 | −2 | 4 |
| 1 | −1 | 4 | 3 | 4 |
| 4 | −1 | 4 | 3 | 7 |
| 3 | −1 | 4 | 3 | 7 |

股价为 1 时，`hold[2]` = 第一次赚的 4 − 1 = 3；到 4 时卖出得 7。注意 `cash[1]` 这一列就是只交易一次的答案，而 `hold[1]` 正好是「最低价」的相反数，**一次交易的写法就是 k = 1 的特例**。

时间 O(n·k)，空间 O(k)。能把三个版本串起来讲，比分别背三段代码有说服力得多。初值取 `Integer.MIN_VALUE / 2`，是为了防止它再减去股价时溢出。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 听完题立刻写代码 | 题意理解错，十分钟白费 | 先复述题意，再用一个小样例确认 |
| 只报最优解，不提暴力 | 面试官看不到推导，像是背的 | 用一句话带过暴力和它的瓶颈 |
| 求最大的 k 个却用大顶堆装全部数据 | 空间 O(n)，数据流场景不可用 | 大小为 k 的小顶堆 |
| 比较器写 `a - b` | 溢出后顺序错乱 | `Integer.compare(a, b)` |
| 用 `==` 比较两个 `Integer` | 默认只有 −128～127 保证复用缓存，超出后通常为 false | `equals`，或先拆箱 |
| 用 `Stack`、`LinkedList` 当栈 | `Stack` 继承 `Vector`，方法都带同步；`LinkedList` 每个元素一个节点 | `ArrayDeque` |
| 写完就说「好了」 | 小错要等面试官指出 | 主动走一遍样例，再测空输入和单元素 |

> [!TIP] 卡住时说什么
> 说出目前知道的：「暴力是 O(n²)，瓶颈在内层找最小值，我在想能不能提前算好」。这样面试官才知道该往哪个方向提示。

## 自测题

> [!QUESTION] ① 基础：题目 n ≤ 20，要求选出若干元素使得和最接近 target，用什么方法？
> 枚举子集。2²⁰ ≈ 105 万种，回溯时顺带维护当前和，毫秒到几十毫秒级。看到 n 在 20 左右，指数级就是被允许的。

> [!QUESTION] ① 基础：递归版反转链表的空间复杂度是多少？
> O(n)，每个节点对应一个栈帧。迭代版用三个指针是 O(1)。面试时要主动说出这个区别，长链表用递归还可能栈溢出。

> [!QUESTION] ② 线性：什么时候用两数之和的哈希解法，什么时候用双指针？
> 数组无序且要返回原下标，用哈希表，时间 O(n)、空间 O(n)。数组已经有序，用双指针，时间 O(n)、空间 O(1)。为了用双指针而先排序，要付出 O(n log n)，还会打乱下标。

> [!QUESTION] ② 线性：每日温度这类题，单调栈为什么是 O(n)？
> 每个下标入栈一次、出栈最多一次，总操作不超过 2n。栈里存的是还没等到更高温度的日子，从栈底到栈顶温度不升。

> [!QUESTION] ③ 树：验证一棵树是不是二叉搜索树，只比较父子节点为什么不够？
> 约束是对整棵子树的。根为 5、右孩子为 8、8 的左孩子为 3 时，每对父子都满足大小关系，但 3 在 5 的右子树里却小于 5。应当向下传递允许的上下界，或者检查中序遍历是否严格递增。

> [!QUESTION] ③ 树：求第 k 大，堆和快速选择怎么选？
> 数据能全部放进内存、允许修改数组、只求一次，用快速选择，平均 O(n)、最坏 O(n²)。数据是流式的，或放不下内存，用大小为 k 的小顶堆，O(n log k)、空间 O(k)。

> [!QUESTION] ④ 图：BFS 应该在入队时标记已访问，还是出队时？
> 入队时。出队时才标记，同一个点可能被多个邻居重复放进队列，稠密图里队列会膨胀到边数的级别。

> [!QUESTION] ④ 图：怎么判断课程安排能否完成？
> 拓扑排序。反复取出入度为 0 的点，并把它指向的点入度减 1；最后取出的点数等于总数就能完成，少了说明剩下的点里有环。时间 O(V + E)。

> [!QUESTION] ⑤ 排序：什么是稳定排序，什么场景必须要？
> 相等元素保持原来的先后次序。例如先按时间排好，再按金额排序，希望金额相同的仍按时间排列，就需要稳定排序。Java 对象数组的 `Arrays.sort` 是稳定的；基本类型数组不保证，因为相等的 int 无法区分，也不需要。

> [!QUESTION] ⑤ 查找：「把数组分成 m 段，使最大的段和最小」为什么能二分？
> 设上限为 x，x 越大需要的段数越少，「能否在 m 段内完成」随 x 先否后是，具备单调性。下界取最大元素，上界取总和，每次用 O(n) 贪心检验。

> [!QUESTION] ⑥ 思想：面额 [1, 3, 4] 凑 6，贪心为什么错？
> 贪心先取 4，剩 2 只能用两个 1，共 3 枚；最优是 3 + 3，共 2 枚。应该用动态规划：`dp[x] = min(dp[x − c]) + 1`，共 O(金额 × 面额种数)。

> [!QUESTION] ⑥ 思想：回溯和动态规划怎么区分？
> 要**列出**每个方案用回溯，输出本身就是指数级的。只问**有多少种**或最优值，并且子问题会重复，用动态规划。例如「有哪些子集和为 target」用回溯，「有多少个子集和为 target」用背包。

> [!QUESTION] ⑦ 工程：LRU 为什么要双向链表，单向行不行？
> 命中后要把节点从中间摘下来，需要改前驱的 `next`。单向链表找前驱要 O(n)，双向链表直接有 `prev`，是 O(1)。节点里还要存 key，淘汰尾节点时才能同步删除哈希表里的那一项。

> [!QUESTION] ⑦ 工程：40 亿个 32 位无符号整数，判断某个数是否出现过，内存至少要多少？
> 用位图，每个可能的值占 1 位，2³² 位 = 512 MB，与数据条数无关。若内存更小又能容忍少量误判，用布隆过滤器：说「不存在」一定准确，说「存在」可能是错的。
