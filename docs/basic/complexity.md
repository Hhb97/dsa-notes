---
level: 基础
tags: [大 O, Master 定理, 均摊分析, 空间复杂度, 数据规模]
summary: 学会数循环、解递归式、算均摊成本，并能从题目给的 n 反推出该用什么复杂度的算法，每个结论都有实际计数佐证。
---

# 复杂度分析：大 O、均摊与数据规模反推

> [!ABSTRACT] 一句话版本
> - 大 O 描述的是「n 变大时，操作次数按什么速度增长」，不是具体耗时。
> - 循环别数层数，要数**最内层一共执行了多少次**：两层循环可能是 O(n²)、O(n log n)，也可能是 O(n)。
> - 拿到题先看 n：10⁵ 基本排除 O(n²)，20 左右则提示可以枚举子集。

## 一、大 O 在说什么

同一段代码在不同机器上耗时不同，但「数据翻 10 倍，操作次数翻几倍」是稳定的。大 O 只保留这个信息：**去掉常数和低阶项**。例如两两配对的循环执行 n(n−1)/2 次，n = 1000 时是 499 500 次，记作 O(n²)。

严格的定义是：存在常数 c 和 n₀，使得 n ≥ n₀ 时 T(n) ≤ c·f(n)，就写 T(n) = O(f(n))。所以大 O 是**上界**，说归并排序是 O(n²) 在数学上没错，只是没有用处。日常说的「复杂度是多少」，指的是最紧的那个界，记作 Θ。

常见复杂度在具体 n 下差多少：

| 复杂度 | n = 1000 | n = 1 000 000 | 典型来源 |
| --- | --- | --- | --- |
| O(log n) | 约 10 | 约 20 | 每步折半 |
| O(n) | 1000 | 10⁶ | 每个元素看常数次 |
| O(n log n) | 约 10⁴ | 约 2×10⁷ | 归并、堆排序 |
| O(n²) | 10⁶ | 10¹² | 枚举所有数对 |
| O(2ⁿ) | 约 1.07×10³⁰¹ | 无意义 | 枚举所有子集 |

## 二、数循环：看总次数，不看层数

**折半循环是 O(log n)**。n = 1000 时 i 依次为 1000、500、250、125、62、31、15、7、3、1，共 10 次；n = 10⁹ 也只有 30 次。

```java
static int halving(int n) {
    int count = 0;
    for (int i = n; i > 0; i /= 2) count++;
    return count;
}
```

**步长为 i 的内层循环是 O(n log n)**。总次数为 n/1 + n/2 + n/3 + … + n/n，提出 n 之后是调和级数 1 + 1/2 + … + 1/n ≈ ln n。筛质数、枚举倍数都是这个形状。

```java
static long harmonic(int n) {
    long count = 0;
    for (int i = 1; i <= n; i++)
        for (int j = i; j <= n; j += i) count++;
    return count;
}
```

