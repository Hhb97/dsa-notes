---
level: 进阶
tags: [哈希表, HashMap, 哈希冲突, 扩容, 开放寻址, equals与hashCode]
summary: 从哈希值算到桶下标，讲清扰动、链地址法与开放寻址、扩容拆分和树化阈值，最后手写一个与 java.util.HashMap 行为一致的小哈希表。
---

# 哈希表：冲突、扩容与设计

> [!ABSTRACT] 一句话版本
> - 哈希表 = 数组 + 哈希函数：把 key 算成下标，平均 O(1) 查找；冲突不可避免，设计的重点全在**怎么处理冲突**。
> - 容量取 2 的幂，下标就能用 `hash & (n - 1)` 计算，扩容时每个节点只有「留在原位」和「加 oldCap」两种去向。
> - 重写 `equals` 必须同时重写 `hashCode`，而且作为 key 的字段放进去之后不能再改。

## 一、从 key 到下标

在 100 万个用户里按名字找人，数组要逐个比较，排序后二分约 20 次。哈希表把名字算成一个整数，再映射成数组下标，平均只需比较一两次。分两步：

1. `hashCode()` 把 key 变成 32 位整数；
2. 把这个整数压缩到 `[0, 容量)`。

第二步最直接的是取模。`HashMap` 把容量限定为 2 的幂，改用位运算：n = 16 时，n − 1 = 15 = `1111`，`hash & 15` 就是取最低 4 位。它有两个好处：比除法快；负数也没问题，`-7 % 16 = -7` 会越界，而 `-7 & 15 = 9`。

前提必须是 2 的幂。如果容量是 10，10 − 1 = 9 = `1001`，`hash & 9` 只可能是 0、1、8、9，其余 6 个桶永远空着。

代价是**只看低位**。用户 ID 若恰好都是 65536 的倍数，低 16 位全是 0，会全部挤进 0 号桶。所以 `HashMap` 先把高 16 位叠加到低位：

```java
static int spread(Object key) {
    if (key == null) return 0;            // null 固定放 0 号桶
    int h = key.hashCode();
    return h ^ (h >>> 16);
}
```

<figure class="fig">
<svg viewBox="0 0 760 182" class="dg" role="img" aria-label="图 1：java 的 hashCode 0x0031AA22 与右移 16 位后的结果异或得到 0x0031AA13">
<text class="ts" x="20" y="37">h = "java".hashCode()</text>
<rect class="b1" x="210" y="14" width="46" height="36"/>
<rect class="b1" x="256" y="14" width="46" height="36"/>
<rect class="b1" x="302" y="14" width="46" height="36"/>
<rect class="b1" x="348" y="14" width="46" height="36"/>
<rect class="b" x="394" y="14" width="46" height="36"/>
<rect class="b" x="440" y="14" width="46" height="36"/>
<rect class="b" x="486" y="14" width="46" height="36"/>
<rect class="b4" x="532" y="14" width="46" height="36"/>
<text class="tb" x="233" y="32" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="279" y="32" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="325" y="32" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="371" y="32" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="417" y="32" text-anchor="middle" dominant-baseline="middle">A</text>
<text class="tb" x="463" y="32" text-anchor="middle" dominant-baseline="middle">A</text>
<text class="tb" x="509" y="32" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="555" y="32" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ts" x="20" y="85">h &gt;&gt;&gt; 16</text>
<rect class="b1" x="210" y="62" width="46" height="36"/>
<rect class="b1" x="256" y="62" width="46" height="36"/>
<rect class="b1" x="302" y="62" width="46" height="36"/>
<rect class="b1" x="348" y="62" width="46" height="36"/>
<rect class="b" x="394" y="62" width="46" height="36"/>
<rect class="b" x="440" y="62" width="46" height="36"/>
<rect class="b" x="486" y="62" width="46" height="36"/>
<rect class="b3" x="532" y="62" width="46" height="36"/>
<text class="tb" x="233" y="80" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="279" y="80" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="325" y="80" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="371" y="80" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="417" y="80" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="463" y="80" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="509" y="80" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="555" y="80" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="20" y="141">h ^ (h &gt;&gt;&gt; 16)</text>
<rect class="b1" x="210" y="118" width="46" height="36"/>
<rect class="b1" x="256" y="118" width="46" height="36"/>
<rect class="b1" x="302" y="118" width="46" height="36"/>
<rect class="b1" x="348" y="118" width="46" height="36"/>
<rect class="b" x="394" y="118" width="46" height="36"/>
<rect class="b" x="440" y="118" width="46" height="36"/>
<rect class="b" x="486" y="118" width="46" height="36"/>
<rect class="b2" x="532" y="118" width="46" height="36"/>
<text class="tb" x="233" y="136" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="279" y="136" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="tb" x="325" y="136" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="371" y="136" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="417" y="136" text-anchor="middle" dominant-baseline="middle">A</text>
<text class="tb" x="463" y="136" text-anchor="middle" dominant-baseline="middle">A</text>
<text class="tb" x="509" y="136" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="555" y="136" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="l" x1="210" y1="108" x2="578" y2="108"/>
<text class="ts" x="600" y="37">直接取：2 号桶</text>
<text class="ts" x="600" y="141">扰动后：3 号桶</text>
<text class="ts" x="302" y="174" text-anchor="middle">高 16 位（蓝色）</text>
<text class="ts" x="486" y="174" text-anchor="middle">低 16 位</text>
</svg>
<figcaption>图 1："java" 的哈希值按 4 位一格：高 16 位 0031 右移后叠到低 16 位，末位从 2 变成 3，桶号随之改变</figcaption>
</figure>

