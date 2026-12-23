---
level: 进阶
tags: [双指针, 滑动窗口, 前缀和, 差分数组, 二维前缀和]
summary: 弄清移动指针为什么不会漏解、滑动窗口在什么条件下失效，以及失效后怎样用前缀和加哈希表、差分数组解决子数组问题。
---

# 双指针、滑动窗口与前缀和

> [!ABSTRACT] 一句话版本
> - 双指针能把 O(n²) 降到 O(n)，靠的是**每移动一次就能证明一批组合不用再看**；说不出这个理由，就不能用。
> - 滑动窗口要求单调性：窗口变大，条件只朝一个方向变化。出现负数时，「和」就不满足了。
> - 区间求和用前缀和，区间修改用差分；「和恰好为 k 的子数组」用前缀和加哈希表，正负数都适用。

## 一、相向双指针：每步排除一行或一列

在升序数组 `[1, 3, 4, 6, 8, 11]` 里找两个数，和为 10。暴力枚举要看 15 对。双指针从两端开始：

```java
static int[] pairSum(int[] a, int target) {
    int i = 0, j = a.length - 1;
    while (i < j) {
        int sum = a[i] + a[j];
        if (sum == target) return new int[]{i, j};
        if (sum < target) i++;
        else j--;
    }
    return new int[]{-1, -1};
}
```

为什么移动指针不会漏掉答案？第一步 1 + 11 = 12 偏大。11 已经配了**剩余元素里最小的** 1 还偏大，配谁都偏大，所以 11 可以永久删掉，也就是 j 左移。偏小时同理，`a[i]` 配了剩余最大的数仍不够，i 可以删掉。

<figure class="fig">
<svg viewBox="0 0 760 250" class="dg" role="img" aria-label="图 1：数组 1 3 4 6 8 11 的 15 个数对组成上三角，五步内排除到 4 加 6 等于 10">
<text class="tm" x="130" y="20" text-anchor="middle">j=1 (3)</text>
<text class="tm" x="202" y="20" text-anchor="middle">j=2 (4)</text>
<text class="tm" x="274" y="20" text-anchor="middle">j=3 (6)</text>
<text class="tm" x="346" y="20" text-anchor="middle">j=4 (8)</text>
<text class="tm" x="418" y="20" text-anchor="middle">j=5 (11)</text>
<text class="tm" x="20" y="48" dominant-baseline="middle">i=0 (1)</text>
<rect class="b" x="97" y="30" width="66" height="36"/>
<text class="t" x="130" y="48" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="169" y="30" width="66" height="36"/>
<text class="t" x="202" y="48" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="241" y="30" width="66" height="36"/>
<text class="t" x="274" y="48" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="313" y="30" width="66" height="36"/>
<text class="tb" x="346" y="48" text-anchor="middle" dominant-baseline="middle">② 9</text>
<rect class="b3" x="385" y="30" width="66" height="36"/>
<text class="tb" x="418" y="48" text-anchor="middle" dominant-baseline="middle">① 12</text>
<text class="tm" x="20" y="90" dominant-baseline="middle">i=1 (3)</text>
<rect class="b" x="169" y="72" width="66" height="36"/>
<text class="t" x="202" y="90" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="241" y="72" width="66" height="36"/>
<text class="tb" x="274" y="90" text-anchor="middle" dominant-baseline="middle">④ 9</text>
<rect class="b3" x="313" y="72" width="66" height="36"/>
<text class="tb" x="346" y="90" text-anchor="middle" dominant-baseline="middle">③ 11</text>
<rect class="b" x="385" y="72" width="66" height="36"/>
<text class="t" x="418" y="90" text-anchor="middle" dominant-baseline="middle">14</text>
<text class="tm" x="20" y="132" dominant-baseline="middle">i=2 (4)</text>
<rect class="b2" x="241" y="114" width="66" height="36"/>
<text class="tb" x="274" y="132" text-anchor="middle" dominant-baseline="middle">⑤ 10</text>
<rect class="b" x="313" y="114" width="66" height="36"/>
<text class="t" x="346" y="132" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b" x="385" y="114" width="66" height="36"/>
<text class="t" x="418" y="132" text-anchor="middle" dominant-baseline="middle">15</text>
<text class="tm" x="20" y="174" dominant-baseline="middle">i=3 (6)</text>
<rect class="b" x="313" y="156" width="66" height="36"/>
<text class="t" x="346" y="174" text-anchor="middle" dominant-baseline="middle">14</text>
<rect class="b" x="385" y="156" width="66" height="36"/>
<text class="t" x="418" y="174" text-anchor="middle" dominant-baseline="middle">17</text>
<text class="tm" x="20" y="216" dominant-baseline="middle">i=4 (8)</text>
<rect class="b" x="385" y="198" width="66" height="36"/>
<text class="t" x="418" y="216" text-anchor="middle" dominant-baseline="middle">19</text>
<text class="ts" x="480" y="53">① 1+11 = 12 偏大，划掉 j=5 列</text>
<text class="ts" x="480" y="95">② 1+8 = 9 偏小，划掉 i=0 行</text>
<text class="ts" x="480" y="137">③ 3+8 = 11 偏大，划掉 j=4 列</text>
<text class="ts" x="480" y="179">④ 3+6 = 9 偏小，划掉 i=1 行</text>
<text class="ts" x="480" y="221">⑤ 4+6 = 10 命中</text>
</svg>
<figcaption>图 1：格子里是 a[i] + a[j]，目标 10。从右上角出发，偏大就划掉一列，偏小就划掉一行，5 步命中</figcaption>
</figure>