<figure class="fig">
<svg viewBox="0 0 760 300" class="dg" role="img" aria-label="图 1：n 等于 12 时外层 i 从 1 到 12，内层访问 i 的倍数，每行格子数为 12 6 4 3 2 2 1 1 1 1 1 1">
<text class="tm" x="116" y="18" text-anchor="middle">1</text>
<text class="tm" x="150" y="18" text-anchor="middle">2</text>
<text class="tm" x="184" y="18" text-anchor="middle">3</text>
<text class="tm" x="218" y="18" text-anchor="middle">4</text>
<text class="tm" x="252" y="18" text-anchor="middle">5</text>
<text class="tm" x="286" y="18" text-anchor="middle">6</text>
<text class="tm" x="320" y="18" text-anchor="middle">7</text>
<text class="tm" x="354" y="18" text-anchor="middle">8</text>
<text class="tm" x="388" y="18" text-anchor="middle">9</text>
<text class="tm" x="422" y="18" text-anchor="middle">10</text>
<text class="tm" x="456" y="18" text-anchor="middle">11</text>
<text class="tm" x="490" y="18" text-anchor="middle">12</text>
<text class="ts" x="20" y="18">i ＼ j</text>
<text class="tm" x="60" y="36" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="101" y="26" width="30" height="17"/>
<rect class="b1" x="135" y="26" width="30" height="17"/>
<rect class="b1" x="169" y="26" width="30" height="17"/>
<rect class="b1" x="203" y="26" width="30" height="17"/>
<rect class="b1" x="237" y="26" width="30" height="17"/>
<rect class="b1" x="271" y="26" width="30" height="17"/>
<rect class="b1" x="305" y="26" width="30" height="17"/>
<rect class="b1" x="339" y="26" width="30" height="17"/>
<rect class="b1" x="373" y="26" width="30" height="17"/>
<rect class="b1" x="407" y="26" width="30" height="17"/>
<rect class="b1" x="441" y="26" width="30" height="17"/>
<rect class="b1" x="475" y="26" width="30" height="17"/>
<text class="ts" x="530" y="36" dominant-baseline="middle">⌊12/1⌋ = 12</text>
<text class="tm" x="60" y="57" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="135" y="47" width="30" height="17"/>
<rect class="b1" x="203" y="47" width="30" height="17"/>
<rect class="b1" x="271" y="47" width="30" height="17"/>
<rect class="b1" x="339" y="47" width="30" height="17"/>
<rect class="b1" x="407" y="47" width="30" height="17"/>
<rect class="b1" x="475" y="47" width="30" height="17"/>
<text class="ts" x="530" y="57" dominant-baseline="middle">⌊12/2⌋ = 6</text>
<text class="tm" x="60" y="78" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="169" y="68" width="30" height="17"/>
<rect class="b1" x="271" y="68" width="30" height="17"/>
<rect class="b1" x="373" y="68" width="30" height="17"/>
<rect class="b1" x="475" y="68" width="30" height="17"/>
<text class="ts" x="530" y="78" dominant-baseline="middle">⌊12/3⌋ = 4</text>
<text class="tm" x="60" y="99" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b1" x="203" y="89" width="30" height="17"/>
<rect class="b1" x="339" y="89" width="30" height="17"/>
<rect class="b1" x="475" y="89" width="30" height="17"/>
<text class="ts" x="530" y="99" dominant-baseline="middle">⌊12/4⌋ = 3</text>
<text class="tm" x="60" y="120" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="237" y="110" width="30" height="17"/>
<rect class="b1" x="407" y="110" width="30" height="17"/>
<text class="ts" x="530" y="120" dominant-baseline="middle">⌊12/5⌋ = 2</text>
<text class="tm" x="60" y="141" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b1" x="271" y="131" width="30" height="17"/>
<rect class="b1" x="475" y="131" width="30" height="17"/>
<text class="ts" x="530" y="141" dominant-baseline="middle">⌊12/6⌋ = 2</text>
<text class="tm" x="60" y="162" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b1" x="305" y="152" width="30" height="17"/>
<text class="ts" x="530" y="162" dominant-baseline="middle">⌊12/7⌋ = 1</text>
<text class="tm" x="60" y="183" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b1" x="339" y="173" width="30" height="17"/>
<text class="ts" x="530" y="183" dominant-baseline="middle">⌊12/8⌋ = 1</text>
<text class="tm" x="60" y="204" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b1" x="373" y="194" width="30" height="17"/>
<text class="ts" x="530" y="204" dominant-baseline="middle">⌊12/9⌋ = 1</text>
<text class="tm" x="60" y="225" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b1" x="407" y="215" width="30" height="17"/>
<text class="ts" x="530" y="225" dominant-baseline="middle">⌊12/10⌋ = 1</text>
<text class="tm" x="60" y="246" text-anchor="middle" dominant-baseline="middle">11</text>
<rect class="b1" x="441" y="236" width="30" height="17"/>
<text class="ts" x="530" y="246" dominant-baseline="middle">⌊12/11⌋ = 1</text>
<text class="tm" x="60" y="267" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b1" x="475" y="257" width="30" height="17"/>
<text class="ts" x="530" y="267" dominant-baseline="middle">⌊12/12⌋ = 1</text>
<text class="ta" x="670" y="150" text-anchor="middle">合计 35 次</text>
<text class="ts" x="300" y="294" text-anchor="middle">固定步长为 1 的内层循环会点亮全部 144 格</text>
</svg>
<figcaption>图 1：n = 12 时 j 实际访问的位置。整个方阵有 144 格，只点亮了 35 格，越往下越稀</figcaption>
</figure>

n = 10⁶ 时实际执行 13 970 034 次，约为 14n，而不是 n² 的 10¹² 次。

**外层翻倍、内层跑 i 次是 O(n)**。外层只有 log n 轮，很容易误判成 O(n log n)，但各轮次数是 1 + 2 + 4 + … ，等比数列的和由最后一项决定：n = 1000 时共 1023 次，不超过 2n。

**滑动窗口嵌了 while，仍然是 O(n)**。

