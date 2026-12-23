---
level: 进阶
tags: [堆, 优先队列, 堆排序, TopK, 中位数]
summary: 用数组存一棵完全二叉树，讲清上浮、下沉和 O(n) 建堆，再用它做堆排序、Top K 和数据流中位数。
---

# 堆与优先队列

> [!ABSTRACT] 一句话版本
> - 堆只保证「父亲不大于孩子」，不保证整体有序；换来的是取最小值 O(1)、插入和删除堆顶 O(log n)。
> - 它是一棵**完全二叉树**，直接用数组存：`i` 的孩子是 `2i+1`、`2i+2`，父亲是 `(i-1)/2`。
> - 自底向上建堆是 **O(n)**，不是 O(n log n)；求最大的 k 个数用大小为 k 的**小顶堆**。

## 一、它解决什么问题

任务不断到来，每次都要取出优先级最高的那个。几种存法的代价：

| 存法 | 插入 | 看最小值 | 取出最小值 |
| --- | --- | --- | --- |
| 无序数组 | O(1) | O(n) | O(n) |
| 有序数组（降序，最小值在末尾） | O(n)，要搬移 | O(1) | O(1) |
| 堆 | O(log n) | O(1) | O(log n) |

有序数组把所有元素的先后都排好了，但我们只关心最小的一个。堆少做了这部分工作：只维护父子之间的大小关系，兄弟之间谁大谁小不管。

完全二叉树的意思是除最后一层外全满、最后一层靠左，所以按层编号没有空洞，可以直接放进数组：

<figure class="fig">
<svg viewBox="0 0 760 190" class="dg" role="img" aria-label="图 1：小顶堆 2 4 3 9 5 8 7 的树形与数组">
<line class="l" x1="156" y1="46" x2="109" y2="80"/>
<line class="l" x1="184" y1="46" x2="231" y2="80"/>
<line class="l" x1="85" y1="104" x2="67" y2="130"/>
<line class="l" x1="105" y1="104" x2="123" y2="130"/>
<line class="l" x1="235" y1="104" x2="217" y2="130"/>
<line class="l" x1="255" y1="104" x2="273" y2="130"/>
<circle class="b3" cx="170" cy="36" r="17"/>
<text class="tb" x="170" y="36" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="95" cy="90" r="17"/>
<text class="tb" x="95" y="90" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b1" cx="245" cy="90" r="17"/>
<text class="tb" x="245" y="90" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b2" cx="58" cy="144" r="17"/>
<text class="tb" x="58" y="144" text-anchor="middle" dominant-baseline="middle">9</text>
<circle class="b2" cx="132" cy="144" r="17"/>
<text class="tb" x="132" y="144" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b2" cx="208" cy="144" r="17"/>
<text class="tb" x="208" y="144" text-anchor="middle" dominant-baseline="middle">8</text>
<circle class="b2" cx="282" cy="144" r="17"/>
<text class="tb" x="282" y="144" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tm" x="196" y="26" text-anchor="middle">0</text>
<text class="tm" x="69" y="80" text-anchor="middle">1</text>
<text class="tm" x="271" y="80" text-anchor="middle">2</text>
<text class="tm" x="32" y="134" text-anchor="middle">3</text>
<text class="tm" x="158" y="134" text-anchor="middle">4</text>
<text class="tm" x="182" y="134" text-anchor="middle">5</text>
<text class="tm" x="308" y="134" text-anchor="middle">6</text>
<text class="tm" x="404" y="40" text-anchor="middle">0</text>
<text class="tm" x="452" y="40" text-anchor="middle">1</text>
<text class="tm" x="500" y="40" text-anchor="middle">2</text>
<text class="tm" x="548" y="40" text-anchor="middle">3</text>
<text class="tm" x="596" y="40" text-anchor="middle">4</text>
<text class="tm" x="644" y="40" text-anchor="middle">5</text>
<text class="tm" x="692" y="40" text-anchor="middle">6</text>
<rect class="b3" x="380" y="48" width="48" height="36"/>
<text class="tb" x="404" y="66" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="428" y="48" width="48" height="36"/>
<text class="tb" x="452" y="66" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b1" x="476" y="48" width="48" height="36"/>
<text class="tb" x="500" y="66" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b2" x="524" y="48" width="48" height="36"/>
<text class="tb" x="548" y="66" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b2" x="572" y="48" width="48" height="36"/>
<text class="tb" x="596" y="66" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="620" y="48" width="48" height="36"/>
<text class="tb" x="644" y="66" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b2" x="668" y="48" width="48" height="36"/>
<text class="tb" x="692" y="66" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="ts" x="380" y="112">i = 1 的孩子：2×1+1 = 3 和 2×1+2 = 4，即 9 和 5</text>
<text class="ts" x="380" y="134">i = 6 的父亲：(6−1)/2 = 2，即 3</text>
<text class="ts" x="380" y="156">最后一个非叶节点：7/2 − 1 = 2</text>
</svg>
<figcaption>图 1：同一份数据的两种画法：树是逻辑结构，数组才是真正的存储，没有任何指针</figcaption>
</figure>