`"java"` 的哈希值是 3254818，即 `0x31AA22`。直接取低 4 位是 2；叠加高位 `0x31` 后末位 2 ^ 1 = 3。再看 65536、131072、…、8 × 65536 这 8 个整数：不扰动时全在 0 号桶，扰动后分别落在 1～8 号桶。用异或而不是与、或，是因为 `&` 会让结果偏向 0，`|` 偏向 1，异或能保持均匀。

## 二、冲突：两种解法

key 的数量远多于桶，不同 key 落进同一个桶不可避免，甚至完整哈希值都可能相同：`"Aa"` 和 `"BB"` 的 `hashCode` 都是 2112。

| 对比 | 链地址法 | 开放寻址（线性探测） |
| --- | --- | --- |
| 冲突后 | 挂到桶后面的链表 | 往后找下一个空槽，数据全在一个数组里 |
| 装填因子 | 可以超过 1 | 必须小于 1，超过 0.7～0.8 后明显变慢 |
| 删除 | 摘掉链表节点 | 不能直接置空，要打标记或重新整理 |
| 缓存 | 要跳到各个节点 | 连续访问，友好 |
| 额外内存 | 每个节点有对象头和指针 | 没有节点，但要留出空槽 |
| 例子 | `HashMap` | `ThreadLocal` 内部的 `ThreadLocalMap`、`IdentityHashMap` |

装填因子 α = 元素数 / 容量。链地址法一次未命中的查找，平均要看 α 个节点，α = 0.75 时不到 1 个，所以平均 O(1)；最坏是所有 key 进同一个桶，退化成 O(n) 的链表。

## 三、扩容：节点只有两个去处

元素越多链越长，`HashMap` 在元素数**超过** `容量 × 0.75` 时把容量翻倍。0.75 是时间和空间的折中：调低则冲突少但空桶多，调高则相反。

翻倍后要重新计算每个节点的下标，不过容量从 16 变 32，掩码从 `01111` 变 `11111`，**只多看了一位**：这一位是 0，下标不变；是 1，下标加 16。

