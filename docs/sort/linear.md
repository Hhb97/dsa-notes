---
level: 进阶
tags: [计数排序, 桶排序, 基数排序, 决策树, 稳定性]
summary: 用决策树证明比较排序不可能快于 n log n，再看计数、桶、基数排序怎样绕开比较，以及各自的使用条件。
---

# 线性排序与比较排序下界

> [!ABSTRACT] 一句话版本
> - 只靠两两比较，最坏至少要 ⌈log₂(n!)⌉ 次，也就是 Ω(n log n)，这是信息量决定的，不是没找到好算法。
> - 计数、桶、基数排序不比较大小，而是**用值直接算位置**，代价是对数据的范围或分布有要求。
> - 基数排序从低位到高位逐位排，**每一位都必须用稳定排序**，否则低位的成果会被打乱。

## 一、比较排序为什么快不过 n log n

一次比较只有「是」「否」两种结果。把任意一个比较排序的全部可能走法画出来，就是一棵二叉决策树：

<figure class="fig">
<svg viewBox="0 0 760 254" class="dg" role="img" aria-label="图 1：三个元素 a b c 的比较决策树，6 个叶子，高度 3">
<rect class="b1" x="334" y="15" width="92" height="30"/>
<text class="tb" x="380" y="30" text-anchor="middle" dominant-baseline="middle">a &lt; b ?</text>
<rect class="b1" x="154" y="80" width="92" height="30"/>
<text class="tb" x="200" y="95" text-anchor="middle" dominant-baseline="middle">b &lt; c ?</text>
<rect class="b1" x="514" y="80" width="92" height="30"/>
<text class="tb" x="560" y="95" text-anchor="middle" dominant-baseline="middle">a &lt; c ?</text>
<line class="l" x1="380" y1="45" x2="200" y2="80"/>
<text class="ts" x="272" y="60" text-anchor="middle" dominant-baseline="middle">是</text>
<line class="l" x1="380" y1="45" x2="560" y2="80"/>
<text class="ts" x="488" y="60" text-anchor="middle" dominant-baseline="middle">否</text>
<rect class="b2" x="44" y="145" width="92" height="30"/>
<text class="tb" x="90" y="160" text-anchor="middle" dominant-baseline="middle">a b c</text>
<rect class="b1" x="244" y="145" width="92" height="30"/>
<text class="tb" x="290" y="160" text-anchor="middle" dominant-baseline="middle">a &lt; c ?</text>
<rect class="b2" x="424" y="145" width="92" height="30"/>
<text class="tb" x="470" y="160" text-anchor="middle" dominant-baseline="middle">b a c</text>
<rect class="b1" x="614" y="145" width="92" height="30"/>
<text class="tb" x="660" y="160" text-anchor="middle" dominant-baseline="middle">b &lt; c ?</text>
<line class="l" x1="200" y1="110" x2="90" y2="145"/>
<text class="ts" x="127" y="126" text-anchor="middle" dominant-baseline="middle">是</text>
<line class="l" x1="200" y1="110" x2="290" y2="145"/>
<text class="ts" x="263" y="126" text-anchor="middle" dominant-baseline="middle">否</text>
<line class="l" x1="560" y1="110" x2="470" y2="145"/>
<text class="ts" x="497" y="126" text-anchor="middle" dominant-baseline="middle">是</text>
<line class="l" x1="560" y1="110" x2="660" y2="145"/>
<text class="ts" x="628" y="126" text-anchor="middle" dominant-baseline="middle">否</text>
<rect class="b2" x="184" y="210" width="92" height="30"/>
<text class="tb" x="230" y="225" text-anchor="middle" dominant-baseline="middle">a c b</text>
<rect class="b2" x="304" y="210" width="92" height="30"/>
<text class="tb" x="350" y="225" text-anchor="middle" dominant-baseline="middle">c a b</text>
<rect class="b2" x="554" y="210" width="92" height="30"/>
<text class="tb" x="600" y="225" text-anchor="middle" dominant-baseline="middle">b c a</text>
<rect class="b2" x="664" y="210" width="92" height="30"/>
<text class="tb" x="710" y="225" text-anchor="middle" dominant-baseline="middle">c b a</text>
<line class="l" x1="290" y1="175" x2="230" y2="210"/>
<text class="ts" x="242" y="190" text-anchor="middle" dominant-baseline="middle">是</text>
<line class="l" x1="290" y1="175" x2="350" y2="210"/>
<text class="ts" x="338" y="190" text-anchor="middle" dominant-baseline="middle">否</text>
<line class="l" x1="660" y1="175" x2="600" y2="210"/>
<text class="ts" x="612" y="190" text-anchor="middle" dominant-baseline="middle">是</text>
<line class="l" x1="660" y1="175" x2="710" y2="210"/>
<text class="ts" x="703" y="190" text-anchor="middle" dominant-baseline="middle">否</text>
</svg>
<figcaption>图 1：每个内部节点是一次比较，每个叶子是一种排列。3 个元素有 6 种排列，高度 2 的树最多 4 个叶子，装不下</figcaption>
</figure>