不变量是：**被划掉的数对都不可能是答案**。每步至少划掉一行或一列，所以最多 n−1 步，O(n)。

同样的理由也能解释「盛最多水的容器」（力扣 11）：水量 = 较矮的边 × 宽度，**移动较矮的那一边**。

```java
static int maxArea(int[] h) {
    int i = 0, j = h.length - 1, best = 0;
    while (i < j) {
        best = Math.max(best, Math.min(h[i], h[j]) * (j - i));
        if (h[i] <= h[j]) i++;
        else j--;
    }
    return best;
}
```

以 `[3, 1, 6, 4, 5, 2]` 为例，第一步两边是 3 和 2，面积 2×5 = 10。保留矮边 2 去配别的线，高度不会超过 2，宽度只会更小，面积一定小于 10，所以 2 可以丢掉。下一步 3 和 5，面积 3×4 = 12，就是最优解。如果移动的是高边，就没有这个保证。

## 二、同向双指针：快指针读，慢指针写

两个指针从同一端出发，`fast` 负责查看，`slow` 指向下一个写入位置。有序数组原地去重：

```java
static int dedup(int[] a) {
    int slow = 0;
    for (int fast = 0; fast < a.length; fast++) {
        if (slow == 0 || a[fast] != a[slow - 1]) a[slow++] = a[fast];
    }
    return slow;
}
```

不变量：`a[0..slow)` 始终是已处理部分去重后的结果。因为 `slow ≤ fast`，写入永远不会覆盖还没读的元素。`[1, 1, 2, 2, 2, 3, 5, 5]` 处理完返回 4，前 4 个为 1、2、3、5。

