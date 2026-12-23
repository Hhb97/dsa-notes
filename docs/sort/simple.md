---
level: 基础
tags: [冒泡排序, 选择排序, 插入排序, 希尔排序, 稳定性, 逆序对]
summary: 在同一个数组上逐趟推演冒泡、选择、插入和希尔排序，用逆序对解释它们的快慢，并弄清稳定性。
---

# 简单排序与希尔排序

> [!ABSTRACT] 一句话版本
> - 冒泡和插入每次只消除一个**逆序对**，总移动次数恰好等于逆序对数，平均 n(n−1)/4。
> - 三种 O(n²) 排序里最有用的是**插入排序**：接近有序时是 O(n)，小数组上很快，各种工业级排序都拿它收尾。
> - 希尔排序先让元素大步跨越再插入排序，打破「一次只移一格」；选择排序和希尔排序**不稳定**。

## 一、先认识逆序对

如果 i < j 但 a[i] > a[j]，这两个位置就是一个**逆序对**。排序就是把逆序对清零。本页都用这个数组：

`[8, 6, 7, 3, 5, 1, 4, 2]`

逐个数右边有几个更小的：8 有 7 个，6 有 5 个，7 有 5 个，3 有 2 个，5 有 3 个，1 有 0 个，4 有 1 个，合计 **23** 个。最多可能有 8×7/2 = 28 个（完全倒序）。

记住 23 这个数，后面会反复出现。

## 二、冒泡与选择

**冒泡**：相邻两个比较，左边大就交换；一趟下来最大的沉到末尾。**选择**：在未排序部分找最小值，换到最前面。

```java
static void bubbleSort(int[] a) {
    for (int end = a.length - 1; end > 0; end--) {
        boolean swapped = false;
        for (int j = 0; j < end; j++) {
            if (a[j] > a[j + 1]) {
                swap(a, j, j + 1);
                swapped = true;
            }
        }
        if (!swapped) return;               // 一趟没有交换，说明已经有序
    }
}
static void selectionSort(int[] a) {
    for (int i = 0; i < a.length - 1; i++) {
        int min = i;
        for (int j = i + 1; j < a.length; j++) {
            if (a[j] < a[min]) min = j;
        }
        if (min != i) swap(a, i, min);
    }
}
```

| 趟 | 冒泡之后 | 选择之后 |
| --- | --- | --- |
| 1 | `6 7 3 5 1 4 2 ｜ 8` | `1 ｜ 6 7 3 5 8 4 2` |
| 2 | `6 3 5 1 4 2 ｜ 7 8` | `1 2 ｜ 7 3 5 8 4 6` |
| 3 | `3 5 1 4 2 ｜ 6 7 8` | `1 2 3 ｜ 7 5 8 4 6` |
| 4 | `3 1 4 2 ｜ 5 6 7 8` | `1 2 3 4 ｜ 5 8 7 6` |
| 5 | `1 3 2 ｜ 4 5 6 7 8` | `1 2 3 4 5 ｜ 8 7 6` |
| 6 | `1 2 ｜ 3 4 5 6 7 8` | `1 2 3 4 5 6 ｜ 7 8` |
| 7 | 无交换，结束 | 不变，结束 |
| 合计 | 28 次比较，**23 次交换** | 28 次比较，**5 次交换** |

冒泡交换 23 次，正好是逆序对数：交换一对相邻的逆序元素，只改变这两个数的相对次序，逆序对恰好减 1。选择排序交换次数最多 n − 1，但比较次数永远是 n(n−1)/2 = 28，数组本来就有序也省不掉。

## 三、插入排序

像理扑克牌：左边始终有序，每次取下一个数，把比它大的往右挪，空出位置放进去。

