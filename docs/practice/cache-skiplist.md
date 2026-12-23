---
level: 深入
tags: [LRU, LFU, LinkedHashMap, 跳表, Redis]
summary: 手写 O(1) 的 LRU 与 LFU 并逐步推演，实测扫描对 LRU 的伤害；再实现跳表，讲清它为什么期望 O(log n)、Redis 为什么选它。
---

# 缓存淘汰与跳表：LRU、LFU、SkipList

> [!ABSTRACT] 一句话版本
> - LRU = 哈希表（O(1) 找到节点）+ 双向链表（O(1) 移动和淘汰），`LinkedHashMap` 打开 accessOrder 就是现成的。
> - LRU 怕一次性的大扫描：实测热点命中率从接近 100% 降到 80.1%；LFU 按次数淘汰能挡住，但会留恋过去的热点。
> - 跳表用随机层高代替旋转，查找期望 O(log n)，最底层是有序链表，范围查询特别顺手，Redis 的有序集合就用它。

## 一、LRU：为什么需要两个结构

缓存满了要淘汰一个，LRU 选**最久没被用过**的。两个操作都要 O(1)：

- 按 key 找值：哈希表能做，但它不知道谁最久没用。
- 维护使用顺序：链表能做，但按 key 查找要 O(n)。

合起来：[哈希表](#/linear/hash)的 value 直接指向[链表](#/linear/linked-list)节点。为什么是**双向**？删除一个节点要改它前驱的 `next`，单向链表找前驱要从头走。

```java
int get(int key) {
    Node x = map.get(key);
    if (x == null) return -1;
    unlink(x);
    addFirst(x);
    return x.value;
}

void put(int key, int value) {
    Node x = map.get(key);
    if (x != null) {
        x.value = value;
        unlink(x);
        addFirst(x);
        return;
    }
    if (map.size() == capacity) {
        Node old = tail.prev;
        unlink(old);
        map.remove(old.key);         // 节点里必须存 key，否则这里删不掉哈希表的项
    }
    x = new Node();
    x.key = key;
    x.value = value;
    map.put(key, x);
    addFirst(x);
}
```

`unlink` 和 `addFirst` 各改固定的几个指针。头尾放两个**哨兵**节点，插入和删除就不用判断「是不是第一个 / 最后一个」：

```java
private void unlink(Node x) {
    x.prev.next = x.next;
    x.next.prev = x.prev;
}

private void addFirst(Node x) {
    x.prev = head;
    x.next = head.next;
    head.next.prev = x;
    head.next = x;
}
```

### LinkedHashMap 版

```java
static class LinkedLRU<K, V> extends LinkedHashMap<K, V> {
    final int capacity;

    LinkedLRU(int capacity) {
        super(16, 0.75f, true);          // 第三个参数 accessOrder = true：访问也会移动到末尾
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;        // 插入之后才调用，所以是 > 不是 >=
    }
}
```

注意它的方向和上面相反：最近用过的在**末尾**，最旧的在开头。工作中优先用现成的缓存库，手写是为了弄懂原理和应对面试。

## 二、LRU 怕扫描

有一批平时不用的数据被顺序读了一遍（全表扫描、批量导出），它们每个都是「最近用过」，会把真正的热点挤出去。用容量 100 的缓存做实验：每轮随机访问 80 个热点 key 共 400 次，再扫描 200 个只用一次的冷 key，共 200 轮，统计热点命中率：

| 策略 | 热点命中率 | 原因 |
| --- | --- | --- |
| LRU | 80.1% | 每次扫描后缓存里全是冷数据，80 个热点要重新加载 |
| LFU | 约 100% | 冷 key 只有 1 次，互相淘汰，动不了次数高的热点 |

更极端的情况是**循环扫描**：容量 100，循环访问 101 个 key，LRU 一次都不命中，因为每次要用的恰好是刚被淘汰的那个。

工程上的改良都是「新来的先观察」：MySQL InnoDB 的 Buffer Pool 把新页插到链表靠后约 3/8 处的位置，在 old 区停留够久后再被访问才进入 young 区；Redis 不维护全局链表，而是随机采样几个 key（默认 5 个），淘汰其中最久没用的，省内存但只是近似 LRU。

## 三、LFU：O(1) 的次数桶

LFU 淘汰**使用次数最少**的，次数相同时淘汰最久没用的。如果用堆，每次访问都要 O(log n) 调整。O(1) 的做法是按次数分桶，每个桶内按时间排序，再记一个 `minFreq`：

```java
private void touch(int key) {
    int f = freq.get(key);
    LinkedHashSet<Integer> bucket = buckets.get(f);
    bucket.remove(key);
    if (bucket.isEmpty() && f == minFreq) minFreq++;   // 这个 key 自己就去了 f + 1
    freq.put(key, f + 1);
    buckets.computeIfAbsent(f + 1, k -> new LinkedHashSet<>()).add(key);
}
```

关键是 `minFreq` 怎么维护，只有两种变化：

- 访问一个 key：它从次数 f 移到 f+1。如果它是最小桶里的最后一个，最小值就变成 f+1，**因为它自己就在那里**，不需要往后搜。
- 放入新 key：次数一定是 1，所以 `minFreq = 1`。

<figure class="fig">
<svg viewBox="0 0 760 190" class="dg" role="img" aria-label="图 1：LFU 的次数桶：依次访问后 1 用了 3 次、2 用了 2 次、3 用了 1 次，put(4) 淘汰次数为 1 的 3">
<text class="tb" x="20" y="24">put(4) 之前，minFreq = 1</text>
<rect class="b3" x="20" y="40" width="84" height="36"/>
<text class="t" x="62" y="58" text-anchor="middle" dominant-baseline="middle">次数 1</text>
<line class="l" x1="104" y1="58" x2="136" y2="58" marker-end="url(#arr)"/>
<rect class="b4" x="138" y="40" width="60" height="36"/>
<text class="tb" x="168" y="58" text-anchor="middle" dominant-baseline="middle">key 3</text>
<rect class="b" x="20" y="88" width="84" height="36"/>
<text class="t" x="62" y="106" text-anchor="middle" dominant-baseline="middle">次数 2</text>
<line class="l" x1="104" y1="106" x2="136" y2="106" marker-end="url(#arr)"/>
<rect class="b1" x="138" y="88" width="60" height="36"/>
<text class="tb" x="168" y="106" text-anchor="middle" dominant-baseline="middle">key 2</text>
<rect class="b" x="20" y="136" width="84" height="36"/>
<text class="t" x="62" y="154" text-anchor="middle" dominant-baseline="middle">次数 3</text>
<line class="l" x1="104" y1="154" x2="136" y2="154" marker-end="url(#arr)"/>
<rect class="b1" x="138" y="136" width="60" height="36"/>
<text class="tb" x="168" y="154" text-anchor="middle" dominant-baseline="middle">key 1</text>
<text class="tb" x="400" y="24">put(4)、get(4) 之后，minFreq = 2</text>
<rect class="b" x="400" y="40" width="84" height="36"/>
<text class="t" x="442" y="58" text-anchor="middle" dominant-baseline="middle">次数 1</text>
<text class="ts" x="504" y="62">空</text>
<rect class="b3" x="400" y="88" width="84" height="36"/>
<text class="t" x="442" y="106" text-anchor="middle" dominant-baseline="middle">次数 2</text>
<line class="l" x1="484" y1="106" x2="516" y2="106" marker-end="url(#arr)"/>
<rect class="b4" x="518" y="88" width="60" height="36"/>
<text class="tb" x="548" y="106" text-anchor="middle" dominant-baseline="middle">key 2</text>
<rect class="b1" x="586" y="88" width="60" height="36"/>
<text class="tb" x="616" y="106" text-anchor="middle" dominant-baseline="middle">key 4</text>
<rect class="b" x="400" y="136" width="84" height="36"/>
<text class="t" x="442" y="154" text-anchor="middle" dominant-baseline="middle">次数 3</text>
<line class="l" x1="484" y1="154" x2="516" y2="154" marker-end="url(#arr)"/>
<rect class="b1" x="518" y="136" width="60" height="36"/>
<text class="tb" x="548" y="154" text-anchor="middle" dominant-baseline="middle">key 1</text>
</svg>
<figcaption>图 1：容量 3 的 LFU。左：1 被访问 3 次、2 为 2 次、3 为 1 次。右：put(4) 淘汰次数为 1 的 3，get(4) 后 2 和 4 同为 2 次，下一个被淘汰的是桶里排在前面的 2</figcaption>
</figure>

LFU 的弱点是历史包袱：上个月很热、现在没人用的 key 次数很高，迟迟不走；新 key 只有 1 次，刚来就容易被淘汰。常见办法是让次数随时间衰减，Redis 的 LFU 和 Caffeine 的 W-TinyLFU 都这样做。

## 四、跳表：给有序链表加快速通道

有序链表插入方便，但查找要 O(n)，因为无法[二分](#/sort/binary-search)。跳表的办法是抽一部分节点建上层链表，上层走大步，下层走小步：

<figure class="fig">
<svg viewBox="0 0 760 270" class="dg" role="img" aria-label="图 2：十个元素、四层的跳表，查找 19 的路径：6、9、17、19，共比较 6 次">
<text class="ts" x="8" y="64">L4</text>
<line class="la" x1="88" y1="59" x2="179" y2="59" marker-end="url(#arr-a)"/>
<rect class="b" x="53" y="44" width="34" height="30"/>
<text class="tb" x="70" y="59" text-anchor="middle" dominant-baseline="middle">头</text>
<rect class="b2" x="181" y="44" width="34" height="30"/>
<text class="tb" x="198" y="59" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="ts" x="8" y="116">L3</text>
<line class="l" x1="88" y1="111" x2="179" y2="111" marker-end="url(#arr)"/>
<line class="l" x1="216" y1="111" x2="627" y2="111" marker-end="url(#arr)"/>
<rect class="b" x="53" y="96" width="34" height="30"/>
<text class="tb" x="70" y="111" text-anchor="middle" dominant-baseline="middle">头</text>
<rect class="b2" x="181" y="96" width="34" height="30"/>
<text class="tb" x="198" y="111" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="629" y="96" width="34" height="30"/>
<text class="tb" x="646" y="111" text-anchor="middle" dominant-baseline="middle">25</text>
<text class="ts" x="8" y="168">L2</text>
<line class="l" x1="88" y1="163" x2="179" y2="163" marker-end="url(#arr)"/>
<line class="la" x1="216" y1="163" x2="307" y2="163" marker-end="url(#arr-a)"/>
<line class="la" x1="344" y1="163" x2="435" y2="163" marker-end="url(#arr-a)"/>
<line class="l" x1="472" y1="163" x2="627" y2="163" marker-end="url(#arr)"/>
<rect class="b" x="53" y="148" width="34" height="30"/>
<text class="tb" x="70" y="163" text-anchor="middle" dominant-baseline="middle">头</text>
<rect class="b2" x="181" y="148" width="34" height="30"/>
<text class="tb" x="198" y="163" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="309" y="148" width="34" height="30"/>
<text class="tb" x="326" y="163" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b2" x="437" y="148" width="34" height="30"/>
<text class="tb" x="454" y="163" text-anchor="middle" dominant-baseline="middle">17</text>
<rect class="b" x="629" y="148" width="34" height="30"/>
<text class="tb" x="646" y="163" text-anchor="middle" dominant-baseline="middle">25</text>
<text class="ts" x="8" y="220">L1</text>
<line class="l" x1="88" y1="215" x2="115" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="152" y1="215" x2="179" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="216" y1="215" x2="243" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="280" y1="215" x2="307" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="344" y1="215" x2="371" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="408" y1="215" x2="435" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="472" y1="215" x2="499" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="536" y1="215" x2="563" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="600" y1="215" x2="627" y2="215" marker-end="url(#arr)"/>
<line class="l" x1="664" y1="215" x2="691" y2="215" marker-end="url(#arr)"/>
<rect class="b" x="53" y="200" width="34" height="30"/>
<text class="tb" x="70" y="215" text-anchor="middle" dominant-baseline="middle">头</text>
<rect class="b" x="117" y="200" width="34" height="30"/>
<text class="tb" x="134" y="215" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b" x="181" y="200" width="34" height="30"/>
<text class="tb" x="198" y="215" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b" x="245" y="200" width="34" height="30"/>
<text class="tb" x="262" y="215" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b" x="309" y="200" width="34" height="30"/>
<text class="tb" x="326" y="215" text-anchor="middle" dominant-baseline="middle">9</text>
<rect class="b" x="373" y="200" width="34" height="30"/>
<text class="tb" x="390" y="215" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b2" x="437" y="200" width="34" height="30"/>
<text class="tb" x="454" y="215" text-anchor="middle" dominant-baseline="middle">17</text>
<rect class="b2" x="501" y="200" width="34" height="30"/>
<text class="tb" x="518" y="215" text-anchor="middle" dominant-baseline="middle">19</text>
<rect class="b" x="565" y="200" width="34" height="30"/>
<text class="tb" x="582" y="215" text-anchor="middle" dominant-baseline="middle">21</text>
<rect class="b" x="629" y="200" width="34" height="30"/>
<text class="tb" x="646" y="215" text-anchor="middle" dominant-baseline="middle">25</text>
<rect class="b" x="693" y="200" width="34" height="30"/>
<text class="tb" x="710" y="215" text-anchor="middle" dominant-baseline="middle">26</text>
<line class="la" x1="472" y1="215" x2="499" y2="215" marker-end="url(#arr-a)"/>
<line class="la" x1="198" y1="74" x2="198" y2="96"/>
<line class="la" x1="198" y1="126" x2="198" y2="148"/>
<line class="la" x1="454" y1="178" x2="454" y2="200"/>
<text class="ts" x="198" y="38" text-anchor="middle">第 1 次</text>
<text class="ts" x="646" y="90" text-anchor="middle">第 2 次</text>
<text class="ts" x="326" y="142" text-anchor="middle">第 3 次</text>
<text class="ts" x="454" y="142" text-anchor="middle">第 4 次</text>
<text class="ts" x="646" y="142" text-anchor="middle">第 5 次</text>
<text class="ts" x="518" y="194" text-anchor="middle">第 6 次</text>
<text class="ts" x="70" y="256">比较规则：右边的 key 小于 19 就向右，否则下降一层</text>
</svg>
<figcaption>图 2：在 4 层跳表里查 19。紫色是走过的路，绿色是停留过的节点，圆圈是 6 次比较的先后；沿最底层顺序找则要比较 7 次</figcaption>
</figure>

```java
Integer get(int key) {
    Node x = head;
    for (int i = level - 1; i >= 0; i--) {
        while (x.next[i] != null && less(x.next[i], key)) x = x.next[i];   // 右边还小就往右
    }                                                                      // 否则下降一层
    x = x.next[0];
    return x != null && x.key == key ? x.value : null;
}
```

每层的不变量是：`x.key < key`，且 x 是这一层目前走到的最靠右的位置。降到最底层后，`x.next[0]` 就是第一个 ≥ key 的节点。

插入时先找到每一层的前驱，再**抛硬币**决定新节点有几层，然后逐层做普通的链表插入：

```java
static int randomLevel(double p, Random r) {
    int lv = 1;
    while (lv < MAX_LEVEL && r.nextDouble() < p) lv++;
    return lv;
}

void put(int key, int value) {
    Node[] prev = findPrev(key);              // 每一层里最后一个小于 key 的节点
    Node x = prev[0].next[0];
    if (x != null && x.key == key) {
        x.value = value;
        return;
    }
    int lv = levels.applyAsInt(key);          // 默认就是上面的 randomLevel
    level = Math.max(level, lv);
    x = new Node(key, value, lv);
    for (int i = 0; i < lv; i++) {            // 在它出现的每一层做一次链表插入
        x.next[i] = prev[i].next[i];
        prev[i].next[i] = x;
    }
    size++;
}
```

### 为什么期望是 O(log n)

以概率 p 升一层，第 i 层大约有 n·pⁱ⁻¹ 个节点，所以约 log₁/ₚ n 层之后只剩一两个。把查找路径**倒着**看：从目标往回走，每一步节点有 p 的概率能往上升一层，否则只能往左一格，所以每升一层平均走 1/p 步。总步数约为 (1/p) · log₁/ₚ n。

每个节点的平均指针数是 1 + p + p² + … = 1/(1−p)。10 万个元素、随机查 10 万次的实测：

| p | 平均指针数（理论 / 实测） | 平均比较次数（理论 / 实测） | 最高层 |
| --- | --- | --- | --- |
| 1/2 | 2 / 2.00 | 33.2 / 30.3 | 16 |
| 1/4 | 1.33 / 1.33 | 33.2 / 30.8 | 11 |

p = 1/4 的比较次数几乎不变，指针少了三分之一，所以 Redis 用的是 1/4。最坏情况（所有节点都是一层）仍是 O(n)，但概率极小，而且层高由随机数决定，构造特殊的输入顺序无法触发它。

## 例子：LRU 逐步推演

容量 3，链表从最新到最旧：

| 操作 | 返回 | 链表 | 说明 |
| --- | --- | --- | --- |
| put 1、2、3 | — | 3, 2, 1 | 新节点插在头部 |
| get(1) | 10 | 1, 3, 2 | 1 移到头部 |
| put(4, 40) | — | 4, 1, 3 | 满了，淘汰尾部的 2 |
| get(2) | −1 | 4, 1, 3 | 没命中，顺序不变 |
| put(3, 33) | — | 3, 4, 1 | 更新也算访问 |
| put(5, 50) | — | 5, 3, 4 | 淘汰 1 |

<figure class="fig">
<svg viewBox="0 0 760 236" class="dg" role="img" aria-label="图 3：容量 3 的 LRU 在 get(1) 和 put(4) 前后的双向链表，淘汰的是尾部的 2">
<text class="ts" x="20" y="60">放入 1、2、3 之后</text>
<rect class="bg" x="190" y="40" width="66" height="32"/>
<text class="ts" x="223" y="56" text-anchor="middle" dominant-baseline="middle">head</text>
<line class="l" x1="258" y1="56" x2="288" y2="56" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b" x="290" y="40" width="66" height="32"/>
<text class="tb" x="323" y="56" text-anchor="middle" dominant-baseline="middle">3 : 30</text>
<line class="l" x1="358" y1="56" x2="388" y2="56" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b" x="390" y="40" width="66" height="32"/>
<text class="tb" x="423" y="56" text-anchor="middle" dominant-baseline="middle">2 : 20</text>
<line class="l" x1="458" y1="56" x2="488" y2="56" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b2" x="490" y="40" width="66" height="32"/>
<text class="tb" x="523" y="56" text-anchor="middle" dominant-baseline="middle">1 : 10</text>
<line class="l" x1="558" y1="56" x2="588" y2="56" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="bg" x="590" y="40" width="66" height="32"/>
<text class="ts" x="623" y="56" text-anchor="middle" dominant-baseline="middle">tail</text>
<text class="ts" x="20" y="134">get(1) 之后</text>
<rect class="bg" x="190" y="114" width="66" height="32"/>
<text class="ts" x="223" y="130" text-anchor="middle" dominant-baseline="middle">head</text>
<line class="l" x1="258" y1="130" x2="288" y2="130" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b2" x="290" y="114" width="66" height="32"/>
<text class="tb" x="323" y="130" text-anchor="middle" dominant-baseline="middle">1 : 10</text>
<line class="l" x1="358" y1="130" x2="388" y2="130" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b" x="390" y="114" width="66" height="32"/>
<text class="tb" x="423" y="130" text-anchor="middle" dominant-baseline="middle">3 : 30</text>
<line class="l" x1="458" y1="130" x2="488" y2="130" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b4" x="490" y="114" width="66" height="32"/>
<text class="tb" x="523" y="130" text-anchor="middle" dominant-baseline="middle">2 : 20</text>
<line class="l" x1="558" y1="130" x2="588" y2="130" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="bg" x="590" y="114" width="66" height="32"/>
<text class="ts" x="623" y="130" text-anchor="middle" dominant-baseline="middle">tail</text>
<text class="ts" x="20" y="208">put(4, 40) 之后</text>
<rect class="bg" x="190" y="188" width="66" height="32"/>
<text class="ts" x="223" y="204" text-anchor="middle" dominant-baseline="middle">head</text>
<line class="l" x1="258" y1="204" x2="288" y2="204" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b2" x="290" y="188" width="66" height="32"/>
<text class="tb" x="323" y="204" text-anchor="middle" dominant-baseline="middle">4 : 40</text>
<line class="l" x1="358" y1="204" x2="388" y2="204" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b" x="390" y="188" width="66" height="32"/>
<text class="tb" x="423" y="204" text-anchor="middle" dominant-baseline="middle">1 : 10</text>
<line class="l" x1="458" y1="204" x2="488" y2="204" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="b" x="490" y="188" width="66" height="32"/>
<text class="tb" x="523" y="204" text-anchor="middle" dominant-baseline="middle">3 : 30</text>
<line class="l" x1="558" y1="204" x2="588" y2="204" marker-start="url(#arr)" marker-end="url(#arr)"/>
<rect class="bg" x="590" y="188" width="66" height="32"/>
<text class="ts" x="623" y="204" text-anchor="middle" dominant-baseline="middle">tail</text>
<text class="ts" x="323" y="24" text-anchor="middle">最新</text>
<text class="ts" x="523" y="24" text-anchor="middle">最旧</text>
<text class="ts" x="676" y="134">2 将被淘汰</text>
</svg>
<figcaption>图 3：容量 3 的双向链表。get(1) 把节点 1 摘下来插到最前；put(4) 时容量已满，淘汰 tail 前面的 2</figcaption>
</figure>

## 深化：Redis 的有序集合为什么用跳表

有序集合需要：按分数范围取一段、查某个成员的排名、频繁增删。对比几种候选：

| 结构 | 查找 / 插入 | 范围查询 | 代价 |
| --- | --- | --- | --- |
| [红黑树](#/tree/red-black) | O(log n)，最坏也是 | 定位后做中序遍历，要在树上来回走 | 旋转与变色，代码复杂 |
| [B+ 树](#/tree/b-tree) | O(log n) | 叶子相连，很快 | 为磁盘页设计，内存中分裂合并偏重 |
| 哈希表 | O(1) | 不支持 | 没有顺序 |
| 跳表 | 期望 O(log n) | 定位后沿最底层往右走 | 每节点平均 1.33 个指针（p = 1/4） |

跳表胜在**简单**：插入删除只改相邻指针，没有全局调整。Redis 还在每个指针上记了跨过的节点数（span），查找时一路累加就得到排名，O(log n)。实际的有序集合是**跳表 + 哈希表**两份索引：按分数走跳表，按成员查分数走哈希表；元素很少时则用紧凑的连续内存编码。具体阈值与最大层数以所用 Redis 版本源码为准。

Java 里对应的是 `ConcurrentSkipListMap`：插入只涉及局部指针，容易用 CAS 做成并发安全，而红黑树的旋转会牵动多个节点。

> [!IMPORTANT] LRU 的 get 也是写操作
> 它会移动链表节点，所以不能用「读锁」保护 get，两个线程同时 get 就可能改坏指针。只把哈希表换成 `ConcurrentHashMap` 也不够，因为哈希表与链表要一起改。简单做法是整个方法加互斥锁；并发高时按 key 分段，每段一个独立的 LRU，代价是淘汰只在段内精确。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 链表节点不存 key | 淘汰尾节点时，不知道该从哈希表删谁 | 节点同时存 key 和 value |
| put 已有的 key 时直接新建节点 | 链表里出现两个相同 key，顺序和容量都错 | 先查哈希表，存在就更新并移到头部 |
| `removeEldestEntry` 写成 `size() >= capacity` | 它在插入**之后**调用，实际只能存 capacity − 1 个 | 用 `>` |
| `LinkedHashMap` 没传 `accessOrder = true` | 变成按插入顺序淘汰（FIFO） | 用三个参数的构造器 |
| 遍历 accessOrder 的 map 时调用 `get` | 抛 `ConcurrentModificationException` | 直接遍历 `entrySet` 取值 |

## 自测题

> [!QUESTION] LRU 为什么要用双向链表？
> 命中后要把中间的节点摘下来，需要改前驱的 `next`。双向链表能 O(1) 拿到前驱；单向链表要从头找，get 就变成 O(n)。

> [!QUESTION] 容量 100 的 LRU，循环访问 101 个 key，命中率是多少？改成 100 个呢？
> 101 个时是 0：访问第 101 个会淘汰第 1 个，而下一个正好要用第 1 个，如此循环。100 个时除第一轮外全部命中。

> [!QUESTION] LFU 里，访问后最小桶空了，为什么 `minFreq` 直接加 1，不用找下一个非空桶？
> 刚被访问的 key 从次数 f 移到了 f+1，所以 f+1 的桶一定非空，而且没有比它更小的了。

> [!QUESTION] 图 2 的跳表里查 19 比较了哪几次？
> L4 与 6 比，向右；L3 与 25 比，下降；L2 与 9、17 比，向右两次，再与 25 比，下降；L1 与 19 比，不小于，停下。共 6 次，然后判断相等。

> [!QUESTION] 跳表和红黑树的最坏复杂度一样吗？
> 不一样。红黑树最坏 O(log n)，由结构保证；跳表最坏 O(n)，O(log n) 是对随机层高的期望。元素很多时，明显偏离期望的概率非常小。