```java
for (int right = 0; right < a.length; right++) {
    sum += a[right];
    while (sum > limit) {
        sum -= a[left++];
        leftMoves++;
    }
    best = Math.max(best, right - left + 1);
}
```

某一轮的 while 可能跑很多次，但 `left` 只增不减，整个过程最多加 n 次。取 `[2, 1, 3, 4, 1, 1, 5, 2]`、limit = 7，各轮 while 次数是 0、0、0、2、1、0、1、2，总共 6 次，没有超过 n = 8。判断方法：**找到只往一个方向走的变量，数它总共能走多远**。

## 三、递归：Master 定理

形如 `T(n) = a·T(n/b) + O(n^d)` 的递归，表示分成 a 个规模为 n/b 的子问题，分解与合并花 n^d。比较 d 和 log_b(a)，看成本集中在哪一层：

- **d < log_b(a)**：叶子最多，成本在底层，结果 O(n^(log_b a))；
- **d = log_b(a)**：每层成本相同，乘上层数，结果 O(n^d · log n)；
- **d > log_b(a)**：根最重，成本在顶层，结果 O(n^d)。

<figure class="fig">
<svg viewBox="0 0 760 236" class="dg" role="img" aria-label="图 2：T(8) 的递归树，四层分别是一个 8、两个 4、四个 2、八个 1，每层合计 8">
<rect class="b1" x="240" y="20" width="80" height="30"/>
<text class="tb" x="280" y="35" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="ts" x="580" y="35" dominant-baseline="middle">1 × 8 = 8</text>
<line class="l" x1="280" y1="50" x2="150" y2="74"/>
<rect class="b1" x="120" y="74" width="60" height="30"/>
<text class="tb" x="150" y="89" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="l" x1="280" y1="50" x2="410" y2="74"/>
<rect class="b1" x="380" y="74" width="60" height="30"/>
<text class="tb" x="410" y="89" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="ts" x="580" y="89" dominant-baseline="middle">2 × 4 = 8</text>
<line class="l" x1="150" y1="104" x2="85" y2="128"/>
<rect class="b1" x="63" y="128" width="44" height="30"/>
<text class="tb" x="85" y="143" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="150" y1="104" x2="215" y2="128"/>
<rect class="b1" x="193" y="128" width="44" height="30"/>
<text class="tb" x="215" y="143" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="410" y1="104" x2="345" y2="128"/>
<rect class="b1" x="323" y="128" width="44" height="30"/>
<text class="tb" x="345" y="143" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="410" y1="104" x2="475" y2="128"/>
<rect class="b1" x="453" y="128" width="44" height="30"/>
<text class="tb" x="475" y="143" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ts" x="580" y="143" dominant-baseline="middle">4 × 2 = 8</text>
<line class="l" x1="85" y1="158" x2="52.5" y2="182"/>
<rect class="b2" x="35.5" y="182" width="34" height="30"/>
<text class="tb" x="52.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="85" y1="158" x2="117.5" y2="182"/>
<rect class="b2" x="100.5" y="182" width="34" height="30"/>
<text class="tb" x="117.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="215" y1="158" x2="182.5" y2="182"/>
<rect class="b2" x="165.5" y="182" width="34" height="30"/>
<text class="tb" x="182.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="215" y1="158" x2="247.5" y2="182"/>
<rect class="b2" x="230.5" y="182" width="34" height="30"/>
<text class="tb" x="247.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="345" y1="158" x2="312.5" y2="182"/>
<rect class="b2" x="295.5" y="182" width="34" height="30"/>
<text class="tb" x="312.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="345" y1="158" x2="377.5" y2="182"/>
<rect class="b2" x="360.5" y="182" width="34" height="30"/>
<text class="tb" x="377.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="475" y1="158" x2="442.5" y2="182"/>
<rect class="b2" x="425.5" y="182" width="34" height="30"/>
<text class="tb" x="442.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="475" y1="158" x2="507.5" y2="182"/>
<rect class="b2" x="490.5" y="182" width="34" height="30"/>
<text class="tb" x="507.5" y="197" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="580" y="197" dominant-baseline="middle">8 × 1 = 8（叶子）</text>
<text class="ta" x="580" y="228">合计 32</text>
</svg>
<figcaption>图 2：T(n) = 2T(n/2) + n 在 n = 8 时的展开：每层合计都是 8，共 log₂8 + 1 = 4 层，总计 32</figcaption>
</figure>

图中 a = 2、b = 2、d = 1，属于「每层相同」：每层 n，共 log₂n + 1 层。下表取 T(1) = 1、n = 1024，次数是程序按递归式算出来的：