「移动零」「删除指定元素」都是同一骨架，只换判断条件。链表的快慢指针也是同向双指针，见[链表](#/linear/linked-list)。

## 三、滑动窗口：两套模板

窗口 `[left, right]` 两端都只向右移，每个元素最多进一次、出一次，总共 O(n)。两类题的差别在于**什么时候记录答案**。

**求最长**：不合法就收缩，收缩完再记录。例如最长无重复子串（力扣 3）：

```java
static int longestDistinct(String s) {
    int[] count = new int[128];
    int left = 0, best = 0;
    for (int right = 0; right < s.length(); right++) {
        char in = s.charAt(right);
        count[in]++;                                   // 进窗口
        while (count[in] > 1) count[s.charAt(left++)]--;   // 不合法就收缩，直到合法
        best = Math.max(best, right - left + 1);       // 此刻一定合法，记录
    }
    return best;
}
```

`count` 开 128 格，只覆盖 ASCII 字符；字符集更大时换成 `HashMap`。

<figure class="fig">
<svg viewBox="0 0 760 236" class="dg" role="img" aria-label="图 2：字符串 abcbdea 的窗口在 right 等于 2、3、4、6 时的位置">
<text class="tm" x="175" y="20" text-anchor="middle">0</text>
<text class="tm" x="225" y="20" text-anchor="middle">1</text>
<text class="tm" x="275" y="20" text-anchor="middle">2</text>
<text class="tm" x="325" y="20" text-anchor="middle">3</text>
<text class="tm" x="375" y="20" text-anchor="middle">4</text>
<text class="tm" x="425" y="20" text-anchor="middle">5</text>
<text class="tm" x="475" y="20" text-anchor="middle">6</text>
<text class="ts" x="20" y="48" dominant-baseline="middle">right = 2，left = 0</text>
<rect class="b2" x="152" y="30" width="46" height="36"/>
<text class="tb" x="175" y="48" text-anchor="middle" dominant-baseline="middle">a</text>
<rect class="b2" x="202" y="30" width="46" height="36"/>
<text class="tb" x="225" y="48" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b2" x="252" y="30" width="46" height="36"/>
<text class="tb" x="275" y="48" text-anchor="middle" dominant-baseline="middle">c</text>
<rect class="b" x="302" y="30" width="46" height="36"/>
<text class="tb" x="325" y="48" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b" x="352" y="30" width="46" height="36"/>
<text class="tb" x="375" y="48" text-anchor="middle" dominant-baseline="middle">d</text>
<rect class="b" x="402" y="30" width="46" height="36"/>
<text class="tb" x="425" y="48" text-anchor="middle" dominant-baseline="middle">e</text>
<rect class="b" x="452" y="30" width="46" height="36"/>
<text class="tb" x="475" y="48" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="ts" x="520" y="48" dominant-baseline="middle">窗口 abc，长度 3</text>
<text class="ts" x="20" y="98" dominant-baseline="middle">right = 3，left = 2</text>
<rect class="b4" x="152" y="80" width="46" height="36"/>
<text class="tb" x="175" y="98" text-anchor="middle" dominant-baseline="middle">a</text>
<rect class="b4" x="202" y="80" width="46" height="36"/>
<text class="tb" x="225" y="98" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b2" x="252" y="80" width="46" height="36"/>
<text class="tb" x="275" y="98" text-anchor="middle" dominant-baseline="middle">c</text>
<rect class="b3" x="302" y="80" width="46" height="36"/>
<text class="tb" x="325" y="98" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b" x="352" y="80" width="46" height="36"/>
<text class="tb" x="375" y="98" text-anchor="middle" dominant-baseline="middle">d</text>
<rect class="b" x="402" y="80" width="46" height="36"/>
<text class="tb" x="425" y="98" text-anchor="middle" dominant-baseline="middle">e</text>
<rect class="b" x="452" y="80" width="46" height="36"/>
<text class="tb" x="475" y="98" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="ts" x="520" y="98" dominant-baseline="middle">b 重复，left 由 0 移到 2</text>
<text class="ts" x="20" y="148" dominant-baseline="middle">right = 4，left = 2</text>
<rect class="b4" x="152" y="130" width="46" height="36"/>
<text class="tb" x="175" y="148" text-anchor="middle" dominant-baseline="middle">a</text>
<rect class="b4" x="202" y="130" width="46" height="36"/>
<text class="tb" x="225" y="148" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b2" x="252" y="130" width="46" height="36"/>
<text class="tb" x="275" y="148" text-anchor="middle" dominant-baseline="middle">c</text>
<rect class="b2" x="302" y="130" width="46" height="36"/>
<text class="tb" x="325" y="148" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b2" x="352" y="130" width="46" height="36"/>
<text class="tb" x="375" y="148" text-anchor="middle" dominant-baseline="middle">d</text>
<rect class="b" x="402" y="130" width="46" height="36"/>
<text class="tb" x="425" y="148" text-anchor="middle" dominant-baseline="middle">e</text>
<rect class="b" x="452" y="130" width="46" height="36"/>
<text class="tb" x="475" y="148" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="ts" x="520" y="148" dominant-baseline="middle">窗口 cbd，长度 3</text>
<text class="ts" x="20" y="198" dominant-baseline="middle">right = 6，left = 2</text>
<rect class="b4" x="152" y="180" width="46" height="36"/>
<text class="tb" x="175" y="198" text-anchor="middle" dominant-baseline="middle">a</text>
<rect class="b4" x="202" y="180" width="46" height="36"/>
<text class="tb" x="225" y="198" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b2" x="252" y="180" width="46" height="36"/>
<text class="tb" x="275" y="198" text-anchor="middle" dominant-baseline="middle">c</text>
<rect class="b2" x="302" y="180" width="46" height="36"/>
<text class="tb" x="325" y="198" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b2" x="352" y="180" width="46" height="36"/>
<text class="tb" x="375" y="198" text-anchor="middle" dominant-baseline="middle">d</text>
<rect class="b2" x="402" y="180" width="46" height="36"/>
<text class="tb" x="425" y="198" text-anchor="middle" dominant-baseline="middle">e</text>
<rect class="b2" x="452" y="180" width="46" height="36"/>
<text class="tb" x="475" y="198" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="ts" x="520" y="198" dominant-baseline="middle">窗口 cbdea，长度 5，最优</text>
</svg>
<figcaption>图 2：「abcbdea」最长无重复子串。读入第二个 b 时，left 必须越过第一个 b，一次跳过 a、b 两格</figcaption>
</figure>

**求最短**：合法就记录，并趁合法继续收缩。例如和不小于 target 的最短子数组（力扣 209，元素都是正数）：

```java
static int shortestAtLeast(int[] a, int target) {
    int left = 0, sum = 0, best = Integer.MAX_VALUE;
    for (int right = 0; right < a.length; right++) {
        sum += a[right];                               // 进窗口
        while (sum >= target) {                        // 合法就记录，再试着更短
            best = Math.min(best, right - left + 1);
            sum -= a[left++];
        }
    }
    return best == Integer.MAX_VALUE ? 0 : best;
}
```

| | 求最长 | 求最短 |
| --- | --- | --- |
| while 的条件 | 窗口**不合法** | 窗口**合法** |
| 记录答案的位置 | while 之后 | while 里面，收缩之前 |
| 需要的单调性 | 合法窗口的子窗口也合法 | 合法窗口再变大仍合法 |

## 四、滑动窗口什么时候失效

`left` 不回头的依据是：窗口往右扩，和只会变大。**一旦有负数，这个依据就没了。**

数组 `[4, -3, 5]`，求和不小于 5 的最短子数组，正确答案是 1（只取 5）。窗口的执行过程：

| right | 加入后 sum | 动作 |
| --- | --- | --- |
| 0 | 4 | 不够，继续 |
| 1 | 1 | 不够，继续 |
| 2 | 6 | 够了，记录长度 3；移出 4 后 sum = 2，停止收缩 |

返回 3。它在 sum = 2 时停下，以为再移出元素只会更小，但下一个要移出的是 −3，移出后反而变成 5。看到「子数组的和」，先确认元素有没有负数；有负数就换前缀和。

## 五、前缀和与差分

**前缀和**：`p[i]` 是前 i 个元素的和，`p[0] = 0`。区间 `[l, r]` 的和等于 `p[r + 1] - p[l]`，预处理 O(n)，每次查询 O(1)。多出来的 `p[0]` 让 l = 0 不用特判。

**差分数组**处理相反的问题：多次给区间 `[l, r]` 加 v，最后看结果。只在两端做标记，`d[l] += v`、`d[r + 1] -= v`，再求一次前缀和。q 次修改从 O(q·n) 降到 O(q + n)。

```java
int[] d = new int[n + 1];                          // 多一格，r + 1 不会越界
for (int[] u : updates) {
    d[u[0]] += u[2];
    d[u[1] + 1] -= u[2];
}
int[] a = new int[n];
int running = 0;
for (int i = 0; i < n; i++) {
    running += d[i];
    a[i] = running;
}
```

长度为 8 的全 0 数组，依次执行「1～4 加 3」「3～6 加 2」「0～2 减 1」：

| 下标 | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 差分 d | −1 | 3 | 0 | 3 | 0 | −3 | 0 | −2 |
| 还原 a | −1 | 2 | 2 | 5 | 5 | 2 | 2 | 0 |

`d[3] = 3` 来自两部分：第二次修改的 +2，以及第三次修改在 r + 1 处的 −(−1)。

**二维前缀和**：`p[i][j]` 是左上角 i 行 j 列的和。算子矩阵时，大块减去上方和左侧，左上角被减了两次，要加回来。

<figure class="fig">
<svg viewBox="0 0 760 226" class="dg" role="img" aria-label="图 3：原矩阵中 5 0 7 3 四格的和，由前缀和矩阵四个角 26 减 8 减 6 加 3 得到 15">
<text class="ts" x="130" y="20" text-anchor="middle">原矩阵 m（3 × 4）</text>
<text class="ts" x="480" y="20" text-anchor="middle">前缀和 p（4 × 5，首行首列为 0）</text>
<rect class="b" x="30" y="66" width="50" height="36"/>
<text class="tb" x="55" y="84" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="80" y="66" width="50" height="36"/>
<text class="tb" x="105" y="84" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="130" y="66" width="50" height="36"/>
<text class="tb" x="155" y="84" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="180" y="66" width="50" height="36"/>
<text class="tb" x="205" y="84" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="30" y="102" width="50" height="36"/>
<text class="tb" x="55" y="120" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="80" y="102" width="50" height="36"/>
<text class="tb" x="105" y="120" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b3" x="130" y="102" width="50" height="36"/>
<text class="tb" x="155" y="120" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="180" y="102" width="50" height="36"/>
<text class="tb" x="205" y="120" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="30" y="138" width="50" height="36"/>
<text class="tb" x="55" y="156" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="80" y="138" width="50" height="36"/>
<text class="tb" x="105" y="156" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="130" y="138" width="50" height="36"/>
<text class="tb" x="155" y="156" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="180" y="138" width="50" height="36"/>
<text class="tb" x="205" y="156" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="330" y="30" width="60" height="36"/>
<text class="tb" x="360" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="390" y="30" width="60" height="36"/>
<text class="tb" x="420" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="450" y="30" width="60" height="36"/>
<text class="tb" x="480" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="510" y="30" width="60" height="36"/>
<text class="tb" x="540" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="570" y="30" width="60" height="36"/>
<text class="tb" x="600" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="330" y="66" width="60" height="36"/>
<text class="tb" x="360" y="84" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b1" x="390" y="66" width="60" height="36"/>
<text class="tb" x="420" y="84" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="450" y="66" width="60" height="36"/>
<text class="tb" x="480" y="84" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b4" x="510" y="66" width="60" height="36"/>
<text class="tb" x="540" y="84" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="570" y="66" width="60" height="36"/>
<text class="tb" x="600" y="84" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b" x="330" y="102" width="60" height="36"/>
<text class="tb" x="360" y="120" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="390" y="102" width="60" height="36"/>
<text class="tb" x="420" y="120" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="450" y="102" width="60" height="36"/>
<text class="tb" x="480" y="120" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b" x="510" y="102" width="60" height="36"/>
<text class="tb" x="540" y="120" text-anchor="middle" dominant-baseline="middle">14</text>
<rect class="b" x="570" y="102" width="60" height="36"/>
<text class="tb" x="600" y="120" text-anchor="middle" dominant-baseline="middle">22</text>
<rect class="b" x="330" y="138" width="60" height="36"/>
<text class="tb" x="360" y="156" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b4" x="390" y="138" width="60" height="36"/>
<text class="tb" x="420" y="156" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="450" y="138" width="60" height="36"/>
<text class="tb" x="480" y="156" text-anchor="middle" dominant-baseline="middle">19</text>
<rect class="b2" x="510" y="138" width="60" height="36"/>
<text class="tb" x="540" y="156" text-anchor="middle" dominant-baseline="middle">26</text>
<rect class="b" x="570" y="138" width="60" height="36"/>
<text class="tb" x="600" y="156" text-anchor="middle" dominant-baseline="middle">35</text>
<text class="ts" x="380" y="200" text-anchor="middle">绿：整块 26　红：上方 8、左侧 6 各减一次　蓝：左上角 3 被减了两次，加回来</text>
<text class="ta" x="380" y="220" text-anchor="middle">5 + 0 + 7 + 3 = 15 = 26 − 8 − 6 + 3</text>
</svg>
<figcaption>图 3：求橙色 2×2 子矩阵的和，只读前缀和矩阵的四个角：26 − 8 − 6 + 3 = 15</figcaption>
</figure>

```java
static int region(int[][] p, int r1, int c1, int r2, int c2) {
    return p[r2 + 1][c2 + 1] - p[r1][c2 + 1] - p[r2 + 1][c1] + p[r1][c1];
}
```

| 工具 | 适合 | 不适合 |
| --- | --- | --- |
| 前缀和 | 数组不变，多次查区间和 | 查询之间有修改，每改一次要重建 O(n) |
| 差分 | 先批量修改，最后统一读 | 边改边查 |
| 滑动窗口 | 连续子数组的最长 / 最短，且有单调性 | 含负数的和 |
| 前缀和 + 哈希表 | 和恰好为 k 的个数或最长长度 | 「和不小于 k 的最短」，要用单调队列（力扣 862） |

边改边查时需要线段树或树状数组。

## 例子：和为 k 的子数组个数

数组 `[1, 2, -1, 3, -2, 4]`，k = 3（力扣 560）。以当前位置结尾、和为 k 的子数组，等价于前面某个前缀等于 `prefix - k`。所以边走边用[哈希表](#/linear/hash)记下每个前缀出现过几次：

```java
static int countSum(int[] a, int k) {
    Map<Integer, Integer> seen = new HashMap<>();
    seen.put(0, 1);                                    // 空前缀
    int prefix = 0, answer = 0;
    for (int x : a) {
        prefix += x;
        answer += seen.getOrDefault(prefix - k, 0);    // 先查
        seen.merge(prefix, 1, Integer::sum);           // 再放
    }
    return answer;
}
```

| x | prefix | 要找 prefix − 3 | 命中次数 | answer | 放入后的 seen |
| --- | --- | --- | --- | --- | --- |
| 初始 | 0 | — | — | 0 | {0:1} |
| 1 | 1 | −2 | 0 | 0 | {0:1, 1:1} |
| 2 | 3 | 0 | 1 | 1 | {0:1, 1:1, 3:1} |
| −1 | 2 | −1 | 0 | 1 | {0:1, 1:1, 2:1, 3:1} |
| 3 | 5 | 2 | 1 | 2 | {0:1, 1:1, 2:1, 3:1, 5:1} |
| −2 | 3 | 0 | 1 | 3 | {0:1, 1:1, 2:1, 3:2, 5:1} |
| 4 | 7 | 4 | 0 | 3 | {0:1, 1:1, 2:1, 3:2, 5:1, 7:1} |

三次命中分别对应 `[1, 2]`、`[3]`、`[1, 2, -1, 3, -2]`。时间 O(n)，空间 O(n)。

两个细节都能用反例验证：忘了 `seen.put(0, 1)`，这组数据会返回 1，两个从下标 0 开始的子数组都丢了；改成**先放后查**，`[1, 2]` 查 k = 0 会返回 2，因为每个前缀都和自己配了对，相当于数了两个空子数组。

## 深化：「恰好 k 种」怎么用滑动窗口

> 统计**恰好**包含 k 种不同数字的子数组个数。（力扣 992）

直接套窗口会卡住：窗口里正好 k 种时，left 右移一格，可能还是 k 种，也可能变成 k−1 种，不知道该停在哪。原因是「恰好」没有单调性，而「**最多** k 种」有，因为合法窗口的子窗口仍然合法。于是换成两个好算的问题相减：

> 恰好 k 种 = 最多 k 种 − 最多 k−1 种

```java
while (count.size() > k) {
    int out = a[left++];
    if (count.merge(out, -1, Integer::sum) == 0) count.remove(out);
}
answer += right - left + 1;                    // 以 right 结尾的合法子数组个数
```

收缩完成后，以 right 结尾、从 left 到 right 任意位置开头的子数组都合法，一共 `right - left + 1` 个。

验证 `[1, 2, 1, 3]`，k = 2：

| right | 最多 2 种，新增 | 最多 1 种，新增 |
| --- | --- | --- |
| 0 | 1 | 1 |
| 1 | 2 | 1 |
| 2 | 3 | 1 |
| 3 | 2（窗口缩为 `[1, 3]`） | 1 |
| 合计 | 8 | 4 |

8 − 4 = 4，对应 `[1, 2]`、`[2, 1]`、`[1, 2, 1]`、`[1, 3]`。复杂度仍为 O(n)，只是跑两遍。「和恰好为 k 的 0/1 子数组」「恰好 k 个奇数」都能这样转化。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 数组无序就用相向双指针找两数之和 | 「配最小的还偏大」不成立，会漏解 | 先排序，或用哈希表；要返回原下标时优先用哈希表 |
| 含负数的「和」用滑动窗口 | `[4, -3, 5]` 得到 3，正确是 1 | 前缀和 + 哈希表，或单调队列 |
| 收缩写成 `if` 而不是 `while` | 一次只缩一格，窗口可能仍不合法 | 用 `while` 缩到满足条件为止 |
| 求最短时在 while 之后记录 | 此时窗口已经不合法，长度偏小 | 在 while 里面、移出之前记录 |
| 前缀和用 `int` 累加 | 10⁵ 个 10⁵ 相加是 10¹⁰，溢出 | 用 `long[]` |
| 差分数组只开 n 格 | r = n−1 时 `d[r + 1]` 越界 | 开 n + 1 格 |

## 自测题

> [!QUESTION] 盛水容器里，两边一样高时该移动哪一边？
> 都可以。设两边高 h，保留其中任何一边再配里面的线，高度不超过 h，宽度更小，面积都不会超过当前值，所以两边都已经没有用了，先移哪个都不漏解。

> [!QUESTION] 滑动窗口里 for 套 while，为什么是 O(n)？
> `right` 从 0 走到 n−1，`left` 只增不减，也最多走 n 步，总移动不超过 2n。某一轮 while 可能执行很多次，但那是消耗之前攒下的元素。计数示例见[复杂度分析](#/basic/complexity)。

> [!QUESTION] 全是 0 的数组 `[0, 0, 0]`，k = 0，`countSum` 返回多少？
> 返回 6。前缀始终是 0，三次查询分别命中 1、2、3 次，1 + 2 + 3 = 6，对应长度 1 的 3 个、长度 2 的 2 个、长度 3 的 1 个。

> [!QUESTION] 要求「和为 k 的**最长**子数组长度」，哈希表该怎么改？
> 值改存**该前缀第一次出现的下标**，已存在就不更新，因为起点越靠左越长。初始放 `{0: -1}`，表示空前缀在下标 −1，长度就是 `i - first`。

> [!QUESTION] 1000 × 1000 的矩阵，10 万次子矩阵求和，用二维前缀和省了多少？
> 预处理约 10⁶ 次，每次查询读 4 个数，共约 4×10⁵ 次，合计约 1.4×10⁶。直接累加最坏每次 10⁶，总共 10¹¹，差了约 7 万倍。

> [!QUESTION] 为什么求最长的窗口要求「子窗口也合法」？
> 因为 left 右移后不会再退回来。right 处的窗口不合法时，任何包含它的更大窗口也不合法，所以以更靠左的位置为起点、延伸到更右边的子数组都可以放弃。没有这个性质，被放弃的起点以后可能重新变合法。