<figure class="fig">
<svg viewBox="0 0 760 206" class="dg" role="img" aria-label="图 1：插入排序第 4 趟，把 5 插入有序区 3 6 7 8，三个数右移一格">
<text class="ts" x="20" y="48">插入前</text>
<text class="tm" x="196" y="20" text-anchor="middle">0</text>
<text class="tm" x="248" y="20" text-anchor="middle">1</text>
<text class="tm" x="300" y="20" text-anchor="middle">2</text>
<text class="tm" x="352" y="20" text-anchor="middle">3</text>
<text class="tm" x="404" y="20" text-anchor="middle">4</text>
<text class="tm" x="456" y="20" text-anchor="middle">5</text>
<text class="tm" x="508" y="20" text-anchor="middle">6</text>
<text class="tm" x="560" y="20" text-anchor="middle">7</text>
<rect class="b2" x="170" y="28" width="52" height="34"/>
<text class="tb" x="196" y="45" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b2" x="222" y="28" width="52" height="34"/>
<text class="tb" x="248" y="45" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="274" y="28" width="52" height="34"/>
<text class="tb" x="300" y="45" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b2" x="326" y="28" width="52" height="34"/>
<text class="tb" x="352" y="45" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b3" x="378" y="28" width="52" height="34"/>
<text class="tb" x="404" y="45" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="430" y="28" width="52" height="34"/>
<text class="tb" x="456" y="45" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="482" y="28" width="52" height="34"/>
<text class="tb" x="508" y="45" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="534" y="28" width="52" height="34"/>
<text class="tb" x="560" y="45" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="248" y1="66" x2="294" y2="122" marker-end="url(#arr)"/>
<line class="l" x1="300" y1="66" x2="346" y2="122" marker-end="url(#arr)"/>
<line class="l" x1="352" y1="66" x2="398" y2="122" marker-end="url(#arr)"/>
<line class="la" x1="378" y1="66" x2="230" y2="122" marker-end="url(#arr-a)"/>
<text class="ts" x="20" y="148">插入后</text>
<rect class="b2" x="170" y="126" width="52" height="34"/>
<text class="tb" x="196" y="143" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b3" x="222" y="126" width="52" height="34"/>
<text class="tb" x="248" y="143" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="274" y="126" width="52" height="34"/>
<text class="tb" x="300" y="143" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="326" y="126" width="52" height="34"/>
<text class="tb" x="352" y="143" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b2" x="378" y="126" width="52" height="34"/>
<text class="tb" x="404" y="143" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="430" y="126" width="52" height="34"/>
<text class="tb" x="456" y="143" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="482" y="126" width="52" height="34"/>
<text class="tb" x="508" y="143" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="534" y="126" width="52" height="34"/>
<text class="tb" x="560" y="143" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ts" x="300" y="184" text-anchor="middle">有序区 [0, 5)</text>
<text class="ts" x="508" y="184" text-anchor="middle">还没处理</text>
<text class="ts" x="610" y="92">右移 3 次，落位 1 次</text>
</svg>
<figcaption>图 1：插入排序第 4 趟：比 5 大的 8、7、6 依次右移，移动次数就是 5 造成的逆序对数</figcaption>
</figure>

```java
static void insertionSort(int[] a) {
    for (int i = 1; i < a.length; i++) {
        int x = a[i], j = i - 1;
        while (j >= 0 && a[j] > x) {        // 用 >，相等时停下，保持稳定
            a[j + 1] = a[j];
            j--;
        }
        a[j + 1] = x;
    }
}
```

不变量：每轮开始时 `a[0..i)` 有序，且就是原来那 i 个数。元素 x 右移的次数等于它左边比它大的数的个数，所以总移动次数 = 逆序对数，运行时间是 **O(n + 逆序对数)**。

这就是它对接近有序的数据特别快的原因。n = 10 000 时：

| 输入 | 移动次数 |
| --- | --- |
| 已经有序 | 0 |
| 有序，但首尾两个数互换 | 2n − 3 = 19 997 |
| 随机排列（平均） | n(n−1)/4 = 24 997 500 |
| 完全倒序 | n(n−1)/2 = 49 995 000 |

同样平均 O(n²)，插入排序通常比冒泡快：冒泡一次交换要 3 次赋值，插入右移一格只要 1 次；而且插入遇到不大于 x 的数就停，平均只看有序区的一半。

## 四、希尔排序：让元素跳着走

相邻交换一次最多消除一个逆序对，这是冒泡和插入的天花板。希尔排序先把相距 `gap` 的元素看成一组，组内做插入排序，移动一次就跨过 gap 个位置；然后缩小 gap，最后 gap = 1 时数组已经接近有序，正是插入排序擅长的情形。

