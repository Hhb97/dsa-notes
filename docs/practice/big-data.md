---
level: 深入
tags: [海量数据, 位图, 布隆过滤器, TopK, 外部排序, HyperLogLog, 哈希分片]
summary: 内存放不下时怎么办：先算账，再用位图、布隆过滤器、堆、哈希分片和外部排序解决去重、TopK 与排序问题。
---

# 海量数据：位图、布隆过滤器与 TopK

> [!ABSTRACT] 一句话版本
> - 先算账：**数据多大、内存多大、能不能接受误差**。三个答案基本就决定了方法。
> - 整数去重用**位图**，任意 key 判断是否见过用**布隆过滤器**，只要个数用 **HyperLogLog**。
> - 内存放不下就**分而治之**：按哈希分片让同一个 key 落在同一片，或分段排序再多路归并。

## 一、先算账，再选方法

「40 亿个 `int`，判断某个数在不在，内存 1 GB」。直接存要 40 亿 × 4 字节 = 16 GB，`HashSet<Integer>` 因为对象开销还要大好几倍。能省在哪里？**每个数只需要 1 比特的信息：在或不在。**

| 需求 | 可接受误差 | 方法 | 代价 |
| --- | --- | --- | --- |
| 整数是否存在、排序去重 | 不可以 | 位图 | 值域 2³² 时 512 MB |
| 任意 key 是否见过 | 少量误判 | 布隆过滤器 | 10 亿个 key、1% 误判约 1.2 GB |
| 有多少个不同的 key | 约 1% | HyperLogLog | 12 KB |
| 最大的 k 个 | 不可以 | 大小为 k 的小顶堆 | O(k) 内存，扫一遍 |
| 出现最多的 k 个 | 不可以 | 哈希分片 + 计数 + 堆 | 临时磁盘 |
| 全部排序 | 不可以 | 外部排序 | 临时磁盘，读写若干遍 |

## 二、位图：一个数只占 1 比特

<figure class="fig">
<svg viewBox="0 0 760 190" class="dg" role="img" aria-label="图 1：在位图里标记 3 和 70">
<text class="tm" x="50" y="56" text-anchor="middle" dominant-baseline="middle">words[0]</text>
<rect class="b" x="100" y="40" width="46" height="32"/>
<text class="tb" x="123" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="123" y="30" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="146" y="40" width="46" height="32"/>
<text class="tb" x="169" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="169" y="30" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="192" y="40" width="46" height="32"/>
<text class="tb" x="215" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="215" y="30" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b2" x="238" y="40" width="46" height="32"/>
<text class="tb" x="261" y="56" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="261" y="30" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="284" y="40" width="46" height="32"/>
<text class="tb" x="307" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="307" y="30" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="330" y="40" width="46" height="32"/>
<text class="tb" x="353" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="353" y="30" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="376" y="40" width="46" height="32"/>
<text class="tb" x="399" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="399" y="30" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="422" y="40" width="46" height="32"/>
<text class="tb" x="445" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="445" y="30" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b" x="468" y="40" width="46" height="32"/>
<text class="tb" x="491" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="491" y="30" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="t" x="532" y="56" text-anchor="middle" dominant-baseline="middle">…</text>
<rect class="b" x="550" y="40" width="60" height="32"/>
<text class="tb" x="580" y="56" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="580" y="30" text-anchor="middle" dominant-baseline="middle">63</text>
<text class="ta" x="625" y="56" dominant-baseline="middle">值 = 8</text>
<text class="tm" x="50" y="134" text-anchor="middle" dominant-baseline="middle">words[1]</text>
<rect class="b" x="100" y="118" width="46" height="32"/>
<text class="tb" x="123" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="123" y="108" text-anchor="middle" dominant-baseline="middle">64</text>
<rect class="b" x="146" y="118" width="46" height="32"/>
<text class="tb" x="169" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="169" y="108" text-anchor="middle" dominant-baseline="middle">65</text>
<rect class="b" x="192" y="118" width="46" height="32"/>
<text class="tb" x="215" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="215" y="108" text-anchor="middle" dominant-baseline="middle">66</text>
<rect class="b" x="238" y="118" width="46" height="32"/>
<text class="tb" x="261" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="261" y="108" text-anchor="middle" dominant-baseline="middle">67</text>
<rect class="b" x="284" y="118" width="46" height="32"/>
<text class="tb" x="307" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="307" y="108" text-anchor="middle" dominant-baseline="middle">68</text>
<rect class="b" x="330" y="118" width="46" height="32"/>
<text class="tb" x="353" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="353" y="108" text-anchor="middle" dominant-baseline="middle">69</text>
<rect class="b2" x="376" y="118" width="46" height="32"/>
<text class="tb" x="399" y="134" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="399" y="108" text-anchor="middle" dominant-baseline="middle">70</text>
<rect class="b" x="422" y="118" width="46" height="32"/>
<text class="tb" x="445" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="445" y="108" text-anchor="middle" dominant-baseline="middle">71</text>
<rect class="b" x="468" y="118" width="46" height="32"/>
<text class="tb" x="491" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="491" y="108" text-anchor="middle" dominant-baseline="middle">72</text>
<text class="t" x="532" y="134" text-anchor="middle" dominant-baseline="middle">…</text>
<rect class="b" x="550" y="118" width="60" height="32"/>
<text class="tb" x="580" y="134" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="580" y="108" text-anchor="middle" dominant-baseline="middle">127</text>
<text class="ta" x="625" y="134" dominant-baseline="middle">值 = 64</text>
<text class="ts" x="380" y="90" text-anchor="middle" dominant-baseline="middle">3 ÷ 64 = 0 余 3</text>
<text class="ts" x="380" y="170" text-anchor="middle" dominant-baseline="middle">70 ÷ 64 = 1 余 6，所以落在第 1 个 long 的第 6 位</text>
</svg>
<figcaption>图 1：数字本身就是位置。商决定第几个 long，余数决定第几位</figcaption>
</figure>