n 个互不相同的元素有 n! 种初始排列，每种都要走到不同的叶子，所以叶子至少 n! 个；而高度为 h 的二叉树最多 2ʰ 个叶子。于是：

```text
2^h ≥ n!   →   h ≥ log₂(n!)
log₂(n!) = log₂n + log₂(n−1) + … + log₂1
         ≥ 前 n/2 项，每项 ≥ log₂(n/2)
         ≥ (n/2) · log₂(n/2)            → Ω(n log n)
```

| n | n! | 最坏至少比较次数 ⌈log₂(n!)⌉ |
| --- | --- | --- |
| 3 | 6 | 3 |
| 5 | 120 | 7 |
| 8 | 40 320 | 16 |
| 10 | 3 628 800 | 22 |
| 100 | 约 9.3×10¹⁵⁷ | 525 |
| 1 000 000 | — | 约 1849 万 |

对半拆分的归并排序，100 万个数最坏约 1895 万次比较，只比下界多 2.5%。想更快，就不能只靠比较。

## 二、计数排序：数出每个值该站哪里

key 是 0..max 的整数时，先数每个值出现几次，再做前缀和。`count[v]` 就变成「不超过 v 的元素个数」，也就是 v 这一组**最后一个元素的下标 + 1**。

```java
static Item[] countingSort(Item[] a, int max) {
    int[] count = new int[max + 1];
    for (Item x : a) count[x.key]++;
    for (int v = 1; v <= max; v++) count[v] += count[v - 1];   // count[v] = 不超过 v 的个数
    Item[] out = new Item[a.length];
    for (int i = a.length - 1; i >= 0; i--) {                  // 从后往前，保证稳定
        out[--count[a[i].key]] = a[i];
    }
    return out;
}
```

时间 O(n + k)，空间 O(n + k)，k 是值域大小。只排纯整数时可以按次数直接重写数组，不需要前缀和；但排带 key 的记录就必须用上面这个版本。

## 例子：计数排序逐步放置

输入 key 为 `2 5 3 0 2 3 0 3`，按先后标上 a～h。次数 `[2, 0, 2, 3, 0, 1]`，前缀和 `[2, 2, 4, 7, 7, 8]`。从后往前：

| 元素 | count[key] 减 1 后 | 放到 | 输出（· 表示空） |
| --- | --- | --- | --- |
| 3h | 7 → 6 | 6 | `· · · · · · 3h ·` |
| 0g | 2 → 1 | 1 | `· 0g · · · · 3h ·` |
| 3f | 6 → 5 | 5 | `· 0g · · · 3f 3h ·` |
| 2e | 4 → 3 | 3 | `· 0g · 2e · 3f 3h ·` |
| 0d | 1 → 0 | 0 | `0d 0g · 2e · 3f 3h ·` |
| 3c | 5 → 4 | 4 | `0d 0g · 2e 3c 3f 3h ·` |
| 5b | 8 → 7 | 7 | `0d 0g · 2e 3c 3f 3h 5b` |
| 2a | 3 → 2 | 2 | `0d 0g 2a 2e 3c 3f 3h 5b` |