<figure class="fig">
<svg viewBox="0 0 760 214" class="dg" role="img" aria-label="图 2：希尔排序在 8 6 7 3 5 1 4 2 上依次用增量 4、2、1">
<text class="ts" x="20" y="40">原数组，gap = 4 分 4 组</text>
<rect class="b1" x="230" y="20" width="46" height="32"/>
<text class="tb" x="253" y="36" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b2" x="276" y="20" width="46" height="32"/>
<text class="tb" x="299" y="36" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b3" x="322" y="20" width="46" height="32"/>
<text class="tb" x="345" y="36" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b5" x="368" y="20" width="46" height="32"/>
<text class="tb" x="391" y="36" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="414" y="20" width="46" height="32"/>
<text class="tb" x="437" y="36" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="460" y="20" width="46" height="32"/>
<text class="tb" x="483" y="36" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="506" y="20" width="46" height="32"/>
<text class="tb" x="529" y="36" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b5" x="552" y="20" width="46" height="32"/>
<text class="tb" x="575" y="36" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ts" x="616" y="40">23 个逆序对</text>
<text class="ts" x="20" y="90">gap = 4 之后，按 2 分组</text>
<rect class="b1" x="230" y="70" width="46" height="32"/>
<text class="tb" x="253" y="86" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="276" y="70" width="46" height="32"/>
<text class="tb" x="299" y="86" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="322" y="70" width="46" height="32"/>
<text class="tb" x="345" y="86" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b2" x="368" y="70" width="46" height="32"/>
<text class="tb" x="391" y="86" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="414" y="70" width="46" height="32"/>
<text class="tb" x="437" y="86" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b2" x="460" y="70" width="46" height="32"/>
<text class="tb" x="483" y="86" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b1" x="506" y="70" width="46" height="32"/>
<text class="tb" x="529" y="86" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b2" x="552" y="70" width="46" height="32"/>
<text class="tb" x="575" y="86" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="616" y="90">移动 4 次</text>
<text class="ts" x="20" y="140">gap = 2 之后，整体一组</text>
<rect class="b" x="230" y="120" width="46" height="32"/>
<text class="tb" x="253" y="136" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="276" y="120" width="46" height="32"/>
<text class="tb" x="299" y="136" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="322" y="120" width="46" height="32"/>
<text class="tb" x="345" y="136" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="368" y="120" width="46" height="32"/>
<text class="tb" x="391" y="136" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="414" y="120" width="46" height="32"/>
<text class="tb" x="437" y="136" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b" x="460" y="120" width="46" height="32"/>
<text class="tb" x="483" y="136" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="506" y="120" width="46" height="32"/>
<text class="tb" x="529" y="136" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="552" y="120" width="46" height="32"/>
<text class="tb" x="575" y="136" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="ts" x="616" y="140">移动 3 次</text>
<text class="ts" x="20" y="190">gap = 1 之后</text>
<rect class="b2" x="230" y="170" width="46" height="32"/>
<text class="tb" x="253" y="186" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="276" y="170" width="46" height="32"/>
<text class="tb" x="299" y="186" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="322" y="170" width="46" height="32"/>
<text class="tb" x="345" y="186" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b2" x="368" y="170" width="46" height="32"/>
<text class="tb" x="391" y="186" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b2" x="414" y="170" width="46" height="32"/>
<text class="tb" x="437" y="186" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="460" y="170" width="46" height="32"/>
<text class="tb" x="483" y="186" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="506" y="170" width="46" height="32"/>
<text class="tb" x="529" y="186" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b2" x="552" y="170" width="46" height="32"/>
<text class="tb" x="575" y="186" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="ts" x="616" y="190">移动 8 次，合计 15</text>
</svg>
<figcaption>图 2：同色为一组。增量大的趟让小数一步跨过半个数组，到 gap = 1 时只剩 8 次移动</figcaption>
</figure>

```java
static void shellSort(int[] a) {
    for (int gap = a.length / 2; gap > 0; gap /= 2) {
        for (int i = gap; i < a.length; i++) {
            int x = a[i], j = i - gap;
            while (j >= 0 && a[j] > x) {
                a[j + gap] = a[j];
                j -= gap;
            }
            a[j + gap] = x;
        }
    }
}
```

