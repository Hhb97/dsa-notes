---
level: 进阶
tags: [二分查找, lower_bound, 边界, 旋转数组, 答案二分]
summary: 用一个不变量把二分查找写对：等值查找、左右边界、旋转数组，以及「在答案上二分」这类看不出是二分的题。
---

# 二分查找：边界与变体

> [!ABSTRACT] 一句话版本
> - 二分的前提不是「数组有序」，而是「**能判断答案在哪一半**」：存在一个条件，左边全不满足、右边全满足。
> - 只需背一个模板：在半开区间 `[lo, hi)` 上找**第一个满足条件的位置**，等值、首次出现、最后出现都由它推出。
> - 每轮至少排除一半，n = 10⁹ 时最多约 30 次比较；写错的原因几乎都是区间定义和更新方式不一致。

## 一、它解决什么问题

在 100 万个有序数里找一个数，顺序扫描平均要看 50 万个；二分每看一个数就扔掉一半：1 000 000 → 500 000 → 250 000 → … → 1，因为 2²⁰ ≈ 104.9 万，最多 20 次就够。

代价是两个要求：能**随机访问**（链表取中点要 O(n)，二分就没有意义了），以及数据具备**单调性**。

最基础的等值查找用闭区间 `[lo, hi]`：

```java
static int search(int[] a, int target) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {                    // 闭区间：lo == hi 时还有一个元素没看
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == target) return mid;
        if (a[mid] < target) lo = mid + 1;
        else hi = mid - 1;
    }
    return -1;
}
```

它有个缺点：数组里有重复元素时，返回的是哪一个不确定。实际需求往往是「第一个」或「最后一个」，这就要换一种看法。

## 二、换个看法：找分界点

把每个位置代入条件 `a[i] >= 5`，得到一串 `否 否 是 是 是 是 是 是`。只要这串结果是「前面全否、后面全是」，二分就能找到那条**分界线**。

<figure class="fig">
<svg viewBox="0 0 760 214" class="dg" role="img" aria-label="图 1：数组 1 3 5 5 5 8 11 14 按条件 a[i] 大于等于 5 分成两段，分界点是下标 2">
<text class="ts" x="20" y="34">下标</text>
<text class="ts" x="20" y="76">a[i]</text>
<text class="ts" x="20" y="124">a[i] ≥ 5 ?</text>
<text class="tm" x="145" y="34" text-anchor="middle">0</text>
<text class="tm" x="215" y="34" text-anchor="middle">1</text>
<text class="tm" x="285" y="34" text-anchor="middle">2</text>
<text class="tm" x="355" y="34" text-anchor="middle">3</text>
<text class="tm" x="425" y="34" text-anchor="middle">4</text>
<text class="tm" x="495" y="34" text-anchor="middle">5</text>
<text class="tm" x="565" y="34" text-anchor="middle">6</text>
<text class="tm" x="635" y="34" text-anchor="middle">7</text>
<rect class="b4" x="110" y="50" width="70" height="44"/>
<rect class="b4" x="180" y="50" width="70" height="44"/>
<rect class="b2" x="250" y="50" width="70" height="44"/>
<rect class="b2" x="320" y="50" width="70" height="44"/>
<rect class="b2" x="390" y="50" width="70" height="44"/>
<rect class="b2" x="460" y="50" width="70" height="44"/>
<rect class="b2" x="530" y="50" width="70" height="44"/>
<rect class="b2" x="600" y="50" width="70" height="44"/>
<text class="tb" x="145" y="72" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="215" y="72" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="285" y="72" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="355" y="72" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="425" y="72" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="495" y="72" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="tb" x="565" y="72" text-anchor="middle" dominant-baseline="middle">11</text>
<text class="tb" x="635" y="72" text-anchor="middle" dominant-baseline="middle">14</text>
<text class="ts" x="145" y="124" text-anchor="middle">否</text>
<text class="ts" x="215" y="124" text-anchor="middle">否</text>
<text class="ts" x="285" y="124" text-anchor="middle">是</text>
<text class="ts" x="355" y="124" text-anchor="middle">是</text>
<text class="ts" x="425" y="124" text-anchor="middle">是</text>
<text class="ts" x="495" y="124" text-anchor="middle">是</text>
<text class="ts" x="565" y="124" text-anchor="middle">是</text>
<text class="ts" x="635" y="124" text-anchor="middle">是</text>
<line class="la" x1="250" y1="42" x2="250" y2="150"/>
<text class="ta" x="250" y="170" text-anchor="middle">分界点 = 2</text>
<text class="ts" x="380" y="200" text-anchor="middle">lowerBound(5) = 2；把条件换成 a[i] &gt; 5，分界点变成 5，就是 upperBound(5)</text>
</svg>
<figcaption>图 1：二分真正在找的是「否」与「是」的分界，元素相等只是特例</figcaption>
</figure>

