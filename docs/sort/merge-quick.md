---
level: 进阶
tags: [归并排序, 快速排序, 分治, 逆序对, 快速选择, 三路划分]
summary: 逐步推演归并的合并过程和快排的划分过程，讲清稳定性、最坏情况、重复元素，以及快速选择和 JDK 的选择。
---

# 归并排序与快速排序

> [!ABSTRACT] 一句话版本
> - 归并「先拆后合」，工作在**合并**；快排「先分后拆」，工作在**划分**。两者平均都是 O(n log n)。
> - 归并稳定、最坏也是 O(n log n)，代价是 O(n) 额外空间；快排原地、常数小，但不稳定，最坏 O(n²)。
> - 快排要写对两件事：**随机 pivot** 应付有序输入，**三路划分** 应付大量重复。

## 一、它们解决什么问题

[插入排序](#/sort/simple) 每次右移只消除一个逆序对，随机数据平均要 n(n−1)/4 次移动，100 万个数约 2.5×10¹¹ 次。归并和快排用分治，让一次操作处理掉一批逆序对，总量降到 n log₂n ≈ 2×10⁷ 这个量级。

本页都用 `[6, 3, 8, 5, 2, 7, 1, 4]`，它有 18 个逆序对。

## 二、归并排序

把数组对半拆，直到每段只有一个元素（天然有序），再两两合并。

<figure class="fig">
<svg viewBox="0 0 760 206" class="dg" role="img" aria-label="图 1：归并排序 6 3 8 5 2 7 1 4 自底向上三层合并，逆序对依次新增 2、4、12">
<rect class="b" x="105" y="14" width="40" height="30"/>
<text class="tb" x="125" y="29" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="155" y="14" width="40" height="30"/>
<text class="tb" x="175" y="29" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="205" y="14" width="40" height="30"/>
<text class="tb" x="225" y="29" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="255" y="14" width="40" height="30"/>
<text class="tb" x="275" y="29" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="305" y="14" width="40" height="30"/>
<text class="tb" x="325" y="29" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="355" y="14" width="40" height="30"/>
<text class="tb" x="375" y="29" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b" x="405" y="14" width="40" height="30"/>
<text class="tb" x="425" y="29" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="455" y="14" width="40" height="30"/>
<text class="tb" x="475" y="29" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="ts" x="530" y="34">拆到单个元素</text>
<rect class="b1" x="116" y="64" width="40" height="30"/>
<text class="tb" x="136" y="79" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="156" y="64" width="40" height="30"/>
<text class="tb" x="176" y="79" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="212" y="64" width="40" height="30"/>
<text class="tb" x="232" y="79" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="252" y="64" width="40" height="30"/>
<text class="tb" x="272" y="79" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b3" x="308" y="64" width="40" height="30"/>
<text class="tb" x="328" y="79" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="348" y="64" width="40" height="30"/>
<text class="tb" x="368" y="79" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b5" x="404" y="64" width="40" height="30"/>
<text class="tb" x="424" y="79" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b5" x="444" y="64" width="40" height="30"/>
<text class="tb" x="464" y="79" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="ts" x="530" y="84">第 1 层：逆序对 +1 +1 +0 +0</text>
<rect class="b1" x="132" y="114" width="40" height="30"/>
<text class="tb" x="152" y="129" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="172" y="114" width="40" height="30"/>
<text class="tb" x="192" y="129" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="212" y="114" width="40" height="30"/>
<text class="tb" x="232" y="129" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b1" x="252" y="114" width="40" height="30"/>
<text class="tb" x="272" y="129" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b3" x="308" y="114" width="40" height="30"/>
<text class="tb" x="328" y="129" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="348" y="114" width="40" height="30"/>
<text class="tb" x="368" y="129" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="388" y="114" width="40" height="30"/>
<text class="tb" x="408" y="129" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b3" x="428" y="114" width="40" height="30"/>
<text class="tb" x="448" y="129" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="ts" x="530" y="134">第 2 层：逆序对 +1 +3</text>
<rect class="b2" x="140" y="164" width="40" height="30"/>
<text class="tb" x="160" y="179" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="180" y="164" width="40" height="30"/>
<text class="tb" x="200" y="179" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="220" y="164" width="40" height="30"/>
<text class="tb" x="240" y="179" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b2" x="260" y="164" width="40" height="30"/>
<text class="tb" x="280" y="179" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b2" x="300" y="164" width="40" height="30"/>
<text class="tb" x="320" y="179" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="340" y="164" width="40" height="30"/>
<text class="tb" x="360" y="179" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="380" y="164" width="40" height="30"/>
<text class="tb" x="400" y="179" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b2" x="420" y="164" width="40" height="30"/>
<text class="tb" x="440" y="179" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="ts" x="530" y="184">第 3 层：逆序对 +12，合计 18</text>
</svg>
<figcaption>图 1：每一层把相邻两段合并成一段，层数是 log₂8 = 3，每层总共搬 8 个元素</figcaption>
</figure>

合并两个有序段只需两个指针，每次取较小的那个头：

```java
static long mergeSort(int[] a, int[] tmp, int lo, int hi) {   // 区间 [lo, hi)
    if (hi - lo <= 1) return 0;
    int mid = lo + (hi - lo) / 2;
    long inv = mergeSort(a, tmp, lo, mid) + mergeSort(a, tmp, mid, hi);
    return inv + merge(a, tmp, lo, mid, hi);
}
static long merge(int[] a, int[] tmp, int lo, int mid, int hi) {
    int i = lo, j = mid, k = lo;
    long inv = 0;
    while (i < mid && j < hi) {
        if (a[i] <= a[j]) tmp[k++] = a[i++];   // 相等时取左边，保证稳定
        else {
            inv += mid - i;                    // 左段剩下的都比 a[j] 大
            tmp[k++] = a[j++];
        }
    }
    while (i < mid) tmp[k++] = a[i++];
    while (j < hi) tmp[k++] = a[j++];
    System.arraycopy(tmp, lo, a, lo, hi - lo);
    return inv;
}
```

- **时间**：共 log₂n 层，每层所有合并加起来搬 n 个元素，所以 O(n log n)。拆分位置固定在中点，最好、最坏、平均都一样。
- **空间**：`tmp` 占 O(n)，只在最外层分配一次；递归栈 O(log n)。
- **稳定**：来自 `<=`。写成 `<` 时，左边的 3a 遇到右边的 3b 会让 3b 先走，结果变成 `[3b, 3a]`。

**顺手数逆序对**：当右段的 `a[j]` 先被取走，左段还剩 `mid - i` 个元素，它们都比 `a[j]` 大，又都在它左边，一次就数出一批。暴力数是 O(n²)，这里只多了一行代码。

## 例子：最后一次合并

`[3, 5, 6, 8]` 与 `[1, 2, 4, 7]`：

| 步 | 左段头 | 右段头 | 取走 | 左段剩余 | 逆序对 |
| --- | --- | --- | --- | --- | --- |
| 1 | 3 | 1 | 1（右） | 4 个 | +4 |
| 2 | 3 | 2 | 2（右） | 4 个 | +4 |
| 3 | 3 | 4 | 3（左） | 3 个 | — |
| 4 | 5 | 4 | 4（右） | 3 个 | +3 |
| 5 | 5 | 7 | 5（左） | 2 个 | — |
| 6 | 6 | 7 | 6（左） | 1 个 | — |
| 7 | 8 | 7 | 7（右） | 1 个 | +1 |
| 8 | 8 | 空 | 8（左） | 0 个 | — |

本次 +12，加上前两层的 2 和 4，合计 18。

## 三、快速排序

选一个 **pivot**，把小于它的放左边、其余放右边，pivot 就到了最终位置；再分别处理两边。没有合并步骤。

```java
static int partition(int[] a, int lo, int hi) {
    int pivot = a[hi], i = lo;
    for (int j = lo; j < hi; j++) {
        if (a[j] < pivot) swap(a, i++, j);
    }
    swap(a, i, hi);
    return i;
}
```

不变量：`[lo, i)` 都小于 pivot，`[i, j)` 都不小于 pivot，`[j, hi)` 还没看。

<figure class="fig">
<svg viewBox="0 0 760 200" class="dg" role="img" aria-label="图 2：以 4 为 pivot 划分 6 3 8 5 2 7 1 4，处理完 j = 4 时的四个区域与最终结果">
<text class="ts" x="20" y="54">处理完 j = 4</text>
<text class="tm" x="196" y="26" text-anchor="middle">0</text>
<text class="tm" x="248" y="26" text-anchor="middle">1</text>
<text class="tm" x="300" y="26" text-anchor="middle">2</text>
<text class="tm" x="352" y="26" text-anchor="middle">3</text>
<text class="tm" x="404" y="26" text-anchor="middle">4</text>
<text class="tm" x="456" y="26" text-anchor="middle">5</text>
<text class="tm" x="508" y="26" text-anchor="middle">6</text>
<text class="tm" x="560" y="26" text-anchor="middle">7</text>
<rect class="b1" x="170" y="34" width="52" height="34"/>
<text class="tb" x="196" y="51" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="222" y="34" width="52" height="34"/>
<text class="tb" x="248" y="51" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="274" y="34" width="52" height="34"/>
<text class="tb" x="300" y="51" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b3" x="326" y="34" width="52" height="34"/>
<text class="tb" x="352" y="51" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b3" x="378" y="34" width="52" height="34"/>
<text class="tb" x="404" y="51" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="430" y="34" width="52" height="34"/>
<text class="tb" x="456" y="51" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b" x="482" y="34" width="52" height="34"/>
<text class="tb" x="508" y="51" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b5" x="534" y="34" width="52" height="34"/>
<text class="tb" x="560" y="51" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="ts" x="222" y="88" text-anchor="middle">&lt; 4</text>
<text class="ts" x="352" y="88" text-anchor="middle">≥ 4</text>
<text class="ts" x="482" y="88" text-anchor="middle">未处理</text>
<text class="ts" x="560" y="88" text-anchor="middle">pivot</text>
<text class="ts" x="610" y="54">i = 2</text>
<text class="ts" x="20" y="154">划分完成</text>
<rect class="b1" x="170" y="134" width="52" height="34"/>
<text class="tb" x="196" y="151" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="222" y="134" width="52" height="34"/>
<text class="tb" x="248" y="151" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="274" y="134" width="52" height="34"/>
<text class="tb" x="300" y="151" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="326" y="134" width="52" height="34"/>
<text class="tb" x="352" y="151" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b3" x="378" y="134" width="52" height="34"/>
<text class="tb" x="404" y="151" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b3" x="430" y="134" width="52" height="34"/>
<text class="tb" x="456" y="151" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="482" y="134" width="52" height="34"/>
<text class="tb" x="508" y="151" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b3" x="534" y="134" width="52" height="34"/>
<text class="tb" x="560" y="151" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="la" x1="560" y1="98" x2="362" y2="130" marker-end="url(#arr-a)"/>
<text class="ts" x="248" y="188" text-anchor="middle">继续递归 [0, 2]</text>
<text class="ts" x="352" y="188" text-anchor="middle">已到最终位置</text>
<text class="ts" x="482" y="188" text-anchor="middle">继续递归 [4, 7]</text>
</svg>
<figcaption>图 2：蓝色都小于 4，橙色都不小于 4，白色还没看；最后把 pivot 换到两段的交界处</figcaption>
</figure>

pivot = 4，只有遇到小于 4 的数才交换：

| j | a[j] | 动作 | i | 数组 |
| --- | --- | --- | --- | --- |
| 0 | 6 | 不动 | 0 | `6 3 8 5 2 7 1 ｜ 4` |
| 1 | 3 | 与下标 0 交换 | 1 | `3 6 8 5 2 7 1 ｜ 4` |
| 2、3 | 8、5 | 不动 | 1 | 不变 |
| 4 | 2 | 与下标 1 交换 | 2 | `3 2 8 5 6 7 1 ｜ 4` |
| 5 | 7 | 不动 | 2 | 不变 |
| 6 | 1 | 与下标 2 交换 | 3 | `3 2 1 5 6 7 8 ｜ 4` |
| 结束 | — | pivot 与下标 3 交换 | — | `3 2 1 4 6 7 8 5` |

划分是远距离交换，会打乱相等元素的先后，所以快排**不稳定**。

## 四、最坏情况与两个补丁

如果 pivot 每次都是最大或最小值，一边是空的，另一边只少一个元素：比较次数 (n−1) + (n−2) + … + 1 = n(n−1)/2。固定取末尾元素时，**已经有序的数组**恰好触发它：1000 个有序数要 499 500 次比较、递归 1000 层；数据再大还可能 `StackOverflowError`。

**补丁一：随机 pivot。** 期望比较次数约 2n ln n ≈ 1.39 n log₂n，n = 1000 时精确期望约 10 986 次。最坏仍是 O(n²)，但不再由某种常见输入触发。

```java
static void quickSort(int[] a, int lo, int hi) {
    while (lo < hi) {
        swap(a, lo + RND.nextInt(hi - lo + 1), hi);   // 随机挑一个换到末尾
        int p = partition(a, lo, hi);
        if (p - lo < hi - p) {                        // 只递归较短的一边
            quickSort(a, lo, p - 1);
            lo = p + 1;
        } else {
            quickSort(a, p + 1, hi);
            hi = p - 1;
        }
    }
}
```

只递归较短的一边、较长的一边用循环处理，每深入一层长度至少减半，栈深度因此保证 O(log n)。

**补丁二：三路划分。** 1000 个相同的数，随机 pivot 也没用：没有元素小于 pivot，左边永远是空的，还是 499 500 次。把等于 pivot 的单独分成一段，就只需要 1000 次。

<figure class="fig">
<svg viewBox="0 0 760 104" class="dg" role="img" aria-label="图 3：三路划分 5 3 8 5 1 5 9 2，pivot = 5，第 4 步之后的四个区域">
<text class="ts" x="20" y="54">第 4 步之后</text>
<text class="tm" x="196" y="26" text-anchor="middle">0</text>
<text class="tm" x="248" y="26" text-anchor="middle">1</text>
<text class="tm" x="300" y="26" text-anchor="middle">2</text>
<text class="tm" x="352" y="26" text-anchor="middle">3</text>
<text class="tm" x="404" y="26" text-anchor="middle">4</text>
<text class="tm" x="456" y="26" text-anchor="middle">5</text>
<text class="tm" x="508" y="26" text-anchor="middle">6</text>
<text class="tm" x="560" y="26" text-anchor="middle">7</text>
<rect class="b1" x="170" y="34" width="52" height="34"/>
<text class="tb" x="196" y="51" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="222" y="34" width="52" height="34"/>
<text class="tb" x="248" y="51" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="274" y="34" width="52" height="34"/>
<text class="tb" x="300" y="51" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="326" y="34" width="52" height="34"/>
<text class="tb" x="352" y="51" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="378" y="34" width="52" height="34"/>
<text class="tb" x="404" y="51" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="430" y="34" width="52" height="34"/>
<text class="tb" x="456" y="51" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="482" y="34" width="52" height="34"/>
<text class="tb" x="508" y="51" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b3" x="534" y="34" width="52" height="34"/>
<text class="tb" x="560" y="51" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="ts" x="222" y="88" text-anchor="middle">[0, lt)</text>
<text class="ts" x="300" y="88" text-anchor="middle">[lt, i)</text>
<text class="ts" x="430" y="88" text-anchor="middle">未处理 [i, gt]</text>
<text class="ts" x="560" y="88" text-anchor="middle">(gt, 7]</text>
<text class="ts" x="606" y="54">lt = 2，i = 3，gt = 6</text>
</svg>
<figcaption>图 3：第 4 步之后：蓝色小于 5，绿色等于 5，橙色大于 5，白色还没看</figcaption>
</figure>

继续走到 `i > gt`，结果是 `3 2 1 ｜ 5 5 5 ｜ 9 8`，中间三个 5 不再参与递归，重复越多越省事。

```java
static int[] partition3(int[] a, int lo, int hi, int pivot) {
    int lt = lo, i = lo, gt = hi;
    while (i <= gt) {
        if (a[i] < pivot) swap(a, lt++, i++);
        else if (a[i] > pivot) swap(a, i, gt--);      // 换来的数还没看过，i 不动
        else i++;
    }
    return new int[]{lt, gt};
}
```

## 五、快速选择：只要第 k 小

不需要整体有序时，划分后看 k 落在哪一段，**只处理那一段**：

```java
static int quickSelect(int[] a, int k) {
    int lo = 0, hi = a.length - 1, target = k - 1;
    while (true) {
        int[] eq = partition3(a, lo, hi, a[lo + RND.nextInt(hi - lo + 1)]);
        if (target < eq[0]) hi = eq[0] - 1;
        else if (target > eq[1]) lo = eq[1] + 1;
        else return a[target];
    }
}
```

例如在本页数组里找第 3 小，若第一次选中 4，划分后 4 在下标 3，目标下标 2 在左边，右边 4 个元素直接丢掉。区间长度平均按比例缩小，n + n/2 + n/4 + … 是等比级数，所以期望 O(n)；最坏仍是 O(n²)。它要求数据全在内存里且会打乱数组；数据是流式的就用 [大小为 k 的堆](#/tree/heap)。

## 六、怎么选

| | 归并排序 | 快速排序（随机 + 三路） | 堆排序 |
| --- | --- | --- | --- |
| 平均时间 | O(n log n) | O(n log n) | O(n log n) |
| 最坏时间 | O(n log n) | O(n²)，概率极低 | O(n log n) |
| 额外空间 | O(n) | O(log n) 栈 | O(1) |
| 稳定 | 是 | 否 | 否 |
| 访问方式 | 顺序，适合链表与外部排序 | 顺序扫描，缓存友好 | 跳跃，缓存不友好 |

## 深化：JDK 为什么两种都用

`Arrays.sort` 对基本类型用**双轴快速排序**（两个 pivot，分成三段），对对象用 **TimSort**（归并的改进版）。原因在于需求不同：

- 两个值相等的 `int` 无法区分，稳定性没有意义，优先要快排的原地和缓存友好。
- 对象有身份，文档明确承诺对象数组的排序是稳定的，所以用归并。对象比较要调用 `compareTo`，往往比移动引用贵，归并的比较次数也更少。
- TimSort 先找出数组中已有的有序片段（run），再合并它们；完全有序时只有 n − 1 次比较，O(n)。

真实实现都是混合的。以 JDK 17 源码为例，基本类型排序在小区间换成插入排序，递归过深时改用堆排序避免 O(n²)，还会尝试识别有序片段。阈值和策略随版本变化，以所用 JDK 版本源码为准。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 固定选首或尾元素做 pivot | 有序输入退化为 O(n²)，还可能栈溢出 | 随机选，或三数取中 |
| 三路划分中与 `gt` 交换后 `i++` | 换来的数没检查就跳过，结果错误 | 与 `gt` 交换后 `i` 不动 |
| 归并时写 `a[i] < a[j]` | 不稳定，且把相等的一对也算成逆序对 | 用 `<=` |
| 每次 merge 都 `new` 临时数组 | 频繁分配，GC 压力大 | 最外层分配一次，传下去 |
| 逆序对用 `int` 累加 | 10 万个倒序数有约 5×10⁹ 个逆序对，溢出 | 用 `long` |

## 自测题

> [!QUESTION] 归并排序一定需要 O(n) 额外空间吗？排链表呢？
> 数组合并需要临时数组。链表合并只改 `next` 指针，不需要搬到别处，自底向上迭代可以做到 O(1) 额外空间，所以链表排序首选归并。

> [!QUESTION] 对 1000 个有序数，固定末尾 pivot 和随机 pivot 各要多少次比较？
> 固定末尾是 1000×999/2 = 499 500 次；随机 pivot 期望约 10 986 次，相差约 45 倍。

> [!QUESTION] 数组里只有 0、1、2 三种数，怎样一趟排好？
> 以 1 为 pivot 做一次三路划分：小于 1 的是 0，等于的是 1，大于的是 2。O(n) 时间、O(1) 空间，这就是「颜色分类」（力扣 75）。

> [!QUESTION] 快排平均比归并快，但比较次数反而更多，为什么？
> 随机快排平均约 1.39 n log₂n 次比较，归并不超过约 n log₂n 次。快排胜在原地划分，没有往返复制，循环体简单、顺序访问。比较很贵时（例如对象的 `compareTo`）优势就反过来了。

> [!QUESTION] 快速选择为什么是 O(n)，而快排是 O(n log n)？
> 快排两边都要处理，每层总工作量都是 n，共 log n 层；快速选择只走一边，每层工作量按比例缩小，n + n/2 + n/4 + … < 2n。
