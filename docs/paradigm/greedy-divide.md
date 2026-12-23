---
level: 进阶
tags: [贪心, 交换论证, 区间调度, 分治, 主定理, 快速幂]
summary: 用交换论证判断贪心什么时候成立，拿硬币反例看它怎么失败；再用快速幂和最大子数组讲清分治的拆、解、合。
---

# 贪心与分治

> [!ABSTRACT] 一句话版本
> - 贪心每步只取当前最优且不反悔，**必须能证明**「总有一个最优解包含这一步」；证不出来就找反例，找到反例就换动态规划。
> - 区间题的第一步是选对排序键：选最多不重叠按**右端点**，合并和会议室按**左端点**。
> - 分治把问题拆成同类子问题再合并，复杂度由「拆几份、每份多大、合并多贵」三个数决定。

## 一、贪心解决什么问题，什么时候失效

[动态规划](#/paradigm/dp-basics)会比较每一步的所有选择，贪心只看一个，所以快。代价是它可能错。用面值 `[1, 3, 4]` 凑 6，要求硬币最少：

| 方法 | 过程 | 枚数 |
| --- | --- | --- |
| 贪心：每次拿最大的 | 4 + 1 + 1 | 3 |
| 最优 | 3 + 3 | 2 |

第一步拿 4 之后，剩下的 2 只能用两个 1 凑，而 6 的最优解里根本没有 4。面值换成 `[1, 5, 10, 20, 50, 100]`，在 0～1000 上逐个与 DP 对比，贪心全部正确。同一段代码，对不对取决于数据，所以**贪心不能靠「感觉对」，要靠证明**。面值 `[3, 4]` 凑 6 时更糟：贪心拿了 4 就卡住，返回无解，实际上 3 + 3 可以。

## 二、交换论证：以区间调度为例

给一组区间，最多能选几个互不重叠的（端点相接不算重叠）？贪心策略是：**每次选右端点最小、且不与已选冲突的**。

```java
static int maxNonOverlap(int[][] iv) {
    int[][] a = iv.clone();
    Arrays.sort(a, Comparator.comparingInt(x -> x[1]));   // 按右端点升序
    int count = 0, end = Integer.MIN_VALUE;
    for (int[] x : a) {
        if (x[0] >= end) {
            count++;
            end = x[1];
        }
    }
    return count;
}
```

证明分两步：

1. **第一步选得对**。设右端点最小的区间是 g，任取一个最优解，它最早结束的区间是 x。因为 `g.end ≤ x.end`，把 x 换成 g，后面的区间仍然不冲突，个数也不变。所以**存在一个包含 g 的最优解**。
2. **剩下的是同样的问题**。选定 g 后，只需在起点不早于 `g.end` 的区间里继续选最多个，对它重复第 1 步即可。

<figure class="fig">
<svg viewBox="0 0 760 176" class="dg" role="img" aria-label="图 1：把最优解的第一个区间 3 到 5 换成 1 到 4，仍然不冲突，个数不变">
<text class="tm" x="90" y="166" text-anchor="middle">0</text>
<text class="tm" x="146" y="166" text-anchor="middle">1</text>
<text class="tm" x="202" y="166" text-anchor="middle">2</text>
<text class="tm" x="258" y="166" text-anchor="middle">3</text>
<text class="tm" x="314" y="166" text-anchor="middle">4</text>
<text class="tm" x="370" y="166" text-anchor="middle">5</text>
<text class="tm" x="426" y="166" text-anchor="middle">6</text>
<text class="tm" x="482" y="166" text-anchor="middle">7</text>
<text class="tm" x="538" y="166" text-anchor="middle">8</text>
<text class="tm" x="594" y="166" text-anchor="middle">9</text>
<text class="tm" x="650" y="166" text-anchor="middle">10</text>
<text class="tm" x="706" y="166" text-anchor="middle">11</text>
<text class="ts" x="90" y="24">某个最优解：[3, 5]、[5, 7]、[8, 11]</text>
<rect class="b3" x="258" y="34" width="112" height="30"/>
<text class="tb" x="314" y="49" text-anchor="middle" dominant-baseline="middle">[3, 5]</text>
<rect class="b" x="370" y="34" width="112" height="30"/>
<text class="tb" x="426" y="49" text-anchor="middle" dominant-baseline="middle">[5, 7]</text>
<rect class="b" x="538" y="34" width="168" height="30"/>
<text class="tb" x="622" y="49" text-anchor="middle" dominant-baseline="middle">[8, 11]</text>
<text class="ts" x="90" y="94">把第一个换成右端点最小的 [1, 4]，还是 3 个</text>
<rect class="b2" x="146" y="104" width="168" height="30"/>
<text class="tb" x="230" y="119" text-anchor="middle" dominant-baseline="middle">[1, 4]</text>
<rect class="b" x="370" y="104" width="112" height="30"/>
<text class="tb" x="426" y="119" text-anchor="middle" dominant-baseline="middle">[5, 7]</text>
<rect class="b" x="538" y="104" width="168" height="30"/>
<text class="tb" x="622" y="119" text-anchor="middle" dominant-baseline="middle">[8, 11]</text>
<line class="ld" x1="370" y1="24" x2="370" y2="148"/>
</svg>
<figcaption>图 1：交换论证的一次具体替换：4 ≤ 5，换掉第一个区间不会碰到后面的 [5, 7]</figcaption>
</figure>

按别的键排序，第 1 步的替换就不成立，反例也很小：

| 排序键 | 反例 | 贪心 | 最优 |
| --- | --- | --- | --- |
| 左端点最早 | [0,10] [1,2] [3,4] | 1 | 2 |
| 长度最短 | [1,5] [4,7] [6,10] | 1（选了 [4,7]） | 2 |

排序 O(n log n)，扫描 O(n)，合计 O(n log n)。

## 三、区间题的四种问法

| 问题 | 排序键 | 判断 | 端点相接 |
| --- | --- | --- | --- |
| 最多不重叠 | 右端点 | `start >= end` 就选 | 不算重叠 |
| 合并区间 | 左端点 | `start <= last.end` 就并入 | 合并 |
| 最少箭（射爆所有气球） | 右端点 | `start > pos` 才补一箭 | 一箭能射中两个 |
| 最少会议室 | 左端点 | 最早结束的那间空了就复用 | 可以接着用 |

合并区间最常见的错误是右端点直接覆盖：`[1, 6]` 后面来了 `[2, 4]`，写成 `last[1] = x[1]` 会缩短成 `[1, 4]`，必须取较大值。

```java
static int[][] merge(int[][] iv) {
    int[][] a = iv.clone();
    Arrays.sort(a, Comparator.comparingInt(x -> x[0]));   // 按左端点升序
    List<int[]> out = new ArrayList<>();
    for (int[] x : a) {
        int[] last = out.isEmpty() ? null : out.get(out.size() - 1);
        if (last == null || last[1] < x[0]) out.add(x.clone());
        else last[1] = Math.max(last[1], x[1]);           // 不能直接写成 x[1]
    }
    return out.toArray(new int[0][]);
}
```

会议室要的是**同一时刻最多有几个会议在开**。[小顶堆](#/tree/heap)里放每间会议室的结束时间，新会议只需和最早空出来的那间比：

```java
static int minRooms(int[][] iv) {
    int[][] a = iv.clone();
    Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
    PriorityQueue<Integer> ends = new PriorityQueue<>();
    for (int[] x : a) {
        if (!ends.isEmpty() && ends.peek() <= x[0]) ends.poll();   // 最早空出来的那间可以复用
        ends.add(x[1]);
    }
    return ends.size();
}
```

`[1,2] [2,3] [3,4]` 这组数据能区分三种问法：最多不重叠是 3 个，最少箭是 2 支，会议室只要 1 间。

### 跳跃游戏

`a[i]` 是从 i 最多能跳的格数，问能否到终点。不用决定每次跳到哪，只要维护「目前最远能到哪」；最少步数则像 BFS 一样按层推进，`end` 是当前步数能覆盖的右边界。

```java
static int minJumps(int[] a) {
    int steps = 0, end = 0, far = 0;
    for (int i = 0; i < a.length - 1; i++) {
        far = Math.max(far, i + a[i]);
        if (i == end) {                       // 当前这一步能覆盖的范围用完了
            steps++;
            end = far;
        }
    }
    return steps;
}
```

`[3, 4, 1, 1, 1, 9]` 可以说明贪的是**覆盖范围**，不是「跳得最远」：从 0 直接跳 3 格落在下标 3，之后每次只能走 1 格，共 3 步；先跳 1 格到值为 4 的位置，2 步就到。

## 四、分治：拆、解、合

分治的三步是：拆成规模更小的**同类**问题，递归解决，再合并。如果递归式是 T(n) = a·T(n/b) + f(n)，主定理比较的是 f(n) 与 n^(log_b a)，也就是「合并的代价」与「叶子的总数」谁大：

| 算法 | a, b, f(n) | 叶子数 | 结果 |
| --- | --- | --- | --- |
| 二分查找 | 1, 2, O(1) | 1 | 每层一样多：O(log n) |
| 归并排序 | 2, 2, O(n) | n | 每层一样多：O(n log n) |
| 遍历平衡二叉树 | 2, 2, O(1) | n | 叶子主导：O(n) |
| Karatsuba 大数乘法 | 3, 2, O(n) | n^1.585 | 叶子主导：O(n^1.585) |

用到的大 O 与递归树基础见[复杂度分析](#/basic/complexity)和[递归](#/basic/recursion)，排序的例子见[归并与快排](#/sort/merge-quick)。

**快速幂**是只递归一边的分治：xⁿ = (x^(n/2))²，n 为奇数时多乘一个 x。写成循环就是按二进制位处理：

```java
static long powMod(long x, long n, long mod) {
    long result = 1 % mod;
    x %= mod;
    while (n > 0) {
        if ((n & 1) == 1) {
            result = result * x % mod;
            mults++;
        }
        x = x * x % mod;
        mults++;
        n >>= 1;
    }
    return result;
}
```

算 3¹³，13 的二进制是 1101：

| n | 最低位 | result | x（平方后） |
| --- | --- | --- | --- |
| 13 | 1 | 3 | 9 |
| 6 | 0 | 3 | 81 |
| 3 | 1 | 3 × 81 = 243 | 6 561 |
| 1 | 1 | 243 × 6 561 = 1 594 323 | （不再使用） |

乘法次数是「二进制位数 + 1 的个数」：13 用了 4 + 3 = 7 次；指数为 10⁹ 时是 30 + 13 = 43 次，而逐个相乘要 10⁹ 次。

## 例子：区间调度逐步推演

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 2：七个区间按右端点升序排列，贪心依次选中 1 到 4、5 到 7、8 到 11">
<line class="ld" x1="90" y1="22" x2="90" y2="232"/>
<text class="tm" x="90" y="250" text-anchor="middle">0</text>
<line class="ld" x1="146" y1="22" x2="146" y2="232"/>
<text class="tm" x="146" y="250" text-anchor="middle">1</text>
<line class="ld" x1="202" y1="22" x2="202" y2="232"/>
<text class="tm" x="202" y="250" text-anchor="middle">2</text>
<line class="ld" x1="258" y1="22" x2="258" y2="232"/>
<text class="tm" x="258" y="250" text-anchor="middle">3</text>
<line class="ld" x1="314" y1="22" x2="314" y2="232"/>
<text class="tm" x="314" y="250" text-anchor="middle">4</text>
<line class="ld" x1="370" y1="22" x2="370" y2="232"/>
<text class="tm" x="370" y="250" text-anchor="middle">5</text>
<line class="ld" x1="426" y1="22" x2="426" y2="232"/>
<text class="tm" x="426" y="250" text-anchor="middle">6</text>
<line class="ld" x1="482" y1="22" x2="482" y2="232"/>
<text class="tm" x="482" y="250" text-anchor="middle">7</text>
<line class="ld" x1="538" y1="22" x2="538" y2="232"/>
<text class="tm" x="538" y="250" text-anchor="middle">8</text>
<line class="ld" x1="594" y1="22" x2="594" y2="232"/>
<text class="tm" x="594" y="250" text-anchor="middle">9</text>
<line class="ld" x1="650" y1="22" x2="650" y2="232"/>
<text class="tm" x="650" y="250" text-anchor="middle">10</text>
<line class="ld" x1="706" y1="22" x2="706" y2="232"/>
<text class="tm" x="706" y="250" text-anchor="middle">11</text>
<rect class="b2" x="146" y="26" width="168" height="24"/>
<text class="t" x="230" y="38" text-anchor="middle" dominant-baseline="middle">[1, 4]</text>
<rect class="b4" x="258" y="55" width="112" height="24"/>
<text class="t" x="314" y="67" text-anchor="middle" dominant-baseline="middle">[3, 5]</text>
<rect class="b4" x="90" y="84" width="336" height="24"/>
<text class="t" x="258" y="96" text-anchor="middle" dominant-baseline="middle">[0, 6]</text>
<rect class="b2" x="370" y="113" width="112" height="24"/>
<text class="t" x="426" y="125" text-anchor="middle" dominant-baseline="middle">[5, 7]</text>
<rect class="b4" x="258" y="142" width="336" height="24"/>
<text class="t" x="426" y="154" text-anchor="middle" dominant-baseline="middle">[3, 9]</text>
<rect class="b4" x="426" y="171" width="224" height="24"/>
<text class="t" x="538" y="183" text-anchor="middle" dominant-baseline="middle">[6, 10]</text>
<rect class="b2" x="538" y="200" width="168" height="24"/>
<text class="t" x="622" y="212" text-anchor="middle" dominant-baseline="middle">[8, 11]</text>
</svg>
<figcaption>图 2：按右端点从早到晚排好，绿色是选中的 3 个；红色与它前面最近选中的区间冲突</figcaption>
</figure>

| 步 | 区间 | 上一个选中的右端点 | 结果 |
| --- | --- | --- | --- |
| 1 | [1, 4] | — | 选中 |
| 2 | [3, 5] | 4 | 3 < 4，跳过 |
| 3 | [0, 6] | 4 | 0 < 4，跳过 |
| 4 | [5, 7] | 4 | 选中 |
| 5 | [3, 9] | 7 | 3 < 7，跳过 |
| 6 | [6, 10] | 7 | 6 < 7，跳过 |
| 7 | [8, 11] | 7 | 选中 |

最多 3 个。同一组数据问「最少几间会议室」，答案是 4：在 3 到 4 之间，`[1,4]`、`[3,5]`、`[0,6]`、`[3,9]` 同时进行。

## 深化：最大子数组，分治与 Kadane

在 `[-2, 1, -3, 4, -1, 2, 1, -5]` 里找和最大的连续一段。从中间切开，答案只有三种可能：全在左、全在右、**跨过中间**。前两种递归，第三种从中间往两边各扫一次：

```java
static int maxSubDivide(int[] a, int lo, int hi) {
    if (lo == hi) return a[lo];
    int mid = lo + (hi - lo) / 2;
    int left = maxSubDivide(a, lo, mid);
    int right = maxSubDivide(a, mid + 1, hi);
    return Math.max(crossing(a, lo, mid, hi), Math.max(left, right));
}

static int crossing(int[] a, int lo, int mid, int hi) {
    int sum = 0, bestL = Integer.MIN_VALUE, bestR = Integer.MIN_VALUE;
    for (int i = mid; i >= lo; i--) bestL = Math.max(bestL, sum += a[i]);
    sum = 0;
    for (int i = mid + 1; i <= hi; i++) bestR = Math.max(bestR, sum += a[i]);
    return bestL + bestR;
}
```

<figure class="fig">
<svg viewBox="0 0 760 272" class="dg" role="img" aria-label="图 3：数组 -2 1 -3 4 -1 2 1 -5 的分治树，每个节点给出左、右、跨中间三个候选值，根的答案是 6">
<line class="l" x1="116" y1="196" x2="72" y2="220"/>
<line class="l" x1="116" y1="196" x2="160" y2="220"/>
<line class="l" x1="204" y1="128" x2="116" y2="152"/>
<line class="l" x1="292" y1="196" x2="248" y2="220"/>
<line class="l" x1="292" y1="196" x2="336" y2="220"/>
<line class="l" x1="204" y1="128" x2="292" y2="152"/>
<line class="l" x1="380" y1="60" x2="204" y2="84"/>
<line class="l" x1="468" y1="196" x2="424" y2="220"/>
<line class="l" x1="468" y1="196" x2="512" y2="220"/>
<line class="l" x1="556" y1="128" x2="468" y2="152"/>
<line class="l" x1="644" y1="196" x2="600" y2="220"/>
<line class="l" x1="644" y1="196" x2="688" y2="220"/>
<line class="l" x1="556" y1="128" x2="644" y2="152"/>
<line class="l" x1="380" y1="60" x2="556" y2="84"/>
<rect class="b" x="46" y="220" width="52" height="34"/>
<text class="tb" x="72" y="237" text-anchor="middle" dominant-baseline="middle">−2</text>
<rect class="b" x="134" y="220" width="52" height="34"/>
<text class="tb" x="160" y="237" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="38" y="152" width="156" height="44"/>
<text class="ts" x="116" y="170" text-anchor="middle">左 −2  右 1  跨 −1</text>
<text class="tb" x="116" y="188" text-anchor="middle">取 1</text>
<rect class="b" x="222" y="220" width="52" height="34"/>
<text class="tb" x="248" y="237" text-anchor="middle" dominant-baseline="middle">−3</text>
<rect class="b" x="310" y="220" width="52" height="34"/>
<text class="tb" x="336" y="237" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b1" x="214" y="152" width="156" height="44"/>
<text class="ts" x="292" y="170" text-anchor="middle">左 −3  右 4  跨 1</text>
<text class="tb" x="292" y="188" text-anchor="middle">取 4</text>
<rect class="b1" x="84" y="84" width="240" height="44"/>
<text class="ts" x="204" y="102" text-anchor="middle">左 1  右 4  跨 2</text>
<text class="tb" x="204" y="120" text-anchor="middle">取 4</text>
<rect class="b" x="398" y="220" width="52" height="34"/>
<text class="tb" x="424" y="237" text-anchor="middle" dominant-baseline="middle">−1</text>
<rect class="b" x="486" y="220" width="52" height="34"/>
<text class="tb" x="512" y="237" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="390" y="152" width="156" height="44"/>
<text class="ts" x="468" y="170" text-anchor="middle">左 −1  右 2  跨 1</text>
<text class="tb" x="468" y="188" text-anchor="middle">取 2</text>
<rect class="b" x="574" y="220" width="52" height="34"/>
<text class="tb" x="600" y="237" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="662" y="220" width="52" height="34"/>
<text class="tb" x="688" y="237" text-anchor="middle" dominant-baseline="middle">−5</text>
<rect class="b1" x="566" y="152" width="156" height="44"/>
<text class="ts" x="644" y="170" text-anchor="middle">左 1  右 −5  跨 −4</text>
<text class="tb" x="644" y="188" text-anchor="middle">取 1</text>
<rect class="b1" x="436" y="84" width="240" height="44"/>
<text class="ts" x="556" y="102" text-anchor="middle">左 2  右 1  跨 3</text>
<text class="tb" x="556" y="120" text-anchor="middle">取 3</text>
<rect class="b2" x="230" y="16" width="300" height="44"/>
<text class="ts" x="380" y="34" text-anchor="middle">左 4  右 3  跨 6</text>
<text class="tb" x="380" y="52" text-anchor="middle">取 6</text>
</svg>
<figcaption>图 3：每个节点取「左 / 右 / 跨中间」三者最大。根节点的 6 来自跨中间：左半后缀 4 + 右半前缀 2</figcaption>
</figure>

递归式是 T(n) = 2T(n/2) + O(n)，即 O(n log n)。Kadane 换了个角度：只看**以 i 结尾**的最大和，要么接上前面，要么从 i 重新开始，每个位置 O(1)，总共 O(n)：

```java
static int kadane(int[] a) {
    int cur = a[0], best = a[0];
    for (int i = 1; i < a.length; i++) {
        cur = Math.max(cur + a[i], a[i]);     // 以 i 结尾：接上前面，或从 i 重新开始
        best = Math.max(best, cur);
    }
    return best;
}
```

| a[i] | −2 | 1 | −3 | 4 | −1 | 2 | 1 | −5 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| cur | −2 | 1 | −2 | 4 | 3 | 5 | 6 | 1 |
| best | −2 | 1 | 1 | 4 | 4 | 5 | 6 | 6 |

两者都得 6（子数组 `[4, -1, 2, 1]`）。单次查询用 Kadane；分治的价值在于「左右两段可以合并成一段」这个结构：给每段存总和、最大前缀、最大后缀、最大子段四个值，就能放进线段树，支持修改元素后 O(log n) 重新得到答案。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 没证明就用贪心 | `[1, 3, 4]` 凑 6 得 3 枚 | 先找小反例，或用暴力 / DP 对拍 |
| 比较器写 `x[1] - y[1]` | −20 亿减 20 亿溢出成正数，顺序颠倒 | `Integer.compare` 或 `Comparator.comparingInt` |
| 射气球沿用 `start >= pos` | `[1,2] [2,3]` 会多射一箭 | 闭区间相接算命中，用 `start > pos` |
| 快速幂直接 `n = -n` | n = −2³¹ 时取反还是它自己 | 先转成 `long` |
| Kadane 的 `best` 初值取 0 | `[-3, -1, -2]` 返回 0，正确是 −1 | 初值取 `a[0]` |

## 自测题

> [!QUESTION] 交换论证里，为什么要选右端点最小，而不是左端点最小？
> 替换成立靠的是 `g.end ≤ x.end`，这样后面的区间才不受影响。左端点小不能保证早结束，`[0,10]` 起得最早，却挡住了 `[1,2]` 和 `[3,4]`。

> [!QUESTION] 面值 `[1, 3, 4]` 时，贪心从哪个金额开始出错？
> 6。金额 0～5 上贪心与 DP 结果都相同，6 是第一个反例（3 枚对 2 枚）。只试几个小数据就下结论很容易漏掉。

> [!QUESTION] 会议室问题里，堆顶的会议室还没空，为什么不用看其他会议室？
> 堆顶是最早结束的一间，它都没空，其他的结束得更晚，也不会空，只能新开一间。

> [!QUESTION] 分治里如果合并要 O(n²)，仍然拆成两半，总复杂度是多少？
> O(n²)。各层合并代价依次是 n²、n²/2、n²/4…，总和不超过 2n²，由最顶层主导。

> [!QUESTION] 算 x 的 1000 次方要多少次乘法？
> 1000 的二进制是 1111101000，共 10 位、6 个 1，按上面的循环是 10 + 6 = 16 次。