<figure class="fig">
<svg viewBox="0 0 760 214" class="dg" role="img" aria-label="图 2：容量 16 的 5 号桶里 5 21 37 53，扩容到 32 后 5 与 37 留在 5 号桶，21 与 53 去 21 号桶">
<text class="th" x="20" y="22">容量 16</text>
<text class="ts" x="20" y="56">5 号桶</text>
<rect class="b1" x="130" y="34" width="70" height="34"/>
<text class="tb" x="165" y="51" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="l" x1="202" y1="51" x2="234" y2="51" marker-end="url(#arr)"/>
<rect class="b3" x="240" y="34" width="70" height="34"/>
<text class="tb" x="275" y="51" text-anchor="middle" dominant-baseline="middle">21</text>
<line class="l" x1="312" y1="51" x2="344" y2="51" marker-end="url(#arr)"/>
<rect class="b1" x="350" y="34" width="70" height="34"/>
<text class="tb" x="385" y="51" text-anchor="middle" dominant-baseline="middle">37</text>
<line class="l" x1="422" y1="51" x2="454" y2="51" marker-end="url(#arr)"/>
<rect class="b3" x="460" y="34" width="70" height="34"/>
<text class="tb" x="495" y="51" text-anchor="middle" dominant-baseline="middle">53</text>
<text class="tm" x="165" y="86" text-anchor="middle">000101</text>
<text class="tm" x="275" y="86" text-anchor="middle">010101</text>
<text class="tm" x="385" y="86" text-anchor="middle">100101</text>
<text class="tm" x="495" y="86" text-anchor="middle">110101</text>
<text class="ts" x="590" y="86">第 5 位：0 1 0 1</text>
<text class="th" x="20" y="120">容量 32</text>
<text class="ts" x="20" y="154">5 号桶</text>
<rect class="b1" x="130" y="132" width="70" height="34"/>
<text class="tb" x="165" y="149" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="l" x1="202" y1="149" x2="234" y2="149" marker-end="url(#arr)"/>
<rect class="b1" x="240" y="132" width="70" height="34"/>
<text class="tb" x="275" y="149" text-anchor="middle" dominant-baseline="middle">37</text>
<text class="ts" x="20" y="196">21 号桶</text>
<rect class="b3" x="130" y="174" width="70" height="34"/>
<text class="tb" x="165" y="191" text-anchor="middle" dominant-baseline="middle">21</text>
<line class="l" x1="202" y1="191" x2="234" y2="191" marker-end="url(#arr)"/>
<rect class="b3" x="240" y="174" width="70" height="34"/>
<text class="tb" x="275" y="191" text-anchor="middle" dominant-baseline="middle">53</text>
<text class="ts" x="370" y="154">hash &amp; 16 == 0 → 原下标 5</text>
<text class="ts" x="370" y="196">hash &amp; 16 != 0 → 5 + 16 = 21</text>
</svg>
<figcaption>图 2：只看 hash 的第 5 位（值为 16 的那一位）：橙色为 1，搬到 5 + 16 = 21；蓝色为 0，留在原桶</figcaption>
</figure>

所以不必重新取模，用 `hash & oldCap` 把一条链拆成两条即可：

```java
for (Node<K, V> e = old[j]; e != null; e = e.next) {
    if ((e.hash & oldCap) == 0) loTail = loTail.next = e;
    else hiTail = hiTail.next = e;
}
loTail.next = hiTail.next = null;         // 断开旧指针，否则两条链会串在一起
table[j] = lo.next;
table[j + oldCap] = hi.next;
```

尾插法保持了原有顺序。JDK 7 及以前用头插法，顺序会反转，两个线程同时扩容时可能形成环，造成死循环。JDK 8 改掉了这个问题，但 `HashMap` 仍不是线程安全的，并发下会丢数据，要用 `ConcurrentHashMap`。

> [!TIP] 预估容量要除以 0.75
> 要放 100 个元素，`new HashMap<>(100)` 的容量是 128，阈值 96，放第 97 个时仍会扩容。应写 `new HashMap<>(134)`，100 / 0.75 ≈ 133.3，向上取整后容量为 256，不再扩容。JDK 19 起可以直接用 `HashMap.newHashMap(100)`。

## 四、树化：8、6 和 64