代码就是把插入排序里的 1 换成 `gap`。最后一趟必须是 gap = 1，否则不保证有序。移动 15 次，比插入排序的 23 次少；数据越大差距越明显，10 000 个随机数时不到插入排序的 1/80。

## 例子：插入排序逐趟状态

`[8, 6, 7, 3, 5, 1, 4, 2]`，｜左边是有序区：

| i | 取出 x | 右移的数 | 移动次数 | 结果 |
| --- | --- | --- | --- | --- |
| 1 | 6 | 8 | 1 | `6 8 ｜ 7 3 5 1 4 2` |
| 2 | 7 | 8 | 1 | `6 7 8 ｜ 3 5 1 4 2` |
| 3 | 3 | 8 7 6 | 3 | `3 6 7 8 ｜ 5 1 4 2` |
| 4 | 5 | 8 7 6 | 3 | `3 5 6 7 8 ｜ 1 4 2` |
| 5 | 1 | 8 7 6 5 3 | 5 | `1 3 5 6 7 8 ｜ 4 2` |
| 6 | 4 | 8 7 6 5 | 4 | `1 3 4 5 6 7 8 ｜ 2` |
| 7 | 2 | 8 7 6 5 4 3 | 6 | `1 2 3 4 5 6 7 8` |

1 + 1 + 3 + 3 + 5 + 4 + 6 = **23**，又是逆序对数。

## 五、稳定性

**稳定**是指相等的元素排序后保持原来的先后。对单纯的整数没有意义，对记录就有用：订单先按时间排好，再按金额做一次稳定排序，同金额的订单仍按时间排列。

<figure class="fig">
<svg viewBox="0 0 760 150" class="dg" role="img" aria-label="图 3：选择排序把 5a 5b 2c 变成 2c 5b 5a，相等元素的先后被颠倒">
<text class="ts" x="40" y="44">排序前</text>
<rect class="b1" x="130" y="24" width="60" height="34"/>
<text class="tb" x="160" y="41" text-anchor="middle" dominant-baseline="middle">5a</text>
<rect class="b5" x="190" y="24" width="60" height="34"/>
<text class="tb" x="220" y="41" text-anchor="middle" dominant-baseline="middle">5b</text>
<rect class="b3" x="250" y="24" width="60" height="34"/>
<text class="tb" x="280" y="41" text-anchor="middle" dominant-baseline="middle">2c</text>
<line class="la" x1="150" y1="62" x2="276" y2="100" marker-end="url(#arr-a)"/>
<line class="la" x1="290" y1="62" x2="166" y2="100" marker-end="url(#arr-a)"/>
<text class="ts" x="40" y="124">选择排序</text>
<rect class="b3" x="130" y="104" width="60" height="34"/>
<text class="tb" x="160" y="121" text-anchor="middle" dominant-baseline="middle">2c</text>
<rect class="b5" x="190" y="104" width="60" height="34"/>
<text class="tb" x="220" y="121" text-anchor="middle" dominant-baseline="middle">5b</text>
<rect class="b1" x="250" y="104" width="60" height="34"/>
<text class="tb" x="280" y="121" text-anchor="middle" dominant-baseline="middle">5a</text>
<text class="ts" x="400" y="48">第 1 趟：最小值 2c 与首位的 5a 交换</text>
<text class="ts" x="400" y="70">5a 一步跳到末尾，越过了 5b</text>
<text class="ts" x="400" y="100">插入排序只会右移比 x 大的数，</text>
<text class="ts" x="400" y="120">得到 2c 5a 5b，先后不变</text>
</svg>
<figcaption>图 3：5a 与 2c 的远距离交换让 5a 越过了 5b，这就是不稳定的来源</figcaption>
</figure>

插入排序的稳定性全靠 `a[j] > x` 里没有等号。写成 `>=`，结果依然有序，但 `[5a, 5b, 2c]` 会变成 `[2c, 5b, 5a]`。希尔排序也不稳定：`[2a, 2b, 1c, 3d]` 在 gap = 2 时 2a 和 1c 交换，直接越过了 2b，最终是 `[1c, 2b, 2a, 3d]`。