```java
Bitmap(long bits) {
    words = new long[(int) ((bits + 63) >>> 6)];       // 每个 long 存 64 位
}

void set(long i) {
    words[(int) (i >>> 6)] |= 1L << (i & 63);          // i / 64 是第几个 long，i % 64 是第几位
}

boolean get(long i) {
    return (words[(int) (i >>> 6)] >>> (i & 63) & 1) == 1;
}
```

`i >>> 6` 是除以 64，`i & 63` 是取余。2³² 位 = 512 MB，**与实际有多少个数无关，只与值域有关**。所以只有 100 个数、却分布在 0～2³² 之间时，位图反而浪费，这时用哈希表，或 RoaringBitmap 这类分块压缩的位图。

Java 的 `int` 有负数，做下标前要转成无符号：`v & 0xFFFFFFFFL`，−1 对应 4 294 967 295。

**只出现一次的数**：每个数用 2 位，00 没见过、01 一次、10 多次。实现时用两张位图，2³² 值域共 1 GB：

```java
static List<Integer> onlyOnce(int[] a, int range) {
    Bitmap lo = new Bitmap(range), hi = new Bitmap(range);
    for (int v : a) {
        if (hi.get(v)) continue;
        if (lo.get(v)) {
            lo.clear(v);
            hi.set(v);
        } else lo.set(v);
    }
    List<Integer> out = new ArrayList<>();
    for (int v = 0; v < range; v++) if (lo.get(v)) out.add(v);
    return out;
}
```

`[5, 2, 5, 7, 2, 5, 9]` 得到 `[7, 9]`。

## 三、布隆过滤器：允许一点误判，换来任意 key