## 二、上浮与下沉

堆的不变量是 `a[(i-1)/2] <= a[i]`（对所有 i ≥ 1）。插入和删除都只会在**一个位置**破坏它，修复也只沿一条路径进行。

**插入**：放到数组末尾，和父亲比，比父亲小就往上换，直到父亲不大于它或到达根。

<figure class="fig">
<svg viewBox="0 0 760 214" class="dg" role="img" aria-label="图 2：向小顶堆插入 1，沿 7 3 1 0 上浮三次到堆顶">
<line class="la" x1="156" y1="40" x2="109" y2="72"/>
<line class="l" x1="184" y1="40" x2="231" y2="72"/>
<line class="la" x1="85" y1="96" x2="67" y2="120"/>
<line class="l" x1="105" y1="96" x2="123" y2="120"/>
<line class="l" x1="235" y1="96" x2="217" y2="120"/>
<line class="l" x1="255" y1="96" x2="273" y2="120"/>
<line class="la" x1="52" y1="150" x2="45" y2="170"/>
<circle class="b3" cx="170" cy="30" r="17"/>
<text class="tb" x="170" y="30" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b3" cx="95" cy="82" r="17"/>
<text class="tb" x="95" y="82" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b" cx="245" cy="82" r="17"/>
<text class="tb" x="245" y="82" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b3" cx="58" cy="134" r="17"/>
<text class="tb" x="58" y="134" text-anchor="middle" dominant-baseline="middle">9</text>
<circle class="b" cx="132" cy="134" r="17"/>
<text class="tb" x="132" y="134" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b" cx="208" cy="134" r="17"/>
<text class="tb" x="208" y="134" text-anchor="middle" dominant-baseline="middle">8</text>
<circle class="b" cx="282" cy="134" r="17"/>
<text class="tb" x="282" y="134" text-anchor="middle" dominant-baseline="middle">7</text>
<circle class="b3" cx="39" cy="186" r="17"/>
<text class="tb" x="39" y="186" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="350" y="56">放到末尾 i = 7</text>
<rect class="b" x="460" y="36" width="36" height="30"/>
<text class="tb" x="478" y="51" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="496" y="36" width="36" height="30"/>
<text class="tb" x="514" y="51" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="532" y="36" width="36" height="30"/>
<text class="tb" x="550" y="51" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="568" y="36" width="36" height="30"/>
<text class="tb" x="586" y="51" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b" x="604" y="36" width="36" height="30"/>
<text class="tb" x="622" y="51" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="640" y="36" width="36" height="30"/>
<text class="tb" x="658" y="51" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="676" y="36" width="36" height="30"/>
<text class="tb" x="694" y="51" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="712" y="36" width="36" height="30"/>
<text class="tb" x="730" y="51" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="350" y="186">上浮 3 次之后</text>
<rect class="b3" x="460" y="166" width="36" height="30"/>
<text class="tb" x="478" y="181" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="496" y="166" width="36" height="30"/>
<text class="tb" x="514" y="181" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="532" y="166" width="36" height="30"/>
<text class="tb" x="550" y="181" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b3" x="568" y="166" width="36" height="30"/>
<text class="tb" x="586" y="181" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="604" y="166" width="36" height="30"/>
<text class="tb" x="622" y="181" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="640" y="166" width="36" height="30"/>
<text class="tb" x="658" y="181" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="676" y="166" width="36" height="30"/>
<text class="tb" x="694" y="181" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="712" y="166" width="36" height="30"/>
<text class="tb" x="730" y="181" text-anchor="middle" dominant-baseline="middle">9</text>
<text class="ts" x="460" y="92">1 &lt; 9：9 从 i = 3 下移到 7</text>
<text class="ts" x="460" y="114">1 &lt; 4：4 从 i = 1 下移到 3</text>
<text class="ts" x="460" y="136">1 &lt; 2：2 从 i = 0 下移到 1，1 落在根</text>
</svg>
<figcaption>图 2：插入 1 只影响从末尾到根的那条路径（橙色），其余节点一个都没动</figcaption>
</figure>