| 递归式 | 例子 | log_b(a) 与 d | 结果 | T(1024) |
| --- | --- | --- | --- | --- |
| T(n/2) + 1 | 二分查找 | 0 = 0 | O(log n) | 11 |
| 2T(n/2) + 1 | 遍历平衡二叉树 | 1 > 0 | O(n) | 2047 |
| T(n/2) + n | 每次恰好减半的快速选择 | 0 < 1 | O(n) | 2047 |
| 2T(n/2) + n | 归并排序 | 1 = 1 | O(n log n) | 11 264 |
| 3T(n/2) + n | Karatsuba 大数乘法 | 1.585 > 1 | O(n^1.585) | 175 099 |
| 4T(n/2) + n | 朴素分治乘法 | 2 > 1 | O(n²) | 2 096 128 |

Master 定理要求子问题**按比例缩小**。遇到 `T(n) = T(n−1) + n`（快排最坏情况）直接展开：n + (n−1) + … + 1，得 O(n²)；`T(n) = 2T(n−1) + 1`（汉诺塔）每减 1 就翻一倍，得 O(2ⁿ)，见[递归](#/basic/recursion)。

## 四、最好、平均、最坏

三者说的是**同样大小的不同输入**。以「总拿第一个元素当基准」的快排为例，n = 1000 时实测比较次数：

| 输入 | 比较次数 | 原因 |
| --- | --- | --- |
| 已经有序 | 499 500 | 每次只切掉基准自己，共 n(n−1)/2 |
| 随机排列（1000 次取平均） | 约 11 000 | 切分大致均匀，理论值约 1.39·n·log₂n，再减去低阶项 |

差了约 45 倍，这就是工程实现要随机选基准或三数取中的原因，见[归并与快排](#/sort/merge-quick)。

顺序查找最好 1 次、最坏 n 次；目标等概率出现在每个位置时，平均 (n+1)/2 次，仍是 O(n)。面试时不特别说明，就报**平均和最坏**，最好情况通常没有参考价值。

## 五、空间复杂度别漏了调用栈

空间复杂度通常指**额外**空间，不含输入本身。递归没有显式申请数组，但每一层都占一个栈帧，**最大深度**就是空间开销。对 1024 个元素求和：

| 写法 | 最大调用深度 | 额外空间 |
| --- | --- | --- |
| 循环 | — | O(1) |
| 一次去掉一个元素的递归 | 1025 | O(n) |
| 一次对半分的递归 | 11 | O(log n) |

第三种写法一共发生 2047 次调用，但空间只看**同时存在**的帧，所以是 O(log n)。归并排序则是临时数组 O(n) 加调用栈 O(log n)，合计 O(n)。

## 六、从 n 反推该用什么算法

经验上按**每秒约 10⁸ 次简单操作**估算，具体数字随语言、常数和机器变化，只用来判断数量级：

| n 的上限 | 可接受的复杂度 | 估算 | 常见做法 |
| --- | --- | --- | --- |
| 20 | O(2ⁿ)、O(n·2ⁿ) | 2²⁰ ≈ 105 万，乘 20 约 2100 万 | [回溯](#/paradigm/backtracking)、[状态压缩 DP](#/paradigm/dp-advanced) |
| 500 | O(n³) | 1.25 亿 | [Floyd](#/graph/shortest-path)、区间 DP |
| 10⁴ | O(n²) | 1 亿，常数要小 | 二维 [DP](#/paradigm/dp-basics)、枚举数对 |
| 10⁵ | O(n log n) | 约 170 万 | 排序、[堆](#/tree/heap)、[二分](#/sort/binary-search) |
| 10⁶ | O(n)、O(n log n) | 10⁶、约 2000 万 | [双指针、前缀和](#/paradigm/two-pointers)、哈希 |
| 10⁹ | O(√n)、O(log n) | 约 3.2 万、30 | 试除判质数、二分答案、快速幂 |

表里的 20 是针对 2ⁿ 的；如果要枚举全排列，10! ≈ 363 万可行，12! ≈ 4.79 亿就很勉强了。另外注意内存：n = 10⁴ 的 `int[n][n]` 要约 400 MB，时间够也可能装不下。

## 例子：动态数组追加 9 个元素

数组满了就换一个两倍大的，把旧元素全搬过去。容量从 1 开始：

<figure class="fig">
<svg viewBox="0 0 760 226" class="dg" role="img" aria-label="图 3：容量从 1 翻倍到 16，追加第 2、3、5、9 个元素时分别搬 1、2、4、8 个">
<text class="ts" x="15" y="31" dominant-baseline="middle">第 1 次，容量 1</text>
<rect class="b2" x="130" y="16" width="30" height="30"/>
<text class="tm" x="145" y="31" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="625" y="31" dominant-baseline="middle">不用搬</text>
<text class="ts" x="15" y="69" dominant-baseline="middle">第 2 次，容量 2</text>
<rect class="b3" x="130" y="54" width="30" height="30"/>
<text class="tm" x="145" y="69" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="160" y="54" width="30" height="30"/>
<text class="tm" x="175" y="69" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ts" x="625" y="69" dominant-baseline="middle">搬 1 个</text>
<text class="ts" x="15" y="107" dominant-baseline="middle">第 3 次，容量 4</text>
<rect class="b3" x="130" y="92" width="30" height="30"/>
<text class="tm" x="145" y="107" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="160" y="92" width="30" height="30"/>
<text class="tm" x="175" y="107" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="190" y="92" width="30" height="30"/>
<text class="tm" x="205" y="107" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="bg" x="220" y="92" width="30" height="30"/>
<text class="ts" x="625" y="107" dominant-baseline="middle">搬 2 个</text>
<text class="ts" x="15" y="145" dominant-baseline="middle">第 5 次，容量 8</text>
<rect class="b3" x="130" y="130" width="30" height="30"/>
<text class="tm" x="145" y="145" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="160" y="130" width="30" height="30"/>
<text class="tm" x="175" y="145" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="190" y="130" width="30" height="30"/>
<text class="tm" x="205" y="145" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b3" x="220" y="130" width="30" height="30"/>
<text class="tm" x="235" y="145" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b2" x="250" y="130" width="30" height="30"/>
<text class="tm" x="265" y="145" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="bg" x="280" y="130" width="90" height="30"/>
<text class="ts" x="625" y="145" dominant-baseline="middle">搬 4 个</text>
<text class="ts" x="15" y="183" dominant-baseline="middle">第 9 次，容量 16</text>
<rect class="b3" x="130" y="168" width="30" height="30"/>
<text class="tm" x="145" y="183" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="160" y="168" width="30" height="30"/>
<text class="tm" x="175" y="183" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="190" y="168" width="30" height="30"/>
<text class="tm" x="205" y="183" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b3" x="220" y="168" width="30" height="30"/>
<text class="tm" x="235" y="183" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b3" x="250" y="168" width="30" height="30"/>
<text class="tm" x="265" y="183" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b3" x="280" y="168" width="30" height="30"/>
<text class="tm" x="295" y="183" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b3" x="310" y="168" width="30" height="30"/>
<text class="tm" x="325" y="183" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="340" y="168" width="30" height="30"/>
<text class="tm" x="355" y="183" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b2" x="370" y="168" width="30" height="30"/>
<text class="tm" x="385" y="183" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="bg" x="400" y="168" width="210" height="30"/>
<text class="ts" x="625" y="183" dominant-baseline="middle">搬 8 个</text>
<text class="ta" x="625" y="216">1+2+4+8 = 15</text>
</svg>
<figcaption>图 3：只有第 2、3、5、9 次追加触发扩容。橙色是搬过来的旧元素，绿色是新写入的，虚线是空位</figcaption>
</figure>

| 第几次追加 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 追加前容量 | 1 | 1 | 2 | 4 | 4 | 8 | 8 | 8 | 8 |
| 搬移 | 0 | 1 | 2 | 0 | 4 | 0 | 0 | 0 | 8 |
| 本次成本（写入 + 搬移） | 1 | 2 | 3 | 1 | 5 | 1 | 1 | 1 | 9 |

9 次追加总成本 24，其中写入 9、搬移 15。单次最坏是 O(n)，但搬移总数是 1 + 2 + 4 + … ，始终小于 2n，所以总成本小于 3n，**均摊到每次是 O(1)**。追加 100 万个元素时：

| 扩容策略 | 搬移总次数 | 均摊每次 |
| --- | --- | --- |
| 翻倍（初始 1） | 1 048 575 | 约 1 次 |
| 1.5 倍（初始 10，与 `ArrayList` 的增长系数相同） | 2 430 972 | 约 2.4 次 |
| 每次固定加 1000 | 499 500 000 | 约 500 次，随 n 增长 |

关键在于**按比例**增长，而不是倍数取多少。固定加 1000 时搬移次数是 1000 + 2000 + 3000 + …，是等差数列，总量 O(n²)。更多实现细节见[数组与动态数组](#/linear/array)。

> [!NOTE] 均摊不等于平均
> 平均是对**随机输入**求期望，运气不好会更差；均摊是对**一串操作**求总和再平分，任何输入都成立。但它不保证单次：第 9 次追加确实花了 9。对延迟敏感的场景，应当预先指定容量。

## 深化：删除时该在什么时候缩容

扩容是满了翻倍，那么元素降到容量一半时就缩一半，看起来很对称，却会破坏均摊 O(1)。

设容量 1024，刚好装满 1024 个。加一个：扩到 2048，搬 1024 个；删一个：剩 1024，正好是一半，缩回 1024，又搬 1024 个；再加一个，又扩容……每次操作都是 O(n)。模拟「加一个、删一个」1000 轮：

| 缩容时机 | 搬移总次数 |
| --- | --- |
| 降到容量的 1/2 时减半 | 2 048 000 |
| 降到容量的 1/4 时减半 | 1 024 |

区别在于缩容后的状态。1/4 时减半，新容量仍有一半空着，要再来同样多的操作才会触发下一次扩容或缩容，搬移成本就摊得开。均摊分析的通用思路就在这里：**一次昂贵操作之后，必须隔足够多的便宜操作，才能发生下一次昂贵操作**。`ArrayList` 干脆在 `remove` 时不缩容，需要时由调用方执行 `trimToSize()`。

## 常见坑

| 错误 | 为什么错 | 正确做法 |
| --- | --- | --- |
| 两层循环就是 O(n²) | 滑动窗口内层总共只走 n 步，枚举倍数是 O(n log n) | 数最内层的总执行次数 |
| 循环里调用 `list.contains(x)`，仍按 O(n) 算 | `contains` 自身要扫描 O(n)，合起来 O(n²) | 把库函数的成本乘进去，或换 `HashSet` |
| 循环里 `s += x` 拼字符串当作 O(1) | 每次都复制已有内容，总共 O(n²) | 用 `StringBuilder` |
| 两个数组长度分别为 m、n，写成 O(n²) | 丢了信息，m 可能远小于 n | 写 O(m·n) 或 O(m + n) |
| 说递归版「空间 O(1)，因为没开数组」 | 忘了调用栈 | 加上最大递归深度 |
| 只比较大 O 就下结论 | n 很小时常数更重要，插入排序在几十个元素内往往更快 | 数据量小时以实测为准 |

## 自测题

> [!QUESTION] `for (i = 1; i <= n; i *= 2) for (j = 0; j < n; j++)` 是多少？和内层写 `j < i` 有什么不同？
> 内层固定 n 次，外层 log₂n + 1 轮，是 O(n log n)。写成 `j < i` 时各轮为 1、2、4……，等比求和不超过 2n，是 O(n)。

> [!QUESTION] T(n) = 2T(n/2) + n² 是多少？
> d = 2 大于 log₂2 = 1，成本集中在根节点，是 O(n²)。各层依次为 n²、n²/2、n²/4……，总和小于 2n²；n = 1024 时算得 2 096 128，约为 2×1024²。

> [!QUESTION] 哈希表的 `put` 是 O(1)，这是均摊、平均还是最坏？
> 是平均加均摊：「平均」指哈希分布均匀、链不长，「均摊」指扩容的搬移成本分摊到每次插入。单次最坏可以是 O(n)，例如正好触发扩容。详见[哈希表](#/linear/hash)。

> [!QUESTION] 数组长度 2×10⁵，要求统计满足条件的数对个数，能直接枚举吗？
> 不能。数对约 n²/2 = 2×10¹⁰，按每秒 10⁸ 次要约 200 秒。应该固定一个元素，用排序加二分、双指针或哈希表把找另一个元素降到 O(log n) 或 O(1)。

> [!QUESTION] 为什么扩容按固定大小增加会让均摊成本变成 O(n)？
> 每加 c 个元素就搬一次，搬移量为 c + 2c + 3c + … ，共 n/c 项，总和约 n²/(2c)，平摊到 n 次是 n/(2c)，随 n 线性增长。c = 1000、n = 100 万时，均摊约 500 次。

> [!QUESTION] 平衡二叉树的递归遍历和一条链的递归遍历，时间与空间各是多少？
> 时间都是 O(n)，每个节点访问一次。空间取决于高度：平衡树 O(log n)，退化成链时 O(n)，n 很大时还可能栈溢出。