模板用**左闭右开** `[lo, hi)`，全程维护一个不变量：

- 下标 `< lo` 的位置，条件一定**不满足**；
- 下标 `≥ hi` 的位置，条件一定**满足**；
- `[lo, hi)` 是还没判断的部分，为空（`lo == hi`）时，`lo` 就是答案。

```java
static int lowerBound(int[] a, int target) {
    int lo = 0, hi = a.length;            // hi 取 length：答案可能是「一个都没有」
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] >= target) hi = mid;   // mid 满足，答案在 mid 或更左
        else lo = mid + 1;                // mid 不满足，答案一定在 mid 右边
    }
    return lo;
}
```

`hi = mid` 而不是 `mid - 1`，因为 mid 自己可能就是答案；`lo = mid + 1` 而不是 `mid`，因为 mid 已被排除。两种写法都直接来自不变量，不用死记。

## 三、由一个模板推出所有边界

| 需求 | 写法 | 在 `[1,3,5,5,5,8,11,14]` 里查 5 |
| --- | --- | --- |
| 第一个 ≥ x | `lowerBound(x)` | 2 |
| 第一个 > x | `upperBound(x)` | 5 |
| 最后一个 ≤ x | `upperBound(x) - 1` | 4 |
| 最后一个 < x | `lowerBound(x) - 1` | 1 |
| x 出现次数 | `upperBound(x) - lowerBound(x)` | 3 |
| 插入 x 仍有序 | `lowerBound(x)` | 2 |

「首尾位置」只需两次二分：

```java
static int[] range(int[] a, int target) {
    int first = lowerBound(a, target);
    if (first == a.length || a[first] != target) return new int[]{-1, -1};
    int last = upperBound(a, target) - 1;
    return new int[]{first, last};
}
```

先判断 `first == a.length` 再取 `a[first]`，顺序不能反，否则查 100 时会越界。

## 四、旋转数组：没有整体有序，也能二分

`[8, 11, 14, 1, 3, 5]` 由升序数组旋转得到。整体无序，但从中间切开后，**至少有一半是有序的**。先认出有序的那一半，再看目标是否落在它的值域里，就能决定去哪边。

<figure class="fig">
<svg viewBox="0 0 760 206" class="dg" role="img" aria-label="图 2：在 8 11 14 1 3 5 中找 3，第一轮左半有序且不含 3，去右半，第二轮命中下标 4">
<text class="ts" x="30" y="30">第 1 轮：lo = 0，mid = 2，hi = 5</text>
<rect class="b1" x="30" y="42" width="70" height="40"/>
<rect class="b1" x="100" y="42" width="70" height="40"/>
<rect class="b3" x="170" y="42" width="70" height="40"/>
<rect class="b" x="240" y="42" width="70" height="40"/>
<rect class="b" x="310" y="42" width="70" height="40"/>
<rect class="b" x="380" y="42" width="70" height="40"/>
<text class="tb" x="65" y="62" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="tb" x="135" y="62" text-anchor="middle" dominant-baseline="middle">11</text>
<text class="tb" x="205" y="62" text-anchor="middle" dominant-baseline="middle">14</text>
<text class="tb" x="275" y="62" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="345" y="62" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="415" y="62" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="ts" x="475" y="56">8 ≤ 14 → 左半 [8, 14] 有序</text>
<text class="ts" x="475" y="76">3 不在 8～14 之间 → 去右半</text>
<text class="ts" x="30" y="122">第 2 轮：lo = 3，mid = 4，hi = 5</text>
<rect class="b" x="240" y="134" width="70" height="40"/>
<rect class="b2" x="310" y="134" width="70" height="40"/>
<rect class="b" x="380" y="134" width="70" height="40"/>
<text class="tb" x="275" y="154" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="345" y="154" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="415" y="154" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="ta" x="475" y="158">a[4] = 3，命中</text>
</svg>
<figcaption>图 2：每轮先找有序的一半，用它的两端判断目标在不在里面</figcaption>
</figure>

```java
static int searchRotated(int[] a, int target) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == target) return mid;
        if (a[lo] <= a[mid]) {                                    // 左半有序
            if (a[lo] <= target && target < a[mid]) hi = mid - 1;
            else lo = mid + 1;
        } else {                                                  // 右半有序
            if (a[mid] < target && target <= a[hi]) lo = mid + 1;
            else hi = mid - 1;
        }
    }
    return -1;
}
```

`a[lo] <= a[mid]` 的等号不能丢：区间剩两个元素时 `mid == lo`，左半只有一个元素，也算有序。如果数组允许重复（如 `[5, 1, 5, 5, 5]`），`a[lo] == a[mid]` 时无法判断哪边有序，只能 `lo++` 缩小范围，最坏退化为 O(n)。

