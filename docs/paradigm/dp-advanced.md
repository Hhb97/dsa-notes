---
level: 深入
tags: [背包, 区间 DP, 状态压缩, TSP, 状态机]
summary: 讲清背包为什么一个倒序一个正序、组合与排列为什么只差循环顺序，再推演区间 DP、状态压缩与股票状态机。
---

# 动态规划进阶：背包、区间与状态压缩

> [!ABSTRACT] 一句话版本
> - 一维背包的遍历方向决定 f[j − w] 是旧值还是新值：**倒序每件用一次，正序可以重复用**。
> - 求方案数时，外层放物品得到组合数，外层放容量得到排列数。
> - 选状态的方法是问自己：做下一步决定时，关于过去**必须知道什么**？区间端点、已访问集合、当前持仓都是这样来的。

## 一、0/1 背包：先写二维

n 件物品，每件最多拿一次，容量 cap，求最大价值。它解决的是「选子集」问题里 2ⁿ 太大的困境：很多不同的选法用掉的容量相同，只需保留其中价值最大的。

- 状态：f[i][j] = 只考虑前 i 件、容量为 j 时的最大价值。
- 转移：不拿第 i 件是 f[i−1][j]；拿就是 f[i−1][j−w] + v。

```java
static int[][] knapsackTable(int[] w, int[] v, int cap) {
    int n = w.length;
    int[][] f = new int[n + 1][cap + 1];
    for (int i = 1; i <= n; i++) {
        for (int j = 0; j <= cap; j++) {
            f[i][j] = f[i - 1][j];                                   // 不拿第 i 件
            if (j >= w[i - 1]) f[i][j] = Math.max(f[i][j], f[i - 1][j - w[i - 1]] + v[i - 1]);
        }
    }
    return f;
}
```

时间 O(n · cap)。它和 cap 的**数值**成正比，不是和输入长度成正比，所以 cap 到 10⁹ 时这个方法用不了。

## 二、压成一维：方向为什么不能反

第 i 行只用到第 i−1 行，可以共用一个数组。更新 f[j] 需要上一行的 f[j−w]，它在 j 的左边：**倒序**时左边还没被这件物品改过，仍是旧值。

```java
static int[] knapsack01(int[] w, int[] v, int cap) {
    int[] f = new int[cap + 1];
    for (int i = 0; i < w.length; i++) {
        for (int j = cap; j >= w[i]; j--) {      // 从大到小：f[j - w] 还是上一行的值
            f[j] = Math.max(f[j], f[j - w[i]] + v[i]);
        }
    }
    return f;
}
```

<figure class="fig">
<svg viewBox="0 0 760 236" class="dg" role="img" aria-label="图 1：一件重 2 价值 3 的物品，倒序遍历得到 3，正序遍历得到 9">
<text class="tb" x="20" y="20">倒序 j = 6 → 2：轮到 f[6] 时，f[4] 还没更新</text>
<rect class="b" x="20" y="44" width="56" height="36"/>
<text class="tb" x="48" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="48" y="96" text-anchor="middle">j=0</text>
<rect class="b" x="76" y="44" width="56" height="36"/>
<text class="tb" x="104" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="104" y="96" text-anchor="middle">j=1</text>
<rect class="b" x="132" y="44" width="56" height="36"/>
<text class="tb" x="160" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="160" y="96" text-anchor="middle">j=2</text>
<rect class="b" x="188" y="44" width="56" height="36"/>
<text class="tb" x="216" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="216" y="96" text-anchor="middle">j=3</text>
<rect class="b3" x="244" y="44" width="56" height="36"/>
<text class="tb" x="272" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="272" y="96" text-anchor="middle">j=4</text>
<rect class="b" x="300" y="44" width="56" height="36"/>
<text class="tb" x="328" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="328" y="96" text-anchor="middle">j=5</text>
<rect class="b2" x="356" y="44" width="56" height="36"/>
<text class="tb" x="384" y="62" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="384" y="96" text-anchor="middle">j=6</text>
<line class="la" x1="272" y1="41" x2="356" y2="41" marker-end="url(#arr-a)"/>
<text class="ts" x="430" y="56">f[6] = max(0, 旧 f[4] + 3) = 0 + 3 = 3</text>
<text class="ta" x="430" y="76">物品用了 1 次</text>
<text class="tb" x="20" y="134">正序 j = 2 → 6：轮到 f[6] 时，f[4] 已经是 6</text>
<rect class="b" x="20" y="158" width="56" height="36"/>
<text class="tb" x="48" y="176" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="48" y="210" text-anchor="middle">j=0</text>
<rect class="b" x="76" y="158" width="56" height="36"/>
<text class="tb" x="104" y="176" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="104" y="210" text-anchor="middle">j=1</text>
<rect class="b" x="132" y="158" width="56" height="36"/>
<text class="tb" x="160" y="176" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="160" y="210" text-anchor="middle">j=2</text>
<rect class="b" x="188" y="158" width="56" height="36"/>
<text class="tb" x="216" y="176" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="216" y="210" text-anchor="middle">j=3</text>
<rect class="b3" x="244" y="158" width="56" height="36"/>
<text class="tb" x="272" y="176" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="ts" x="272" y="210" text-anchor="middle">j=4</text>
<rect class="b" x="300" y="158" width="56" height="36"/>
<text class="tb" x="328" y="176" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="ts" x="328" y="210" text-anchor="middle">j=5</text>
<rect class="b4" x="356" y="158" width="56" height="36"/>
<text class="tb" x="384" y="176" text-anchor="middle" dominant-baseline="middle">9</text>
<text class="ts" x="384" y="210" text-anchor="middle">j=6</text>
<line class="la" x1="272" y1="155" x2="356" y2="155" marker-end="url(#arr-a)"/>
<text class="ts" x="430" y="170">f[6] = max(0, 新 f[4] + 3) = 6 + 3 = 9</text>
<text class="ta" x="430" y="190">物品用了 3 次</text>
</svg>
<figcaption>图 1：只有一件物品（重 2，价值 3），容量 6。箭头指向正在更新的 f[6]，来源都是 f[4]，差别在于 f[4] 此刻是旧值还是新值</figcaption>
</figure>