URL、用户名这类 key 不能直接当下标。布隆过滤器用 k 个[哈希函数](#/linear/hash)算出 k 个位置，加入时全部置 1，查询时看是否全是 1：

<figure class="fig">
<svg viewBox="0 0 760 230" class="dg" role="img" aria-label="图 2：16 位、3 个哈希的布隆过滤器">
<text class="t" x="200" y="16" text-anchor="middle" dominant-baseline="middle">加入 2 → 14、2、6（蓝）</text>
<text class="t" x="520" y="16" text-anchor="middle" dominant-baseline="middle">加入 7 → 7、12、1（橙）</text>
<rect class="b" x="40" y="76" width="42.5" height="32"/>
<text class="tb" x="61.2" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="61" y="62" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b3" x="82.5" y="76" width="42.5" height="32"/>
<text class="tb" x="103.8" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="103.5" y="62" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="125" y="76" width="42.5" height="32"/>
<text class="tb" x="146.2" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="146" y="62" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="167.5" y="76" width="42.5" height="32"/>
<text class="tb" x="188.8" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="188.5" y="62" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="210" y="76" width="42.5" height="32"/>
<text class="tb" x="231.2" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="231" y="62" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="252.5" y="76" width="42.5" height="32"/>
<text class="tb" x="273.8" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="273.5" y="62" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="295" y="76" width="42.5" height="32"/>
<text class="tb" x="316.2" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="316" y="62" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b3" x="337.5" y="76" width="42.5" height="32"/>
<text class="tb" x="358.8" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="358.5" y="62" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b" x="380" y="76" width="42.5" height="32"/>
<text class="tb" x="401.2" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="401" y="62" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="422.5" y="76" width="42.5" height="32"/>
<text class="tb" x="443.8" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="443.5" y="62" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b" x="465" y="76" width="42.5" height="32"/>
<text class="tb" x="486.2" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="486" y="62" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b" x="507.5" y="76" width="42.5" height="32"/>
<text class="tb" x="528.8" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="528.5" y="62" text-anchor="middle" dominant-baseline="middle">11</text>
<rect class="b3" x="550" y="76" width="42.5" height="32"/>
<text class="tb" x="571.2" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="571" y="62" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b" x="592.5" y="76" width="42.5" height="32"/>
<text class="tb" x="613.8" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="613.5" y="62" text-anchor="middle" dominant-baseline="middle">13</text>
<rect class="b1" x="635" y="76" width="42.5" height="32"/>
<text class="tb" x="656.2" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="656" y="62" text-anchor="middle" dominant-baseline="middle">14</text>
<rect class="b" x="677.5" y="76" width="42.5" height="32"/>
<text class="tb" x="698.8" y="92" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="ts" x="698.5" y="62" text-anchor="middle" dominant-baseline="middle">15</text>
<line class="ld" x1="200" y1="26" x2="656" y2="52"/>
<line class="ld" x1="200" y1="26" x2="146" y2="52"/>
<line class="ld" x1="200" y1="26" x2="316" y2="52"/>
<line class="ld" x1="520" y1="26" x2="358.5" y2="52"/>
<line class="ld" x1="520" y1="26" x2="571" y2="52"/>
<line class="ld" x1="520" y1="26" x2="103.5" y2="52"/>
<line class="l" x1="200" y1="176" x2="613.5" y2="112" marker-end="url(#arr)"/>
<line class="l" x1="200" y1="176" x2="231" y2="112" marker-end="url(#arr)"/>
<line class="l" x1="200" y1="176" x2="528.5" y2="112" marker-end="url(#arr)"/>
<line class="la" x1="560" y1="176" x2="316" y2="112" marker-end="url(#arr-a)"/>
<line class="la" x1="560" y1="176" x2="571" y2="112" marker-end="url(#arr-a)"/>
<line class="la" x1="560" y1="176" x2="146" y2="112" marker-end="url(#arr-a)"/>
<text class="tb" x="200" y="190" text-anchor="middle" dominant-baseline="middle">查 3 → 13、4、11</text>
<text class="ts" x="200" y="212" text-anchor="middle" dominant-baseline="middle">第一个就是 0：一定没加过</text>
<text class="tb" x="560" y="190" text-anchor="middle" dominant-baseline="middle">查 8 → 6、12、2</text>
<text class="ta" x="560" y="212" text-anchor="middle" dominant-baseline="middle">三位都是 1，但 8 从没加过：误判</text>
</svg>
<figcaption>图 2：8 的三个位置恰好被 2 和 7 分别置过 1。所以「是」不可靠，「否」绝对可靠</figcaption>
</figure>

```java
long index(long key, int i) {
    long h1 = mix(key), h2 = mix(h1);
    return Math.floorMod(h1 + i * h2, m);
}

void add(long key) {
    for (int i = 0; i < k; i++) bits.set(index(key, i));
}

boolean mightContain(long key) {
    for (int i = 0; i < k; i++) {
        if (!bits.get(index(key, i))) return false;    // 有一位是 0，一定没加过
    }
    return true;                                       // 全是 1，只能说「可能加过」
}
```

**怎么定大小？** 给定元素数 n 和误判率 p：

```text
位数      m = -n · ln p / (ln 2)²
哈希个数  k = (m / n) · ln 2
误判率    p ≈ (1 - e^(-kn/m))^k
```

| n | 目标误判率 | 位数 m | 内存 | 哈希个数 k |
| --- | --- | --- | --- | --- |
| 10 万 | 1% | 958 506 | 约 120 KB | 7 |
| 10 亿 | 1% | 约 95.9 亿 | 约 1.2 GB | 7 |
| 10 亿 | 0.1% | 约 143.8 亿 | 约 1.8 GB | 10 |

记两个数就够：**1% 误判约每个元素 9.6 位，误判率每降到十分之一，多 4.8 位**。注意它与 key 的长度无关。

实测 10 万容量、1% 目标：加入 10 万个，再查 100 万个没加过的，误判 9944 个，即 0.99%。**继续加到 20 万个，误判率升到 15.74%**（公式给出 15.75%）。所以容量要按将来的量预估，超量后只能重建。

典型用法是挡在数据库前面防缓存穿透：过滤器说「没有」就直接返回；说「可能有」再去查。误判的代价只是多查一次库，不会返回错误结果。

## 四、最大的 k 个，和出现最多的 k 个

**最大的 k 个**：维护大小为 k 的**小**顶[堆](#/tree/heap)，堆顶是当前第 k 大，新数比它大才替换。

```java
static int[] topKHeap(int[] a, int k) {
    PriorityQueue<Integer> heap = new PriorityQueue<>();   // 小顶堆：堆顶是当前第 k 大
    for (int v : a) {
        if (heap.size() < k) heap.add(v);
        else if (v > heap.peek()) {
            heap.poll();
            heap.add(v);
            replaced++;
        }
    }
    return heap.stream().mapToInt(i -> i).sorted().toArray();
}
```

100 万个随机数取前 100，真正替换堆顶的只有 **897 次**（理论期望约 k·ln(n/k) = 921 次），其余每个数只做一次比较，所以实际速度接近扫一遍。数据能全部放进内存时，也可以用[快速选择](#/sort/merge-quick)，平均 O(n)，但会打乱数组，并且不能边来边算。

**出现最多的 k 个**难在计数：不同的 key 太多，哈希表放不下。按 `hash(key) % 分片数` 把数据拆成许多小文件，**同一个 key 一定落在同一个文件**，于是每个文件可以独立计数、各取前 k，最后合并：

```java
static List<Integer> topKByPartition(int[] a, int parts, int k) {
    List<List<Integer>> files = new ArrayList<>();
    for (int i = 0; i < parts; i++) files.add(new ArrayList<>());
    for (int v : a) files.get(Math.floorMod(mix(v), parts)).add(v);
    PriorityQueue<int[]> heap = new PriorityQueue<>(BigDataDemo::byCount);   // {key, 次数}
    for (List<Integer> file : files) {
        Map<Integer, Integer> count = new HashMap<>();     // 一次只有一个分片在内存里
        for (int v : file) count.merge(v, 1, Integer::sum);
        count.forEach((key, c) -> {
            heap.add(new int[]{key, c});
            if (heap.size() > k) heap.poll();
        });
    }
    List<Integer> out = new ArrayList<>();
    while (!heap.isEmpty()) out.add(0, heap.poll()[0]);
    return out;
}
```

> [!CAUTION] 不能按行数平均切分
> 如果把文件切成前一半、后一半，某个 key 在两边都排第 k + 1 名，合计却可能是第 1，各取前 k 就会漏掉它。必须按 key 的哈希切分。

## 例子：100 GB 的 URL 日志，1 GB 内存，求访问最多的 100 个

1. **算分片数**：希望每片的哈希表放得进内存。取 1000 片，平均每片 100 MB，算上 Java 对象开销膨胀几倍，也还在 1 GB 以内。
2. **第一遍**：逐行读，按哈希写入 1000 个文件，每个文件一个 64 KB 缓冲区，共 64 MB。
3. **第二遍**：逐个文件计数，用大小为 100 的小顶堆保留最多的，全程共用一个堆即可。
4. **处理倾斜**：某个 URL 特别热，它所在的文件会很大。但同一个 key 只占哈希表的一项，**文件大不等于哈希表大**，所以计数不受影响；真正危险的是某一片里不同的 key 太多，此时对这一片换一个哈希函数再分一次。

总共读 2 遍、写 1 遍。机械硬盘按 150 MB/s 估算，300 GB 约 33 分钟；多台机器各处理一部分分片，就是 MapReduce。

## 五、外部排序：内存只够放一小段

<figure class="fig">
<svg viewBox="0 0 760 216" class="dg" role="img" aria-label="图 3：12 个数，内存一次只能放 3 个的外部排序">
<rect class="b" x="24" y="36" width="34" height="28"/>
<text class="tb" x="41" y="50" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b" x="58" y="36" width="34" height="28"/>
<text class="tb" x="75" y="50" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="92" y="36" width="34" height="28"/>
<text class="tb" x="109" y="50" text-anchor="middle" dominant-baseline="middle">11</text>
<line class="l" x1="130" y1="50" x2="166" y2="50" marker-end="url(#arr)"/>
<rect class="b1" x="170" y="36" width="34" height="28"/>
<text class="tb" x="187" y="50" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b1" x="204" y="36" width="34" height="28"/>
<text class="tb" x="221" y="50" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b1" x="238" y="36" width="34" height="28"/>
<text class="tb" x="255" y="50" text-anchor="middle" dominant-baseline="middle">11</text>
<line class="ld" x1="274" y1="50" x2="330" y2="120"/>
<rect class="b" x="24" y="78" width="34" height="28"/>
<text class="tb" x="41" y="92" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="58" y="78" width="34" height="28"/>
<text class="tb" x="75" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="92" y="78" width="34" height="28"/>
<text class="tb" x="109" y="92" text-anchor="middle" dominant-baseline="middle">9</text>
<line class="l" x1="130" y1="92" x2="166" y2="92" marker-end="url(#arr)"/>
<rect class="b2" x="170" y="78" width="34" height="28"/>
<text class="tb" x="187" y="92" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="204" y="78" width="34" height="28"/>
<text class="tb" x="221" y="92" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b2" x="238" y="78" width="34" height="28"/>
<text class="tb" x="255" y="92" text-anchor="middle" dominant-baseline="middle">9</text>
<line class="ld" x1="274" y1="92" x2="330" y2="120"/>
<rect class="b" x="24" y="120" width="34" height="28"/>
<text class="tb" x="41" y="134" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b" x="58" y="120" width="34" height="28"/>
<text class="tb" x="75" y="134" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="92" y="120" width="34" height="28"/>
<text class="tb" x="109" y="134" text-anchor="middle" dominant-baseline="middle">7</text>
<line class="l" x1="130" y1="134" x2="166" y2="134" marker-end="url(#arr)"/>
<rect class="b3" x="170" y="120" width="34" height="28"/>
<text class="tb" x="187" y="134" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b3" x="204" y="120" width="34" height="28"/>
<text class="tb" x="221" y="134" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b3" x="238" y="120" width="34" height="28"/>
<text class="tb" x="255" y="134" text-anchor="middle" dominant-baseline="middle">12</text>
<line class="ld" x1="274" y1="134" x2="330" y2="120"/>
<rect class="b" x="24" y="162" width="34" height="28"/>
<text class="tb" x="41" y="176" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b" x="58" y="162" width="34" height="28"/>
<text class="tb" x="75" y="176" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b" x="92" y="162" width="34" height="28"/>
<text class="tb" x="109" y="176" text-anchor="middle" dominant-baseline="middle">6</text>
<line class="l" x1="130" y1="176" x2="166" y2="176" marker-end="url(#arr)"/>
<rect class="b5" x="170" y="162" width="34" height="28"/>
<text class="tb" x="187" y="176" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b5" x="204" y="162" width="34" height="28"/>
<text class="tb" x="221" y="176" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b5" x="238" y="162" width="34" height="28"/>
<text class="tb" x="255" y="176" text-anchor="middle" dominant-baseline="middle">10</text>
<line class="ld" x1="274" y1="176" x2="330" y2="120"/>
<text class="ts" x="75" y="18" text-anchor="middle" dominant-baseline="middle">原始数据（磁盘）</text>
<text class="ts" x="221" y="18" text-anchor="middle" dominant-baseline="middle">段内排好写回</text>
<rect class="bg" x="332" y="64" width="130" height="112"/>
<text class="ts" x="397" y="82" text-anchor="middle" dominant-baseline="middle">小顶堆，4 个数</text>
<rect class="b2" x="345" y="98" width="26" height="30"/>
<text class="tb" x="358" y="113" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="371" y="98" width="26" height="30"/>
<text class="tb" x="384" y="113" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="397" y="98" width="26" height="30"/>
<text class="tb" x="410" y="113" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b5" x="423" y="98" width="26" height="30"/>
<text class="tb" x="436" y="113" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="ts" x="397" y="150" text-anchor="middle" dominant-baseline="middle">每段只放最前面一个</text>
<line class="la" x1="464" y1="120" x2="500" y2="120" marker-end="url(#arr-a)"/>
<text class="ts" x="626" y="86" text-anchor="middle" dominant-baseline="middle">输出到磁盘</text>
<rect class="b2" x="504" y="105" width="34" height="30"/>
<text class="tb" x="521" y="120" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b3" x="538" y="105" width="34" height="30"/>
<text class="tb" x="555" y="120" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="572" y="105" width="34" height="30"/>
<text class="tb" x="589" y="120" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b5" x="606" y="105" width="34" height="30"/>
<text class="tb" x="623" y="120" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b2" x="640" y="105" width="34" height="30"/>
<text class="tb" x="657" y="120" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b5" x="674" y="105" width="34" height="30"/>
<text class="tb" x="691" y="120" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="t" x="730" y="120" text-anchor="middle" dominant-baseline="middle">…</text>
<text class="ta" x="626" y="156" text-anchor="middle" dominant-baseline="middle">取走 1，就从第二段补上 5</text>
</svg>
<figcaption>图 3：先切成 4 个有序段，再 4 路归并。堆里永远只有「段数」个元素，与总数据量无关</figcaption>
</figure>

1. 每次读入一段，在内存里排好，写回磁盘，得到若干**有序段**；
2. **多路归并**：每段取最前面的一个放进小顶堆，弹出最小的，再从它所在的段补一个。

```java
static int[] mergeRuns(List<int[]> runs) {
    PriorityQueue<int[]> heap = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));
    int total = 0;
    for (int r = 0; r < runs.size(); r++) {
        heap.add(new int[]{runs.get(r)[0], r, 0});       // {值, 来自哪一段, 段内下标}
        total += runs.get(r).length;
    }
    int[] out = new int[total];
    for (int i = 0; i < total; i++) {
        int[] top = heap.poll();
        out[i] = top[0];
        int[] run = runs.get(top[1]);
        int pos = top[2] + 1;
        if (pos < run.length) heap.add(new int[]{run[pos], top[1], pos});
    }
    return out;
}
```

瓶颈是磁盘读写的遍数，而不是比较次数。路数越多，遍数越少：

| 有序段数 | 2 路 | 10 路 | 100 路 |
| --- | --- | --- | --- |
| 100 | 7 遍 | 2 遍 | 1 遍 |

100 GB 数据、1 GB 内存：分成 100 段，每段配约 10 MB 的读缓冲，一次 100 路归并就完成。数据涨到 1 万段时，100 路也只要 2 遍。

## 深化：布隆过滤器为什么不能删除

删除一个 key，就要把它的 k 个位置清零。但这些位可能也被别的 key 用着，清掉之后，**明明加过的 key 会被判为不存在**，「否一定可靠」这个唯一的保证就没了。

实测：按 1% 误判率加入 1000 个数，直接清掉 0 的那几位，结果有 **7 个**其他的数跟着「消失」。

要支持删除，把每个位换成计数器，加入加 1、删除减 1，这叫计数布隆过滤器。用 4 位计数器，内存是原来的 4 倍。并且两条规矩要守住：

- 只能删**确实加过**的 key，否则会减掉别人的计数；
- 计数到上限后就不再加也不再减，宁可留下误判。

实际工程里更常见的是**定期重建**：每天用全量数据生成一个新的，切换过去，简单可靠。需要频繁删除时也可以考虑布谷鸟过滤器。

## 六、只要个数：HyperLogLog

统计一天有多少独立访客，不需要知道是谁。把每个 key 哈希成随机的比特串，观察开头连续有几个 0：出现「前 10 位都是 0」的概率是 1/1024，所以看到这种情况，大约已经有上千个不同的 key。单次观察很不稳定，就用哈希的前 14 位把 key 分到 16 384 个桶，各自记录最大值，再合起来取调和平均。

每桶 6 位，共 16384 × 6 / 8 = **12 KB**，理论标准误差 1.04 / √16384 ≈ **0.81%**，与基数大小几乎无关。用 20 批、每批 100 万个不同的数实测，均方根误差 0.87%，最差的一批偏了 2.27%。所以「误差 0.81%」是典型值，不是上限。Redis 的 `PFADD` / `PFCOUNT` 用的就是这个规模。

它还能**合并**：两天的桶逐个取最大值，就是两天合计的独立访客数，而直接把两天的数相加会重复计算。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 位图里写 `1 << i` | `int` 移位只看低 5 位，`1 << 35` 等于 8，标错位置 | `1L << (i & 63)` |
| 取最大的 k 个却用大顶堆 | 堆顶是最大值，不知道该淘汰谁 | 用小顶堆，堆顶是门槛 |
| 布隆过滤器超量使用 | 容量翻倍，误判率从 1% 涨到近 16% | 按峰值预估，监控已加入数量，超量重建 |
| 平均切分文件再各取前 k | 漏掉分散在各文件里的热点 | 按 key 的哈希切分 |
| 负数直接当位图下标 | 数组越界 | `v & 0xFFFFFFFFL` 转无符号，或整体加偏移 |
| 把 HyperLogLog 用于计费 | 1 万元可能差上百元 | 需要精确时用位图或去重表 |

## 自测题

> [!QUESTION] 40 亿个无符号 32 位整数，内存只有 10 MB，怎样找出一个没出现过的数？
> 分两遍。第一遍按高 16 位分成 65 536 个桶计数，用 8 字节计数器只要 512 KB。2³² ≈ 42.9 亿大于 40 亿，必有某个桶不足 65 536 个。第二遍只看这个桶，用 65 536 位（8 KB）的位图找出缺的低 16 位。

> [!QUESTION] 布隆过滤器返回「存在」和「不存在」，哪个可信？
> 「不存在」一定可信：只要加过，那几位一定是 1。「存在」可能是别的 key 凑出来的，按设计约有 1% 的概率是误判。

> [!QUESTION] 两个各 50 亿条 URL 的文件，内存 4 GB，怎样找出共同的 URL？
> 用同一个哈希函数把两个文件都分成 1000 片，相同的 URL 一定落在编号相同的片里。逐对处理：把 a 的第 i 片装进 `HashSet`，扫描 b 的第 i 片。允许少量误判时，可以用布隆过滤器装下 a，再扫一遍 b，但 50 亿个 key、1% 误判要约 6 GB，4 GB 放不下，要放宽误判率。

> [!QUESTION] 为什么取前 100 大时，100 万个数里只替换了不到 1000 次堆顶？
> 数据随机时，第 i 个数能进入前 100 的概率是 100/i，越往后越小。加起来约 100 × ln(1 000 000 / 100) ≈ 921 次。若数据恰好升序，则每个数都会替换，退化到 O(n log k)。

> [!QUESTION] 外部排序时，归并路数是不是越大越好？
> 不是。内存要分给每一路当读缓冲，路数太多，每路缓冲太小，顺序读就变成了随机读。通常让每路至少有几 MB，再算能支持多少路。