## 例子：逐步推演 lowerBound(5)

数组 `[1, 3, 5, 5, 5, 8, 11, 14]`，初始 `lo = 0, hi = 8`：

| 轮 | lo | hi | mid | a[mid] | a[mid] ≥ 5 ? | 动作 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 0 | 8 | 4 | 5 | 是 | hi = 4 |
| 2 | 0 | 4 | 2 | 5 | 是 | hi = 2 |
| 3 | 0 | 2 | 1 | 3 | 否 | lo = 2 |
| 结束 | 2 | 2 | — | — | — | 返回 2 |

第 1 轮已经碰到了 5，但没有停下来，而是继续往左压缩，最后停在**第一个** 5。这就是它与等值查找的区别。

## 深化：在答案上二分

> 有一批货物，重量依次为 `[3, 2, 2, 4, 1, 4]`，必须按顺序装船，要在 3 天内运完。船的载重最小是多少？

题里没有有序数组，但有单调性：**载重越大，需要的天数越少**。把「载重 c 能否在 3 天内运完」当条件，它随 c 增大也是「先否后是」，于是可以在 c 的取值范围上二分。

- 下界：单件最重 4（再小就有货装不下）；上界：总重 16（一天全运完）。
- 每次检验 O(n)，总复杂度 O(n · log(总重 − 最重))。

```java
static int minCapacity(int[] weights, int days) {
    int lo = 0, hi = 0;
    for (int w : weights) {
        lo = Math.max(lo, w);
        hi += w;
    }
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (daysNeeded(weights, mid) <= days) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}
```

| lo | hi | mid | 装法 | 天数 | 动作 |
| --- | --- | --- | --- | --- | --- |
| 4 | 16 | 10 | 3+2+2｜4+1+4 | 2 | hi = 10 |
| 4 | 10 | 7 | 3+2+2｜4+1｜4 | 3 | hi = 7 |
| 4 | 7 | 5 | 3+2｜2｜4+1｜4 | 4 | lo = 6 |
| 6 | 7 | 6 | 3+2｜2+4｜1+4 | 3 | hi = 6 |

答案是 6。识别信号是题目里出现「**最大值最小**」「**最小值最大**」「**至少需要多少**」，并且给定答案后很容易验证可不可行。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| `mid = (lo + hi) / 2` | lo = 15 亿、hi = 20 亿时和溢出，mid 变成 −397 483 648 | `lo + (hi - lo) / 2` |
| `while (lo < hi)` 配 `lo = mid` | 剩两个元素时 mid == lo，死循环 | 更新 `lo` 必须 `mid + 1`；确需 `lo = mid` 时 mid 要向上取整 |
| 初值 `hi = length - 1` 却用半开区间写法 | 目标比所有元素都大时，返回最后一个下标，而不是 length | 半开区间配 `hi = length` |
| 用 `==` 命中就返回，再向两侧扩展找首尾 | 全是相同元素时退化为 O(n) | 直接两次边界二分 |
| 在 `LinkedList` 上二分 | `get(mid)` 是 O(n)，比顺序扫描还慢 | 先转成数组，或换用平衡树 / 跳表 |

> [!NOTE] JDK 自带的 binarySearch
> `Arrays.binarySearch` 找到时返回下标，但有重复元素时**不保证是哪一个**；找不到时返回 `-(插入点) - 1`，所以判断要写 `>= 0`，不能写 `!= -1`。

## 自测题

> [!QUESTION] 1 亿个有序整数，二分最多比较多少次？
> 2²⁶ ≈ 6711 万，2²⁷ ≈ 1.34 亿，所以最多 27 次。数据量翻倍只多一次比较，这就是 log n 的含义。

> [!QUESTION] 为什么 `lowerBound` 里命中 `a[mid] == target` 时不能直接返回？
> 因为要找的是**第一个**。命中只说明分界点在 mid 或更左，还要令 `hi = mid` 继续压缩。例如查 5 时第 1 轮就命中下标 4，但答案是 2。

> [!QUESTION] `lowerBound` 为什么返回值可能等于数组长度？这时该怎么处理？
> 所有元素都小于 target 时，没有位置满足条件，分界线在数组末尾之后，返回 `a.length`。取值前必须先判断 `idx < a.length`，否则越界。

> [!QUESTION] 数组无序，还能二分吗？
> 只要存在单调的判断条件就可以。旋转数组能靠「一半有序」决定方向；「最小载重」甚至没有在数组上二分，而是在答案的取值范围上二分。

> [!QUESTION] 有 10 万件货物，总重 10⁹，答案二分大约要多少次基本操作？
> 答案范围不超过 10⁹，约 30 轮；每轮检验扫描 10⁵ 件，合计约 3×10⁶ 次，毫秒级可以完成。