正序时 f[4] 已经包含这件物品，再加一次就等于重复拿。对 0/1 背包这是 bug，对**完全背包**（每种不限量）正好是想要的转移：f[i][j] = max(f[i−1][j], **f[i]**[j−w] + v)。

```java
static int[] knapsackUnbounded(int[] w, int[] v, int cap) {
    int[] f = new int[cap + 1];
    for (int i = 0; i < w.length; i++) {
        for (int j = w[i]; j <= cap; j++) {      // 从小到大：f[j - w] 已经可能含有第 i 种
            f[j] = Math.max(f[j], f[j - w[i]] + v[i]);
        }
    }
    return f;
}
```

**分割等和子集**是 0/1 背包的判定版：能不能选出一些数，和为总和的一半？

```java
static boolean canPartition(int[] a) {
    int sum = Arrays.stream(a).sum();
    if (sum % 2 != 0) return false;
    int half = sum / 2;
    boolean[] f = new boolean[half + 1];
    f[0] = true;                                 // 什么都不选，和为 0
    for (int v : a) {
        for (int j = half; j >= v; j--) f[j] |= f[j - v];
    }
    return f[half];
}
```

`[1, 5, 11, 5]` 的一半是 11，可以。`[1, 5]` 的一半是 3，不可以；但如果写成正序，1 会被用三次凑出 3，错误地返回 true。

## 三、计数：循环顺序决定组合还是排列

硬币 `[1, 2]` 凑 4，两段代码只差内外层：

```java
static int[] countCombinations(int[] coins, int amount) {
    int[] f = new int[amount + 1];
    f[0] = 1;
    for (int c : coins) {                        // 外层硬币
        for (int x = c; x <= amount; x++) f[x] += f[x - c];
    }
    return f;
}

static int[] countPermutations(int[] coins, int amount) {
    int[] f = new int[amount + 1];
    f[0] = 1;
    for (int x = 1; x <= amount; x++) {          // 外层金额
        for (int c : coins) if (c <= x) f[x] += f[x - c];
    }
    return f;
}
```

| x | 0 | 1 | 2 | 3 | 4 |
| --- | --- | --- | --- | --- | --- |
| 外层硬币，处理完 1 | 1 | 1 | 1 | 1 | 1 |
| 外层硬币，处理完 2 | 1 | 1 | 2 | 2 | **3** |
| 外层金额 | 1 | 1 | 2 | 3 | **5** |