**取堆顶**：根要被拿走，但不能留洞，于是把**末尾元素搬到根**，再往下沉，每次和**较小的孩子**交换。从插入 1 之后的 `[1, 2, 3, 4, 5, 8, 7, 9]` 弹出 1：

| 步 | 9 所在下标 | 两个孩子 | 动作 | 数组 |
| --- | --- | --- | --- | --- |
| 0 | 0 | 2、3 | 末尾的 9 搬到根 | `[9, 2, 3, 4, 5, 8, 7]` |
| 1 | 0 → 1 | 2、3 | 与较小的 2 交换 | `[2, 9, 3, 4, 5, 8, 7]` |
| 2 | 1 → 3 | 4、5 | 与较小的 4 交换 | `[2, 4, 3, 9, 5, 8, 7]` |
| 3 | 3 | 无 | 2×3+1 = 7 越界，停止 | 不变 |

必须选较小的孩子：如果第 1 步和 3 交换，3 就成了 2 的父亲，不变量又被破坏。

```java
void push(int x) {
    if (size == a.length) a = Arrays.copyOf(a, size * 2);
    a[size] = x;
    siftUp(size++);
}
int pop() {
    if (size == 0) throw new NoSuchElementException();
    int top = a[0];
    a[0] = a[--size];
    siftDown(0);
    return top;
}
void siftUp(int i) {
    int x = a[i];
    while (i > 0) {
        int parent = (i - 1) / 2;
        if (a[parent] <= x) break;
        a[i] = a[parent];              // 父亲下移，x 最后再落位，省掉一半赋值
        i = parent;
    }
    a[i] = x;
}
void siftDown(int i) {
    int x = a[i];
    while (2 * i + 1 < size) {         // 还有左孩子
        int child = 2 * i + 1;
        if (child + 1 < size && a[child + 1] < a[child]) child++;
        if (x <= a[child]) break;
        a[i] = a[child];
        i = child;
    }
    a[i] = x;
}
```

n 个节点的完全二叉树有 ⌊log₂n⌋ + 1 层，路径长度不超过层数，所以两个操作都是 O(log n)。

## 三、建堆为什么是 O(n)

把一个无序数组变成堆，有两种做法：

- **逐个插入**：每个元素上浮，最坏走它的**深度**。最底层有一半的元素，深度又最大，合计 O(n log n)。
- **自底向上下沉**：从最后一个非叶节点 `n/2 - 1` 倒着到 0，每个下沉，最坏走它的**高度**。最底层一半的元素高度为 0，不用动。

设满二叉树 n = 2ᵏ − 1，高度为 h 的节点约有 n / 2ʰ⁺¹ 个，总下沉步数：

```text
n/4 × 1 + n/8 × 2 + n/16 × 3 + …
= (n/4 + n/8 + n/16 + …)      ≤ n/2
      + (n/8 + n/16 + …)      ≤ n/4
             + (n/16 + …)     ≤ n/8
                       + …    合计 < n
```

精确值是 n − k。取 k = 20，n = 1 048 575：下沉建堆最多 **1 048 555** 步，逐个插入最坏 **18 874 370** 步，差 18 倍。同一棵树，区别只在于「多数节点靠近底部」这件事对谁有利。

## 四、堆排序

升序排序用**大顶堆**：堆顶是最大值，把它和末尾交换，它就到了最终位置；堆的范围减一，新堆顶下沉，重复。

```java
static void siftDown(int[] a, int i, int size) {
    while (2 * i + 1 < size) {
        int child = 2 * i + 1;
        if (child + 1 < size && a[child + 1] > a[child]) child++;
        if (a[i] >= a[child]) return;
        swap(a, i, child);
        i = child;
    }
}
static void buildHeap(int[] a) {
    for (int i = a.length / 2 - 1; i >= 0; i--) siftDown(a, i, a.length);
}
static void heapSort(int[] a) {
    buildHeap(a);
    for (int end = a.length - 1; end > 0; end--) {
        swap(a, 0, end);
        siftDown(a, 0, end);           // 只在 [0, end) 里下沉，已排好的尾部不参与
    }
}
```