同 key 的 c、f、h 仍是原来的先后。如果改成从前往后放，先来的 3c 会占到最后的下标 6，结果变成 `0g 0d 2e 2a 3h 3f 3c 5b`，每一组都倒了过来。

## 三、桶排序：先分区间，再各自排

把值域均分成若干桶，每个元素按值算出桶号，桶内各自排序，最后按桶号依次拼接。`[29, 25, 3, 49, 9, 37, 21, 43]` 按每桶宽 10 分：

| 桶 | 0～9 | 10～19 | 20～29 | 30～39 | 40～49 |
| --- | --- | --- | --- | --- | --- |
| 放入 | 3、9 | 空 | 29、25、21 | 37 | 49、43 |
| 桶内排序 | 3、9 | 空 | 21、25、29 | 37 | 43、49 |

拼接得到 `3 9 21 25 29 37 43 49`。

n 个元素均匀落入 n 个桶时，每桶平均 1 个，桶内排序总期望 O(n)。但它依赖**分布均匀**：如果几乎所有数都落进同一个桶，就退化成对整个数组做桶内排序，用插入排序是 O(n²)，用归并类是 O(n log n)。

## 四、基数排序：一位一位地排

值域太大时计数排序开不起数组：覆盖全部 32 位整数要 2³² ≈ 43 亿个计数器，约 17 GB。基数排序把数拆成多位，每位只有 0～9，从**最低位**开始（LSD），每一趟做一次计数排序。