外层是硬币时，处理 2 之后再也不会用 1，每个方案里硬币只能按 1、2 的次序出现，所以 1+1+2 只算一次，共 3 种：1111、112、22。外层是金额时，每个 x 都重新枚举「最后一枚是谁」，112、121、211 各算一次，共 5 种，就是[爬楼梯](#/paradigm/dp-basics)。

求最少枚数时，两种顺序都对，因为 min 不怕重复比较；**只有计数才在乎重复**。

## 四、区间 DP：合并石子

n 堆石子排成一行，每次合并**相邻**两堆，代价是两堆之和，求最小总代价。

每次挑和最小的相邻两堆是错的：`[6, 4, 4, 6]` 先并 4+4，总代价 8 + 14 + 20 = 42；最优是两边各并一次，10 + 10 + 20 = 40。

倒过来想**最后一次合并**：它一定把区间 [i, j] 分成左右两段，代价是整段之和。于是 f[i][j] = min(f[i][k] + f[k+1][j]) + sum(i, j)。

```java
static int[][] stoneTable(int[] a) {
    int n = a.length;
    int[] pre = new int[n + 1];
    for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
    int[][] f = new int[n][n];                   // f[i][i] = 0：一堆不用合并
    for (int len = 2; len <= n; len++) {         // 按区间长度从短到长
        for (int i = 0; i + len - 1 < n; i++) {
            int j = i + len - 1;
            f[i][j] = Integer.MAX_VALUE;
            for (int k = i; k < j; k++) {        // 最后一次合并：[i..k] 与 [k+1..j]
                f[i][j] = Math.min(f[i][j], f[i][k] + f[k + 1][j] + pre[j + 1] - pre[i]);
            }
        }
    }
    return f;
}
```

顺序必须**按长度从短到长**。如果直接写 i、j 双层正序，算 f[0][3] 时要用的 f[1][3] 还没填。

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 2：石子 4 1 3 2 的区间 DP 表，沿对角线填写，右上角 20 是答案，对应先合并 1 和 3">
<text class="ts" x="100" y="30" text-anchor="middle">j=0</text>
<text class="ts" x="170" y="30" text-anchor="middle">j=1</text>
<text class="ts" x="240" y="30" text-anchor="middle">j=2</text>
<text class="ts" x="310" y="30" text-anchor="middle">j=3</text>
<text class="ts" x="56" y="66" text-anchor="end">i=0</text>
<rect class="b" x="65" y="40" width="70" height="46"/>
<text class="tb" x="100" y="63" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b1" x="135" y="40" width="70" height="46"/>
<text class="tb" x="170" y="63" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b3" x="205" y="40" width="70" height="46"/>
<text class="tb" x="240" y="63" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b2" x="275" y="40" width="70" height="46"/>
<text class="tb" x="310" y="63" text-anchor="middle" dominant-baseline="middle">20</text>
<text class="ts" x="56" y="112" text-anchor="end">i=1</text>
<rect class="b" x="135" y="86" width="70" height="46"/>
<text class="tb" x="170" y="109" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b1" x="205" y="86" width="70" height="46"/>
<text class="tb" x="240" y="109" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b3" x="275" y="86" width="70" height="46"/>
<text class="tb" x="310" y="109" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="ts" x="56" y="158" text-anchor="end">i=2</text>
<rect class="b" x="205" y="132" width="70" height="46"/>
<text class="tb" x="240" y="155" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b1" x="275" y="132" width="70" height="46"/>
<text class="tb" x="310" y="155" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="ts" x="56" y="204" text-anchor="end">i=3</text>
<rect class="b" x="275" y="178" width="70" height="46"/>
<text class="tb" x="310" y="201" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="200" y="250" text-anchor="middle">长度 1 → 2 → 3 → 4</text>
<rect class="b" x="410" y="196" width="56" height="34"/>
<text class="tb" x="438" y="213" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="494" y="196" width="56" height="34"/>
<text class="tb" x="522" y="213" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="578" y="196" width="56" height="34"/>
<text class="tb" x="606" y="213" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="662" y="196" width="56" height="34"/>
<text class="tb" x="690" y="213" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="438" y1="196" x2="480" y2="152"/>
<line class="l" x1="522" y1="196" x2="480" y2="152"/>
<line class="l" x1="606" y1="196" x2="648" y2="152"/>
<line class="l" x1="690" y1="196" x2="648" y2="152"/>
<line class="l" x1="480" y1="118" x2="564" y2="74"/>
<line class="l" x1="648" y1="118" x2="564" y2="74"/>
<rect class="b1" x="440" y="118" width="80" height="34"/>
<text class="tb" x="480" y="135" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="608" y="118" width="80" height="34"/>
<text class="tb" x="648" y="135" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="514" y="40" width="100" height="34"/>
<text class="tb" x="564" y="57" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="ts" x="428" y="140" text-anchor="end">代价 5</text>
<text class="ts" x="700" y="140">代价 5</text>
<text class="ts" x="626" y="62">代价 10</text>
<text class="ts" x="564" y="252" text-anchor="middle">原始石子</text>
</svg>
<figcaption>图 2：左：f[i][j] 按长度沿对角线填，颜色越靠右上长度越大。右：取到 20 的一种合并顺序，三次代价相加 5 + 5 + 10 = 20</figcaption>
</figure>

状态 O(n²) 个，每个枚举 O(n) 个分割点，时间 O(n³)，n 在几百以内可行。矩阵链乘是同一个模板，只是合并代价换成三个维度的乘积。

## 五、状态压缩：把集合放进一个整数

旅行商问题（TSP）：从城市 0 出发，每个城市恰好去一次，再回到 0，求最短路程。决定下一站时需要知道「去过哪些」和「现在在哪」，但**不需要知道去的顺序**。用整数的第 i 位表示城市 i 是否去过，状态就是 f[mask][i]。

```java
static int[][] tspTable(int[][] d) {
    int n = d.length;
    int[][] f = new int[1 << n][n];
    for (int[] row : f) Arrays.fill(row, INF);
    f[1][0] = 0;
    for (int mask = 1; mask < 1 << n; mask++) {
        for (int i = 0; i < n; i++) {
            if (f[mask][i] == INF) continue;     // 不可达的状态
            for (int j = 0; j < n; j++) {
                if ((mask >> j & 1) == 1) continue;                  // j 已经走过
                int next = mask | 1 << j;
                f[next][j] = Math.min(f[next][j], f[mask][i] + d[i][j]);
            }
        }
    }
    return f;
}
```

加入新城市后 mask 只会变大，所以按 mask 从小到大就是合法顺序。四个城市的距离：0-1 为 10，0-2 为 15，0-3 为 20，1-2 为 35，1-3 为 25，2-3 为 30。

| 去过的城市 | 停在 1 | 停在 2 | 停在 3 |
| --- | --- | --- | --- |
| {0,1} / {0,2} / {0,3} | 10 | 15 | 20 |
| {0,1,2} | 15+35 = 50 | 10+35 = 45 | — |
| {0,1,3} | 20+25 = 45 | — | 10+25 = 35 |
| {0,2,3} | — | 20+30 = 50 | 15+30 = 45 |
| {0,1,2,3} | min(50+35, 45+25) = 70 | min(45+35, 35+30) = 65 | min(50+25, 45+30) = 75 |
| 回到 0 | 70+10 = **80** | 65+15 = **80** | 75+20 = 95 |

最短 80。时间 O(2ⁿ · n²)，空间 O(2ⁿ · n)：n = 20 时约 4.2 × 10⁸ 次操作，而枚举排列是 19! ≈ 1.2 × 10¹⁷。

## 例子：背包表格逐行填

重量 `[1, 3, 4, 5]`，价值 `[1, 4, 5, 7]`，容量 7：

| 考虑到第几件 | j=0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 0 件 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 1（重 1 值 1） | 0 | 1 | 1 | 1 | 1 | 1 | 1 | 1 |
| 2（重 3 值 4） | 0 | 1 | 1 | 4 | 5 | 5 | 5 | 5 |
| 3（重 4 值 5） | 0 | 1 | 1 | 4 | 5 | 6 | 6 | **9** |
| 4（重 5 值 7） | 0 | 1 | 1 | 4 | 5 | 7 | 8 | **9** |

- 第 3 行 j = 7：不拿是 5；拿是第 2 行 j = 3 的 4 加 5，得 9。
- 第 4 行 j = 7：不拿是 9；拿是第 3 行 j = 2 的 1 加 7，得 8。所以不拿。

还原时从右下角往上比：第 4 行与第 3 行相等，没拿第 4 件；第 3 行 9 ≠ 第 2 行 5，拿了第 3 件，j 变成 3；第 2 行 4 ≠ 第 1 行 1，拿了第 2 件。答案是第 2、3 件，重 7，值 9。

## 深化：状态不够用时，加一维「我现在是什么情况」

股票买卖，不限次数，但**卖出后第二天不能买**。只用「前 i 天的最大利润」当状态，做不了决定：今天能不能买，取决于手里有没有股票、昨天是否刚卖。把这几种情况列成状态：

- hold：手里有股票；sold：今天刚卖；rest：没有股票，且今天没卖（明天可以买）。

```java
static int[][] stockTable(int[] p) {
    int[][] f = new int[p.length][3];
    f[0][0] = -p[0];
    for (int i = 1; i < p.length; i++) {
        f[i][0] = Math.max(f[i - 1][0], f[i - 1][2] - p[i]);   // 继续持有 / 从「可买」买入
        f[i][1] = f[i - 1][0] + p[i];                          // 今天卖出
        f[i][2] = Math.max(f[i - 1][2], f[i - 1][1]);          // 继续空仓 / 冷冻期结束
    }
    return f;
}
```

<figure class="fig">
<svg viewBox="0 0 760 250" class="dg" role="img" aria-label="图 3：价格 1 2 3 0 2 的三状态逐日取值，最优路径是第 0 天买、第 1 天卖、第 3 天买、第 4 天卖，利润 3">
<line class="ld" x1="180" y1="72" x2="248" y2="72" marker-end="url(#arr)"/>
<line class="ld" x1="180" y1="204" x2="248" y2="72" marker-end="url(#arr)"/>
<line class="la" x1="180" y1="72" x2="248" y2="138" marker-end="url(#arr-a)"/>
<line class="ld" x1="180" y1="204" x2="248" y2="204" marker-end="url(#arr)"/>
<line class="ld" x1="180" y1="138" x2="248" y2="204" marker-end="url(#arr)"/>
<line class="ld" x1="310" y1="72" x2="378" y2="72" marker-end="url(#arr)"/>
<line class="ld" x1="310" y1="204" x2="378" y2="72" marker-end="url(#arr)"/>
<line class="ld" x1="310" y1="72" x2="378" y2="138" marker-end="url(#arr)"/>
<line class="ld" x1="310" y1="204" x2="378" y2="204" marker-end="url(#arr)"/>
<line class="la" x1="310" y1="138" x2="378" y2="204" marker-end="url(#arr-a)"/>
<line class="ld" x1="440" y1="72" x2="508" y2="72" marker-end="url(#arr)"/>
<line class="la" x1="440" y1="204" x2="508" y2="72" marker-end="url(#arr-a)"/>
<line class="ld" x1="440" y1="72" x2="508" y2="138" marker-end="url(#arr)"/>
<line class="ld" x1="440" y1="204" x2="508" y2="204" marker-end="url(#arr)"/>
<line class="ld" x1="440" y1="138" x2="508" y2="204" marker-end="url(#arr)"/>
<line class="ld" x1="570" y1="72" x2="638" y2="72" marker-end="url(#arr)"/>
<line class="ld" x1="570" y1="204" x2="638" y2="72" marker-end="url(#arr)"/>
<line class="la" x1="570" y1="72" x2="638" y2="138" marker-end="url(#arr-a)"/>
<line class="ld" x1="570" y1="204" x2="638" y2="204" marker-end="url(#arr)"/>
<line class="ld" x1="570" y1="138" x2="638" y2="204" marker-end="url(#arr)"/>
<text class="ts" x="150" y="30" text-anchor="middle">第 0 天，价 1</text>
<rect class="b2" x="120" y="54" width="60" height="36"/>
<text class="tb" x="150" y="72" text-anchor="middle" dominant-baseline="middle">−1</text>
<rect class="b" x="120" y="120" width="60" height="36"/>
<text class="tb" x="150" y="138" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="120" y="186" width="60" height="36"/>
<text class="tb" x="150" y="204" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="280" y="30" text-anchor="middle">第 1 天，价 2</text>
<rect class="b" x="250" y="54" width="60" height="36"/>
<text class="tb" x="280" y="72" text-anchor="middle" dominant-baseline="middle">−1</text>
<rect class="b2" x="250" y="120" width="60" height="36"/>
<text class="tb" x="280" y="138" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="250" y="186" width="60" height="36"/>
<text class="tb" x="280" y="204" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="410" y="30" text-anchor="middle">第 2 天，价 3</text>
<rect class="b" x="380" y="54" width="60" height="36"/>
<text class="tb" x="410" y="72" text-anchor="middle" dominant-baseline="middle">−1</text>
<rect class="b" x="380" y="120" width="60" height="36"/>
<text class="tb" x="410" y="138" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="380" y="186" width="60" height="36"/>
<text class="tb" x="410" y="204" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="540" y="30" text-anchor="middle">第 3 天，价 0</text>
<rect class="b2" x="510" y="54" width="60" height="36"/>
<text class="tb" x="540" y="72" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="510" y="120" width="60" height="36"/>
<text class="tb" x="540" y="138" text-anchor="middle" dominant-baseline="middle">−1</text>
<rect class="b" x="510" y="186" width="60" height="36"/>
<text class="tb" x="540" y="204" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ts" x="670" y="30" text-anchor="middle">第 4 天，价 2</text>
<rect class="b" x="640" y="54" width="60" height="36"/>
<text class="tb" x="670" y="72" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="640" y="120" width="60" height="36"/>
<text class="tb" x="670" y="138" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="640" y="186" width="60" height="36"/>
<text class="tb" x="670" y="204" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="12" y="77">hold 持有</text>
<text class="tb" x="12" y="143">sold 当天卖</text>
<text class="tb" x="12" y="209">rest 可买</text>
</svg>
<figcaption>图 3：三个状态逐日的最大收益。虚线是全部允许的转移，紫色箭头是最优路径：0 买、1 卖、2 冷冻、3 买、4 卖</figcaption>
</figure>

答案是最后一天 sold 与 rest 的较大值 3。不取 hold，因为手里还压着股票。

树形 DP 是同样的思路：在[二叉树](#/tree/binary-tree)上做「不能偷相邻节点」，每个节点返回「偷我」和「不偷我」两个值，父节点据此决定，后序遍历一遍即可，O(n)。

| 题目特征 | 决定下一步要知道的信息 | 状态 |
| --- | --- | --- |
| 一排元素，只看相邻 | 处理到哪 | f[i] |
| 两个序列比较 | 各处理到哪 | f[i][j] |
| 有容量、预算限制 | 还剩多少 | f[i][j]，j 为容量 |
| 合并、括号、回文 | 哪一段 | f[l][r]，按长度填 |
| n ≤ 20，每个用一次 | 用过哪些、停在哪 | f[mask][i] |
| 有持有、冷却等规则 | 当前处于哪种情况 | f[i][状态] |

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 0/1 背包正序遍历容量 | 一件重 2 值 3 的物品在容量 6 得到 9，应为 3 | 倒序 |
| 求组合数却把金额放外层 | `[1, 2]` 凑 4 得 5，应为 3 | 外层硬币，内层金额 |
| 计数时 f[0] 忘了置 1 | 结果全是 0 | 「什么都不选」是 1 种方案 |
| 要求「恰好装满」仍把 f 全填 0 | 把没装满的方案也算进来 | f[0] = 0，其余为负无穷 |
| `mask & 1 << i == 0` | `==` 优先级高于 `&`，Java 中编译不过 | 写 `(mask >> i & 1) == 0` |

## 自测题

> [!QUESTION] 用二维数组写 0/1 背包，容量必须倒序吗？
> 不必。二维时读的是 f[i−1][…]，与本行的更新互不影响，正序倒序都对。倒序只是一维压缩后保护旧值的手段。

> [!QUESTION] 200 个数，每个不超过 100，能否分成和相等的两半？要多少次操作？
> 总和最多 20 000，一半是 10 000，200 × 10 000 = 2 × 10⁶ 次，毫秒级。枚举子集是 2²⁰⁰，不可能。

> [!QUESTION] 石子 `[4, 1, 3, 2]` 的 f[0][3] = 20 是怎么得到的？
> 总和 10。k = 0：0 + 10 + 10 = 20；k = 1：5 + 5 + 10 = 20；k = 2：12 + 0 + 10 = 22。取最小为 20。

> [!QUESTION] TSP 的状态为什么只记集合、不记顺序？
> 已经走完的路程是一个固定的数，后面怎么走只受「哪些去过」和「现在在哪」影响。去过 {0,1,2} 且停在 2 的走法里，只保留最短的就够，阶乘级的顺序因此压成 2ⁿ · n 个状态。

> [!QUESTION] 股票表里第 3 天的 hold 为什么是 1？
> 第 2 天 rest 是 1（第 0 天 1 元买、第 1 天 2 元卖），第 3 天价格 0，1 − 0 = 1，优于继续持有的 −1。