建堆 O(n)，之后 n − 1 次下沉各 O(log n)，最坏也是 O(n log n)，额外空间 O(1)。它**不稳定**：两个相等的数 `[2a, 2b]`，第一步交换首尾就颠倒了。实际常比快排慢，主要因为下沉时下标从 i 跳到 2i+1，对 CPU 缓存不友好，对比见 [归并排序与快速排序](#/sort/merge-quick)。

## 例子：把 `[4, 10, 3, 5, 1, 8, 7]` 堆排序

先建大顶堆，从 i = 7/2 − 1 = 2 开始：

| i | a[i] | 孩子 | 动作 | 数组 |
| --- | --- | --- | --- | --- |
| 2 | 3 | 8、7 | 与 8 交换 | `[4, 10, 8, 5, 1, 3, 7]` |
| 1 | 10 | 5、1 | 不动 | 不变 |
| 0 | 4 | 10、8 | 与 10 交换，再与 5 交换 | `[10, 5, 8, 4, 1, 3, 7]` |

共下沉 3 步（7 个节点的上限是 7 − 3 = 4）。然后每趟把堆顶换到末尾，｜右边是已排好的部分：

| 趟 | 换到末尾的数 | 下沉之后 |
| --- | --- | --- |
| 1 | 10 | `8 5 7 4 1 3 ｜ 10` |
| 2 | 8 | `7 5 3 4 1 ｜ 8 10` |
| 3 | 7 | `5 4 3 1 ｜ 7 8 10` |
| 4 | 5 | `4 1 3 ｜ 5 7 8 10` |
| 5 | 4 | `3 1 ｜ 4 5 7 8 10` |
| 6 | 3 | `1 ｜ 3 4 5 7 8 10` |

## 五、Top K：大小为 k 的小顶堆

求最大的 k 个数，直觉是用大顶堆，但那要把 n 个数全放进去。反过来，用**小顶堆**保存「目前最大的 k 个」，堆顶是其中最小的，也就是**门槛**：新来的数不超过门槛就直接丢掉。

```java
static PriorityQueue<Integer> topK(int[] nums, int k) {
    PriorityQueue<Integer> heap = new PriorityQueue<>(k);
    for (int x : nums) {
        if (heap.size() < k) {
            heap.offer(x);
        } else if (x > heap.peek()) {
            heap.poll();
            heap.offer(x);
        }
    }
    return heap;
}
```

在 `[7, 2, 9, 4, 11, 5, 8]` 里取最大的 3 个，堆内元素（按大小列出）依次是：`{7}` → `{2,7}` → `{2,7,9}` → 4 > 2，`{4,7,9}` → 11 > 4，`{7,9,11}` → 5 ≤ 7，跳过 → 8 > 7，`{8,9,11}`。堆顶 8 就是第 3 大。

时间 O(n log k)，空间 O(k)，数据可以边读边处理。随机顺序下大部分数过不了门槛：100 万个数取前 100，期望只有约 1020 个数进过堆。数据大到单机放不下时见 [海量数据](#/practice/big-data)。

## 深化：用两个堆维护数据流的中位数

数据一个个到来，随时要问中位数。堆只能看到最值，但中位数正好是「较小一半的最大值」和「较大一半的最小值」，所以把数据从中间切开，两边各用一个堆：

<figure class="fig">
<svg viewBox="0 0 760 164" class="dg" role="img" aria-label="图 3：左边大顶堆装 1 2 3，右边小顶堆装 5 8 9，中位数是两个堆顶的平均">
<rect class="bg" x="40" y="24" width="280" height="124"/>
<rect class="bg" x="440" y="24" width="280" height="124"/>
<line class="l" x1="167" y1="71" x2="133" y2="103"/>
<line class="l" x1="193" y1="71" x2="227" y2="103"/>
<circle class="b3" cx="180" cy="60" r="17"/>
<text class="tb" x="180" y="60" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="120" cy="114" r="17"/>
<text class="tb" x="120" y="114" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="240" cy="114" r="17"/>
<text class="tb" x="240" y="114" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="567" y1="71" x2="533" y2="103"/>
<line class="l" x1="593" y1="71" x2="627" y2="103"/>
<circle class="b3" cx="580" cy="60" r="17"/>
<text class="tb" x="580" y="60" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b2" cx="520" cy="114" r="17"/>
<text class="tb" x="520" y="114" text-anchor="middle" dominant-baseline="middle">9</text>
<circle class="b2" cx="640" cy="114" r="17"/>
<text class="tb" x="640" y="114" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="ts" x="180" y="16" text-anchor="middle">lo：较小的一半，大顶堆</text>
<text class="ts" x="580" y="16" text-anchor="middle">hi：较大的一半，小顶堆</text>
<line class="la" x1="202" y1="60" x2="340" y2="74" marker-end="url(#arr-a)"/>
<line class="la" x1="558" y1="60" x2="422" y2="74" marker-end="url(#arr-a)"/>
<text class="ta" x="380" y="80" text-anchor="middle" dominant-baseline="middle">(3+5)/2</text>
<text class="ta" x="380" y="104" text-anchor="middle" dominant-baseline="middle">= 4</text>
</svg>
<figcaption>图 3：两个堆顶紧挨着中线，中位数只需要看这两个数</figcaption>
</figure>

两个不变量：`lo` 里的数都不大于 `hi` 里的数；`lo` 的大小等于 `hi`，或比它多 1。

```java
void add(int x) {
    lo.offer(x);
    hi.offer(lo.poll());                              // 先过一遍 lo，保证送去 hi 的是较大者
    if (hi.size() > lo.size()) lo.offer(hi.poll());   // 再把数量调回来
}
double median() {
    if (lo.size() > hi.size()) return lo.peek();
    return ((long) lo.peek() + hi.peek()) / 2.0;      // 先转 long，避免相加溢出
}
```

| 到来 | lo（大顶堆） | hi（小顶堆） | 中位数 |
| --- | --- | --- | --- |
| 5 | {5} | {} | 5 |
| 2 | {2} | {5} | 3.5 |
| 8 | {2, 5} | {8} | 5 |
| 1 | {1, 2} | {5, 8} | 3.5 |
| 9 | {1, 2, 5} | {8, 9} | 5 |
| 3 | {1, 2, 3} | {5, 8, 9} | 4 |

不能省掉「先进 lo 再转给 hi」直接按数量放：到来 3 时如果因为 hi 少一个就把 3 放进 hi，hi 里就出现了比 lo 中的 5 更小的数。每次插入最多 3 次入堆、2 次出堆，仍是 O(log n)，查询 O(1)。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 比较器写 `(x, y) -> x - y` | 20 亿 − (−20 亿) 溢出成 −294 967 296，小顶堆的堆顶变成 20 亿 | `Integer.compare(x, y)` |
| 用 for-each 遍历 `PriorityQueue` 当有序序列 | 依次放入 5 3 8 1 4，遍历得到 1 3 8 5 4 | 逐个 `poll()`，得到 1 3 4 5 8 |
| 元素入堆后修改它的优先级字段 | 堆不会重新调整，`peek()` 仍是旧的那个 | 先移除再加入，或放入新元素、出堆时丢弃过期的 |
| 求最大的 k 个却用大顶堆限制大小 | 堆顶是最大的，淘汰时扔掉的正是要留的 | 最大的 k 个用小顶堆，最小的 k 个用大顶堆 |
| 建堆时从 0 往后逐个下沉 | 处理根时子树还不是堆：1～7 升序这样建大顶堆得到 `[3, 5, 7, 4, 2, 6, 1]`，根不是最大值 | 从 `n/2 - 1` 倒着处理 |

> [!NOTE] JDK 的 PriorityQueue
> 默认是小顶堆，不允许 `null`，不是线程安全的（并发场景用 `PriorityBlockingQueue`）。`remove(Object)` 和 `contains` 要线性扫描，O(n)。用普通集合构造时会做 O(n) 建堆，循环 `offer` 则是逐个上浮。细节以所用 JDK 版本源码为准。

## 自测题

> [!QUESTION] 小顶堆里最大的元素可能在哪里？
> 一定在叶子上（有孩子的节点不会比孩子大；有重复值时，至少有一个最大值在叶子上），也就是下标 n/2 到 n − 1。找它仍要扫描约 n/2 个元素，堆在这件事上帮不上忙。

> [!QUESTION] 建堆是 O(n)，那为什么堆排序还是 O(n log n)？
> 建堆时多数节点高度很小；排序阶段每次都是把末尾的小元素放到**根**再下沉，要走接近整棵树的高度，n − 1 次合计 O(n log n)。

> [!QUESTION] 数组 `[1, 5, 2, 9, 6, 3, 8]` 是小顶堆吗？
> 是。1 ≤ 5、2；下标 1 的 5 ≤ 9、6；下标 2 的 2 ≤ 3、8。它不是升序，但升序数组一定是小顶堆。

> [!QUESTION] 10 亿个 int 里取最大的 100 个，堆方案要多少内存和时间？
> 堆里只有 100 个元素，几 KB；数据流式读取即可。最坏每个数都要替换堆顶，10⁹ × log₂100 ≈ 6.6×10⁹ 步；顺序随机时绝大多数数只和堆顶比较一次，约 10⁹ 次比较。

> [!QUESTION] 要合并 k 个有序链表，总共 n 个节点，堆怎么用？
> 小顶堆里放每条链表当前的头节点，最多 k 个；每次弹出最小的接到结果后面，再把它的后继放进去。n 次出堆入堆，O(n log k)，空间 O(k)。