哈希值分布很差时，链表会很长。JDK 8 起，长链会转成[红黑树](#/tree/red-black)，单桶最坏从 O(n) 降到 O(log n)（key 实现 `Comparable` 时效果最好）。

| 阈值 | 含义 |
| --- | --- |
| `TREEIFY_THRESHOLD = 8` | 桶里已有 8 个节点，再插入第 9 个时尝试树化 |
| `MIN_TREEIFY_CAPACITY = 64` | 容量不到 64 时不树化，改为扩容 |
| `UNTREEIFY_THRESHOLD = 6` | 扩容拆分后，某一半不超过 6 个就退回链表 |

三个数字各有理由：

- **为什么是 8**：哈希值随机时，桶中节点数近似服从 λ = 0.5 的泊松分布，恰好 8 个的概率约为 0.00000006。正常情况几乎不会树化，它是防止恶意或糟糕哈希的保险。树节点更大，平时用它不划算。
- **为什么退化是 6**：留出间隔，避免节点数在 8 附近来回时反复转换。
- **为什么要 64**：表很小时，链长多半是桶太少造成的，先扩容更有效。

用反射观察 JDK 17：往默认容量的 `HashMap` 里放哈希值全相同的 key，第 9 个时容量变 32，第 10 个时变 64，第 11 个才真正变成树。另外，**删除**时退化不是数到 6 才发生，而是看根节点附近是否缺子节点，具体以所用 JDK 版本源码为准。

## 五、equals 与 hashCode 的契约

查找时先比哈希值，再用 `equals` 确认。因此契约是：**`equals` 相等的两个对象，`hashCode` 必须相等**；反过来不要求。

只重写 `equals`：

```java
static class PointWrong {
    final int x, y;

    PointWrong(int x, int y) { this.x = x; this.y = y; }

    @Override
    public boolean equals(Object o) {
        return o instanceof PointWrong p && p.x == x && p.y == y;
    }
}
```

```java
bad.add(new PointWrong(1, 2));
assert new PointWrong(1, 2).equals(new PointWrong(1, 2));
assert !bad.contains(new PointWrong(1, 2));   // 明明相等，却说不存在
bad.add(new PointWrong(1, 2));
assert bad.size() == 2;                       // Set 里出现了两个「相等」的元素
```

两个对象用的是 `Object` 默认的 `hashCode`，值几乎总是不同，根本走不到 `equals` 那一步。最省事的正确做法是 `record Point(int x, int y) { }`，编译器会同时生成两个方法。

**可变对象当 key** 同样危险：

```java
MutablePoint key = new MutablePoint(1, 2);
map.put(key, "A");
key.x = 5;                                    // 哈希值变了，节点还在原来的桶里
assert map.get(key) == null && map.get(new MutablePoint(1, 2)) == null && map.size() == 1;
```

用新值找，哈希值与节点里保存的旧哈希对不上；用旧值找，哈希对得上但 `equals` 不等。这条数据再也取不出来，却一直占着内存。

## 六、手写一个小哈希表

把前面几节拼起来。节点里缓存 `hash`，比较时先比整数，扩容时也不用重算：

```java
V get(K key) {
    int hash = spread(key);
    for (Node<K, V> e = table[indexFor(hash, table.length)]; e != null; e = e.next) {
        if (e.hash == hash && Objects.equals(e.key, key)) return e.value;
    }
    return null;
}

V put(K key, V value) {
    int hash = spread(key), i = indexFor(hash, table.length);
    Node<K, V> tail = null;
    for (Node<K, V> e = table[i]; e != null; e = e.next) {
        if (e.hash == hash && Objects.equals(e.key, key)) {
            V old = e.value;              // key 已存在：覆盖并返回旧值
            e.value = value;
            return old;
        }
        tail = e;
    }
    Node<K, V> node = new Node<>(hash, key, value);
    if (tail == null) table[i] = node;
    else tail.next = node;
    if (++size > table.length * 3 / 4) resize();
    return null;
}
```

完整代码在 `code/linear/hash.java`，用固定随机种子做了 40 万次 `put / get / remove`（含 null 键），每一步的返回值都与 `java.util.HashMap` 相同。

## 例子：放 7 个键，看一次扩容

容量 8，阈值 8 × 0.75 = 6。依次放入 1、9、17、4、12、6。小整数的高 16 位是 0，扰动不改变它们，下标就是 `key & 7`。放第 7 个键 25 时，它先挂到 1 号桶末尾，元素数 7 > 6，触发扩容：

| 旧桶（容量 8） | 链表 | key & 8 | 新桶（容量 16） |
| --- | --- | --- | --- |
| 1 | 1 → 9 → 17 → 25 | 0、8、0、8 | 1 号：1 → 17；9 号：9 → 25 |
| 4 | 4 → 12 | 0、8 | 4 号：4；12 号：12 |
| 6 | 6 | 0 | 6 号：6 |

最长的链从 4 降到 2。此时遍历得到 `1, 17, 4, 6, 9, 25, 12`，`new HashMap<>(8)` 放同样的键，遍历顺序完全一致。顺序由桶号决定，扩容后就会变，所以**不能依赖 `HashMap` 的遍历顺序**；需要插入顺序用 `LinkedHashMap`，需要排序用 `TreeMap`。

## 深化：线性探测的聚集与墓碑

容量 8，下标取 `key % 8`，依次放 10、18、3、26：10 放 2 号；18 也想去 2 号，顺延到 3 号；3 的位置被 18 占了，顺延到 4 号；26 从 2 号一直探测到 5 号。

<figure class="fig">
<svg viewBox="0 0 760 232" class="dg" role="img" aria-label="图 3：容量 8 的线性探测表依次放入 10 18 3 26，删除 18 时置空会让查找 26 中断，用墓碑则正常">
<text class="tm" x="158" y="20" text-anchor="middle">0</text>
<text class="tm" x="214" y="20" text-anchor="middle">1</text>
<text class="tm" x="270" y="20" text-anchor="middle">2</text>
<text class="tm" x="326" y="20" text-anchor="middle">3</text>
<text class="tm" x="382" y="20" text-anchor="middle">4</text>
<text class="tm" x="438" y="20" text-anchor="middle">5</text>
<text class="tm" x="494" y="20" text-anchor="middle">6</text>
<text class="tm" x="550" y="20" text-anchor="middle">7</text>
<text class="ts" x="20" y="54">放入 10,18,3,26</text>
<rect class="b" x="130" y="30" width="56" height="38"/>
<rect class="b" x="186" y="30" width="56" height="38"/>
<rect class="b1" x="242" y="30" width="56" height="38"/>
<rect class="b1" x="298" y="30" width="56" height="38"/>
<rect class="b1" x="354" y="30" width="56" height="38"/>
<rect class="b1" x="410" y="30" width="56" height="38"/>
<rect class="b" x="466" y="30" width="56" height="38"/>
<rect class="b" x="522" y="30" width="56" height="38"/>
<text class="tb" x="270" y="49" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="tb" x="326" y="49" text-anchor="middle" dominant-baseline="middle">18</text>
<text class="tb" x="382" y="49" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="438" y="49" text-anchor="middle" dominant-baseline="middle">26</text>
<text class="ts" x="20" y="124">错误：置空</text>
<rect class="b" x="130" y="100" width="56" height="38"/>
<rect class="b" x="186" y="100" width="56" height="38"/>
<rect class="b1" x="242" y="100" width="56" height="38"/>
<rect class="b4" x="298" y="100" width="56" height="38"/>
<rect class="b1" x="354" y="100" width="56" height="38"/>
<rect class="b1" x="410" y="100" width="56" height="38"/>
<rect class="b" x="466" y="100" width="56" height="38"/>
<rect class="b" x="522" y="100" width="56" height="38"/>
<text class="tb" x="270" y="119" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="tb" x="326" y="119" text-anchor="middle" dominant-baseline="middle">空</text>
<text class="tb" x="382" y="119" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="438" y="119" text-anchor="middle" dominant-baseline="middle">26</text>
<text class="ts" x="592" y="116">查 26：2 → 3 遇空停止</text>
<text class="ts" x="592" y="134">误判为不存在</text>
<text class="ts" x="20" y="194">正确：墓碑</text>
<rect class="b" x="130" y="170" width="56" height="38"/>
<rect class="b" x="186" y="170" width="56" height="38"/>
<rect class="b1" x="242" y="170" width="56" height="38"/>
<rect class="b3" x="298" y="170" width="56" height="38"/>
<rect class="b1" x="354" y="170" width="56" height="38"/>
<rect class="b1" x="410" y="170" width="56" height="38"/>
<rect class="b" x="466" y="170" width="56" height="38"/>
<rect class="b" x="522" y="170" width="56" height="38"/>
<text class="tb" x="270" y="189" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="tb" x="326" y="189" text-anchor="middle" dominant-baseline="middle">墓碑</text>
<text class="tb" x="382" y="189" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="438" y="189" text-anchor="middle" dominant-baseline="middle">26</text>
<text class="ts" x="592" y="186">查 26：2 → 3 → 4 → 5</text>
<text class="ts" x="592" y="204">命中</text>
</svg>
<figcaption>图 3：四个键挤成 2～5 号的一段聚集；删掉 18 后，查 26 能不能走过 3 号槽取决于有没有墓碑</figcaption>
</figure>

3 本来与 10、18 不冲突，却因为它们连成一片也被挤走，这就是**聚集**：片越长，越容易被命中，也就变得更长。查找一定要走到空槽才能断定不存在，所以装填因子升高时，未命中的代价涨得特别快。经典的 Knuth 近似公式给出平均探测次数：

| α | 命中 ½(1 + 1/(1−α)) | 未命中 ½(1 + 1/(1−α)²) |
| --- | --- | --- |
| 0.5 | 1.5 | 2.5 |
| 0.75 | 2.5 | 8.5 |
| 0.9 | 5.5 | 50.5 |

用 2¹⁸ 个槽随机模拟，与公式的误差都在 10% 以内。这就是开放寻址要更早扩容的原因。

删除时，直接置空会切断后面元素的探测路径，所以改成标记 `DELETED`（墓碑）：查找遇到它继续走，插入时可以复用。

```java
int find(int key) {
    int i = home(key);
    for (int step = 0; step < keys.length; step++) {
        if (state[i] == EMPTY) return -1;                    // 只有真正的空槽才能停
        if (state[i] == USED && keys[i] == key) return i;
        i = (i + 1) % keys.length;
    }
    return -1;
}
```

插入前必须先 `find` 一遍：图 3 中 26 在 5 号槽，如果看到 3 号墓碑就直接写入，表里会有两个 26。墓碑太多时查找也会变慢，需要定期重建整张表。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 只重写 `equals` | `contains` 找不到，`Set` 里出现重复 | 两个一起重写，或用 `record` |
| 用可变字段算 `hashCode` 后再修改 | 数据还在，却查不到也删不掉 | key 用不可变对象 |
| `Math.abs(hash) % n` 求下标 | `Math.abs(Integer.MIN_VALUE)` 仍是负数，`% 10` 得 −8，下标越界 | `Math.floorMod`，或容量取 2 的幂后用 `&` |
| `if (map.get(k) == null)` 判断不存在 | 值本身可能就是 null | `containsKey` |
| 多线程共用 `HashMap` | 更新丢失、`size` 不准 | `ConcurrentHashMap` |

## 自测题

> [!QUESTION] 容量 16，哈希值 21 和 37 在同一个桶吗？扩容到 32 之后呢？
> 21 & 15 = 5，37 & 15 = 5，同在 5 号桶。21 & 16 ≠ 0，去 5 + 16 = 21 号；37 & 16 = 0，留在 5 号，两者分开了。

> [!QUESTION] 链表长度到 8 就会变成红黑树吗？
> 不一定。要在已有 8 个节点的桶里再插一个才触发，而且容量至少 64，否则只扩容。默认容量 16、哈希值全相同时，第 11 个键才让桶变成树。

> [!QUESTION] 把 `h ^ (h >>> 16)` 里的 `>>>` 换成 `>>`，桶下标会变吗？
> 容量不超过 65536 时不会：两种右移得到的低 16 位相同，都是原来的高 16 位，下标只用到低位。区别在结果的高 16 位，h 为负时 `>>` 补 1，会把它们全部取反；`>>>` 补 0，高 16 位保持原样。

> [!QUESTION] `hashCode` 固定返回 1 违反契约吗？
> 不违反，相等的对象哈希值确实相等，结果也都正确。但所有 key 进同一个桶，查找退化为 O(n)，树化后若 key 可比较则为 O(log n)。

> [!QUESTION] 线性探测的表里，墓碑能不能在查找时当作空槽？
> 不能。查找 26 走过 2 号、3 号，若在 3 号墓碑处停下，就会漏掉 5 号的 26。只有从未使用过的空槽，才说明后面不可能再有。