<figure class="fig">
<svg viewBox="0 0 760 232" class="dg" role="img" aria-label="图 2：基数排序 170 45 75 90 802 24 2 66 按个位、十位、百位三趟">
<text class="ts" x="20" y="34">输入</text>
<rect class="b" x="150" y="14" width="68" height="30"/>
<text class="tb" x="184" y="29" text-anchor="middle" dominant-baseline="middle">170</text>
<rect class="b" x="218" y="14" width="68" height="30"/>
<text class="tb" x="252" y="29" text-anchor="middle" dominant-baseline="middle">45</text>
<rect class="b" x="286" y="14" width="68" height="30"/>
<text class="tb" x="320" y="29" text-anchor="middle" dominant-baseline="middle">75</text>
<rect class="b" x="354" y="14" width="68" height="30"/>
<text class="tb" x="388" y="29" text-anchor="middle" dominant-baseline="middle">90</text>
<rect class="b" x="422" y="14" width="68" height="30"/>
<text class="tb" x="456" y="29" text-anchor="middle" dominant-baseline="middle">802</text>
<rect class="b" x="490" y="14" width="68" height="30"/>
<text class="tb" x="524" y="29" text-anchor="middle" dominant-baseline="middle">24</text>
<rect class="b" x="558" y="14" width="68" height="30"/>
<text class="tb" x="592" y="29" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="626" y="14" width="68" height="30"/>
<text class="tb" x="660" y="29" text-anchor="middle" dominant-baseline="middle">66</text>
<text class="ts" x="20" y="90">按个位</text>
<rect class="b1" x="150" y="70" width="68" height="30"/>
<text class="tb" x="184" y="85" text-anchor="middle" dominant-baseline="middle">170</text>
<rect class="b1" x="218" y="70" width="68" height="30"/>
<text class="tb" x="252" y="85" text-anchor="middle" dominant-baseline="middle">90</text>
<rect class="b1" x="286" y="70" width="68" height="30"/>
<text class="tb" x="320" y="85" text-anchor="middle" dominant-baseline="middle">802</text>
<rect class="b1" x="354" y="70" width="68" height="30"/>
<text class="tb" x="388" y="85" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="422" y="70" width="68" height="30"/>
<text class="tb" x="456" y="85" text-anchor="middle" dominant-baseline="middle">24</text>
<rect class="b1" x="490" y="70" width="68" height="30"/>
<text class="tb" x="524" y="85" text-anchor="middle" dominant-baseline="middle">45</text>
<rect class="b1" x="558" y="70" width="68" height="30"/>
<text class="tb" x="592" y="85" text-anchor="middle" dominant-baseline="middle">75</text>
<rect class="b1" x="626" y="70" width="68" height="30"/>
<text class="tb" x="660" y="85" text-anchor="middle" dominant-baseline="middle">66</text>
<text class="tm" x="184" y="114" text-anchor="middle">0</text>
<text class="tm" x="252" y="114" text-anchor="middle">0</text>
<text class="tm" x="320" y="114" text-anchor="middle">2</text>
<text class="tm" x="388" y="114" text-anchor="middle">2</text>
<text class="tm" x="456" y="114" text-anchor="middle">4</text>
<text class="tm" x="524" y="114" text-anchor="middle">5</text>
<text class="tm" x="592" y="114" text-anchor="middle">5</text>
<text class="tm" x="660" y="114" text-anchor="middle">6</text>
<text class="ts" x="20" y="114">该位数字</text>
<text class="ts" x="20" y="146">按十位</text>
<rect class="b1" x="150" y="126" width="68" height="30"/>
<text class="tb" x="184" y="141" text-anchor="middle" dominant-baseline="middle">802</text>
<rect class="b1" x="218" y="126" width="68" height="30"/>
<text class="tb" x="252" y="141" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="286" y="126" width="68" height="30"/>
<text class="tb" x="320" y="141" text-anchor="middle" dominant-baseline="middle">24</text>
<rect class="b1" x="354" y="126" width="68" height="30"/>
<text class="tb" x="388" y="141" text-anchor="middle" dominant-baseline="middle">45</text>
<rect class="b1" x="422" y="126" width="68" height="30"/>
<text class="tb" x="456" y="141" text-anchor="middle" dominant-baseline="middle">66</text>
<rect class="b1" x="490" y="126" width="68" height="30"/>
<text class="tb" x="524" y="141" text-anchor="middle" dominant-baseline="middle">170</text>
<rect class="b1" x="558" y="126" width="68" height="30"/>
<text class="tb" x="592" y="141" text-anchor="middle" dominant-baseline="middle">75</text>
<rect class="b1" x="626" y="126" width="68" height="30"/>
<text class="tb" x="660" y="141" text-anchor="middle" dominant-baseline="middle">90</text>
<text class="tm" x="184" y="170" text-anchor="middle">0</text>
<text class="tm" x="252" y="170" text-anchor="middle">0</text>
<text class="tm" x="320" y="170" text-anchor="middle">2</text>
<text class="tm" x="388" y="170" text-anchor="middle">4</text>
<text class="tm" x="456" y="170" text-anchor="middle">6</text>
<text class="tm" x="524" y="170" text-anchor="middle">7</text>
<text class="tm" x="592" y="170" text-anchor="middle">7</text>
<text class="tm" x="660" y="170" text-anchor="middle">9</text>
<text class="ts" x="20" y="170">该位数字</text>
<text class="ts" x="20" y="202">按百位</text>
<rect class="b2" x="150" y="182" width="68" height="30"/>
<text class="tb" x="184" y="197" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="218" y="182" width="68" height="30"/>
<text class="tb" x="252" y="197" text-anchor="middle" dominant-baseline="middle">24</text>
<rect class="b2" x="286" y="182" width="68" height="30"/>
<text class="tb" x="320" y="197" text-anchor="middle" dominant-baseline="middle">45</text>
<rect class="b2" x="354" y="182" width="68" height="30"/>
<text class="tb" x="388" y="197" text-anchor="middle" dominant-baseline="middle">66</text>
<rect class="b2" x="422" y="182" width="68" height="30"/>
<text class="tb" x="456" y="197" text-anchor="middle" dominant-baseline="middle">75</text>
<rect class="b2" x="490" y="182" width="68" height="30"/>
<text class="tb" x="524" y="197" text-anchor="middle" dominant-baseline="middle">90</text>
<rect class="b2" x="558" y="182" width="68" height="30"/>
<text class="tb" x="592" y="197" text-anchor="middle" dominant-baseline="middle">170</text>
<rect class="b2" x="626" y="182" width="68" height="30"/>
<text class="tb" x="660" y="197" text-anchor="middle" dominant-baseline="middle">802</text>
<text class="tm" x="184" y="226" text-anchor="middle">0</text>
<text class="tm" x="252" y="226" text-anchor="middle">0</text>
<text class="tm" x="320" y="226" text-anchor="middle">0</text>
<text class="tm" x="388" y="226" text-anchor="middle">0</text>
<text class="tm" x="456" y="226" text-anchor="middle">0</text>
<text class="tm" x="524" y="226" text-anchor="middle">0</text>
<text class="tm" x="592" y="226" text-anchor="middle">1</text>
<text class="tm" x="660" y="226" text-anchor="middle">8</text>
<text class="ts" x="20" y="226">该位数字</text>
</svg>
<figcaption>图 2：每趟只看一位数字，该位相同的数（如十位都是 7 的 170 和 75）保持上一趟的先后</figcaption>
</figure>