| 算法 | 最好 | 平均 | 最坏 | 空间 | 稳定 |
| --- | --- | --- | --- | --- | --- |
| 冒泡（带提前结束） | O(n) | O(n²) | O(n²) | O(1) | 是 |
| 选择 | O(n²) | O(n²) | O(n²) | O(1) | 否 |
| 插入 | O(n) | O(n²) | O(n²) | O(1) | 是 |
| 希尔（gap 折半） | O(n log n) | 取决于增量序列 | O(n²) | O(1) | 否 |

希尔排序的最好情况是数组已有序：log₂n 趟，每趟仍要扫描一遍。

## 深化：O(n²) 排序什么时候真的在用

**小区间。** O 记号隐藏了常数。归并和快排有递归调用、合并或划分的开销，区间只有几十个元素时，插入排序循环短、顺序访问内存、没有额外空间，往往更快。所以工业实现都会在区间足够小时切换成插入排序。以 JDK 17 的源码为例：基本类型的 `DualPivotQuicksort` 在区间少于 44 个元素时用插入排序；对象用的 `TimSort` 在元素少于 32 时直接用二分插入排序。这些数字随版本变化，以所用 JDK 源码为准。

**接近有序的数据。** 有序列表末尾追加了几条新记录，插入排序只需处理这几条。

**交换代价极高。** 选择排序最多 n − 1 次交换，写入次数少，这是它少有的优势。

另一个值得知道的点是**增量序列会影响希尔排序的最坏情况**。折半增量全是偶数，直到最后一趟才让奇数位和偶数位相遇。把较小的一半按升序放在偶数下标、较大的一半放在奇数下标，例如 `[1, 5, 2, 6, 3, 7, 4, 8]`：gap = 4 和 gap = 2 的组内都已有序，两趟白做，全部逆序对都留给 gap = 1。n = 16 384 时最后一趟要移动 8192 × 8191 / 2 = 33 550 336 次，这就是 O(n²)。改用 1, 4, 13, 40, …（每次 3h + 1）这样相邻项互质的增量，最坏可降到 O(n^1.5)。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 插入排序条件写成 `a[j] >= x` | 结果有序但不稳定，还多做移动 | 用 `>`，相等就停 |
| `while (a[j] > x && j >= 0)` | x 是最小值时先访问 `a[-1]`，越界 | 先判断 `j >= 0` |
| 冒泡不加 `swapped` 标志 | 有序数组也要 28 次比较，而不是 7 次 | 一趟无交换就返回 |
| 认为选择排序对有序数据更快 | 比较次数恒为 n(n−1)/2 | 接近有序时用插入排序 |
| 希尔排序最后一趟不是 gap = 1 | 不同组之间没比较过，结果可能无序 | 增量序列必须以 1 结尾 |

## 自测题

> [!QUESTION] 对 `[3, 1, 2]` 做冒泡排序，要交换几次？不模拟能知道吗？
> 能。逆序对是 (3,1)、(3,2)，共 2 个，所以交换 2 次。插入排序的移动次数同样是 2。

> [!QUESTION] 为什么只交换相邻元素的排序，平均不可能快于 O(n²)？
> 每次相邻交换最多消除 1 个逆序对，而随机排列中每一对元素有一半概率是逆序，平均有 n(n−1)/4 个，所以平均至少这么多次交换。想突破就必须让元素一次移动得更远，希尔、归并、快排都是如此。

> [!QUESTION] 插入排序找位置时改用二分查找，复杂度会变成 O(n log n) 吗？
> 不会。比较次数降到 O(n log n)，但元素仍要一格格右移，移动次数还是逆序对数，平均 O(n²)。比较很贵、移动很便宜时（例如比较对象、移动引用）才值得，TimSort 就在小区间上这样做。

> [!QUESTION] 选择排序能改成稳定的吗？
> 能。找到最小值后不交换，而是把它前面的元素整体右移一格再放到最前，相当于插入。代价是移动次数从最多 n − 1 次变成 O(n²)，失去了它写入少的优点。

> [!QUESTION] 100 万条有序记录后面追加 10 条，用插入排序大约要多少次移动？
> 只有新来的 10 条会移动，每条最多越过前面约 100 万条，合计不超过约 10⁷ 次；而随机的 100 万条平均需要约 2.5×10¹¹ 次。