```java
static int[] sortByDigit(int[] a, int exp) {              // exp = 1, 10, 100 ...
    int[] count = new int[10];
    for (int x : a) count[x / exp % 10]++;
    for (int d = 1; d < 10; d++) count[d] += count[d - 1];
    int[] out = new int[a.length];
    for (int i = a.length - 1; i >= 0; i--) out[--count[a[i] / exp % 10]] = a[i];
    return out;
}
```

**不变量**：排完第 i 位后，数组按「最低的 i 位」有序。下一趟按更高一位排时：

- 高位不同的，由高位决定先后；
- 高位相同的，应当由低位决定，而它们此刻正好按低位排好，**只要这一趟是稳定的，先后就不会变**。

用不稳定的内层排序立刻出错。`[24, 21]` 按个位得到 `[21, 24]`；十位都是 2，不稳定的排序可能把它们颠倒，最后输出 `[24, 21]`。

时间 O(d · (n + b))，d 是位数，b 是进制；空间 O(n + b)。

## 五、使用条件与全部排序汇总

| 算法 | 适用条件 | 典型场景 |
| --- | --- | --- |
| 计数 | 整数，值域 k 与 n 同量级或更小 | 100 万人按年龄排、按分数排名 |
| 桶 | 分布大致均匀，能由值算桶号 | 均匀分布的小数、外部排序分片 |
| 基数 | 能拆成位数不多的定长 key | 手机号、定长编号、32 位整数 |

| 算法 | 平均 | 最坏 | 额外空间 | 稳定 |
| --- | --- | --- | --- | --- |
| 冒泡 | O(n²) | O(n²) | O(1) | 是 |
| 选择 | O(n²) | O(n²) | O(1) | 否 |
| 插入 | O(n²) | O(n²) | O(1) | 是 |
| 希尔（gap 折半） | 取决于增量 | O(n²) | O(1) | 否 |
| 归并 | O(n log n) | O(n log n) | O(n) | 是 |
| 快速（随机 pivot） | O(n log n) | O(n²) | O(log n) | 否 |
| 堆 | O(n log n) | O(n log n) | O(1) | 否 |
| 计数 | O(n + k) | O(n + k) | O(n + k) | 是 |
| 桶（n 个桶） | O(n) | 取决于桶内排序 | O(n) | 桶内稳定则是 |
| 基数 | O(d(n + b)) | O(d(n + b)) | O(n + b) | 是 |

前七种的推演见 [简单排序与希尔排序](#/sort/simple)、[归并排序与快速排序](#/sort/merge-quick)、[堆与优先队列](#/tree/heap)。

## 深化：给任意 int 做基数排序

工程里不会按十进制拆，而是每次取 8 位：b = 256，32 位整数只要 4 趟，取位用移位和与运算，比除法取余快。

麻烦在负数。补码的最高位是符号位，−1 的最高 8 位是 255，3 的最高 8 位是 0，直接按位排会把负数排到正数后面。把**符号位翻转**即可：−1 变成 127、3 变成 128，次序就对了。

```java
static int[] radixSort(int[] a) {
    int[] from = a.clone(), to = new int[a.length];
    for (int shift = 0; shift < 32; shift += 8) {
        int[] count = new int[257];
        for (int x : from) count[(((x ^ Integer.MIN_VALUE) >>> shift) & 255) + 1]++;
        for (int d = 0; d < 256; d++) count[d + 1] += count[d];
        for (int x : from) to[count[((x ^ Integer.MIN_VALUE) >>> shift) & 255]++] = x;
        int[] t = from;
        from = to;
        to = t;
    }
    return from;
}
```

这里换了一种计数写法：计数整体错开一格，`count[d]` 表示 d 这一组的**起始**位置，于是从前往后放也是稳定的。「从后往前」不是教条，关键是起点还是终点。

100 万个 int：4 趟，每趟读两遍、写一遍数组，约 1200 万次元素访问；比较排序约 2000 万次比较。但它要额外一份数组，写入位置分散在 256 处，实际快多少要在目标机器上测，数据量小时往往不如快排。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 值域很大仍用计数排序 | 3 个数 `[1, 5, 2000000000]` 要开 20 亿个计数器，约 8 GB | 改用比较排序或基数排序 |
| 有负数时直接 `count[x]++` | 下标为负，越界 | 减去最小值再计数；基数排序翻转符号位 |
| 前缀和版本从前往后放 | 相等元素被颠倒，作为基数排序内层会得到错误结果 | 从后往前，或改用起始位置计数 |
| 桶排序不看分布 | 数据集中在一个桶里，失去分桶的意义 | 先确认分布，或按分位数划分边界 |
| 说「基数排序是 O(n)，一定比快排快」 | 忽略了位数 d 和额外空间 | 写成 O(d(n + b)) 再结合 n 比较 |

## 自测题

> [!QUESTION] 有没有可能发明一个最坏 O(n) 的比较排序？
> 不可能。n 个元素有 n! 种排列，每次比较最多把可能性减半，最坏至少 log₂(n!) 次，这是 n log n 量级。8 个元素至少 16 次，任何比较算法都逃不掉。

> [!QUESTION] 计数排序中 `count[3] = 7` 具体是什么意思？
> 前缀和之后，表示 key 不超过 3 的元素共 7 个，它们占据输出下标 0～6，所以最后一个 key 为 3 的元素应放在下标 6。

> [!QUESTION] 基数排序为什么从低位开始？从高位开始行不行？
> 从低位开始，每趟对整个数组做一次稳定排序即可，后排的高位自然优先。从高位开始（MSD）也可以，但排完高位后只能在每个高位相同的组内继续排低位，需要递归分组；好处是比较字符串时可以提前结束。

> [!QUESTION] 100 万个 11 位手机号，用基数排序要几趟？
> 按十进制一位一趟是 11 趟，每趟 O(n + 10)。手机号小于 2³⁷，放在 long 里按 8 位一趟，5 趟就够（40 位），每趟 O(n + 256)。

> [!QUESTION] 全校 5 万名学生按 0～750 的总分排名，同分按学号先后，怎么做最合适？
> 先保证输入按学号有序，再按分数做稳定的计数排序：k = 751，远小于 n，O(n + k) 约 5 万步量级，同分者自动保持学号先后。
