---
level: 基础
tags: [链表, 哑节点, 反转链表, 快慢指针, 环检测, LinkedList]
summary: 把链表题拆成哑节点、反转、快慢指针三种基本动作，逐步画出指针状态，证明环入口的结论，并算清 LinkedList 为什么很少该用。
---

# 链表：指针操作与经典题

> [!ABSTRACT] 一句话版本
> - 链表用指针把散落的节点串起来：**已经拿到前驱时**增删是 O(1)，但找到第 i 个节点要走 O(n)。
> - 大多数链表题只有三种动作：加哑节点统一头节点、改 `next` 之前先保存后继、用快慢指针制造固定距离。
> - Java 里几乎总该选 `ArrayList` 或 `ArrayDeque`；链表真正的用武之地是「手里握着节点、要 O(1) 摘除」，比如 LRU。

## 一、链表解决什么问题

数组在中间插入要搬动后面所有元素（见 [数组与动态数组](#/linear/array)）。链表不要求连续，每个节点自己记住下一个在哪，插入只改两个指针。代价是地址算不出来，访问第 i 个必须从头走。

| 类型 | 每个节点的指针 | 特点 |
| --- | --- | --- |
| 单链表 | next | 最省空间；删除一个节点必须先拿到它的**前驱** |
| 双向链表 | prev、next | 拿到节点本身就能 O(1) 删除，能倒着走 |
| 循环链表 | 尾节点指回头 | 没有 null 边界；配一个哨兵节点后，增删不用判空 |

双向循环链表加哨兵，摘除节点只有两行，没有任何 `if`：

```java
void unlink(DNode x) {
    x.prev.next = x.next;
    x.next.prev = x.prev;
}
```

因为哨兵始终存在，`x.prev` 和 `x.next` 永远不为 null，表里只剩一个元素时也成立。

## 二、哑节点：让头节点不再特殊

删除节点要改前驱的 `next`，而头节点没有前驱。在头部前面垫一个**哑节点**（dummy），头节点就和别人一样了：

```java
static Node removeAll(Node head, int val) {
    Node dummy = new Node(0, head);
    Node prev = dummy;
    while (prev.next != null) {
        if (prev.next.val == val) prev.next = prev.next.next;  // prev 不动
        else prev = prev.next;
    }
    return dummy.next;                    // 头节点可能已经换人，不能返回 head
}
```

不变量：从 dummy 到 `prev` 的部分已经没有目标值。删除后新的 `prev.next` 还没检查过，所以 `prev` 不能前进。如果每轮都前进，`6→6→1→6→2` 删 6 会得到 `6→1→2`，漏掉连续的第二个 6。

合并两个有序链表也靠哑节点起头，每次把较小的节点接到 `tail` 后面：

```java
static Node merge(Node a, Node b) {
    Node dummy = new Node(0), tail = dummy;
    while (a != null && b != null) {
        if (a.val <= b.val) {             // 取等号：相等时先取 a，保持稳定
            tail.next = a;
            a = a.next;
        } else {
            tail.next = b;
            b = b.next;
        }
        tail = tail.next;
    }
    tail.next = a != null ? a : b;        // 剩下的整段直接接上
    return dummy.next;
}
```

`1→3→6` 与 `2→3→4→9` 合并得 `1→2→3→3→4→6→9`，时间 O(n + m)，只用几个指针，这也是链表适合归并排序的原因。

## 三、反转链表：先保存，再掉头

```java
static Node reverse(Node head) {
    Node prev = null, cur = head;
    while (cur != null) {
        Node next = cur.next;             // ① 先记住后面，否则一改就断了
        cur.next = prev;                  // ② 掉头
        prev = cur;                       // ③ 两个指针一起前进
        cur = next;
    }
    return prev;
}
```

不变量：`prev` 是已反转部分的头，`cur` 是未处理部分的头，两部分加起来正好是全部节点。

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 1：链表 1 2 3 4 的反转：初始、第 2 轮结束、第 4 轮结束三个状态">
<text class="ts" x="20" y="54">初始</text>
<circle class="b1" cx="230" cy="50" r="20"/>
<text class="tb" x="230" y="50" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="340" cy="50" r="20"/>
<text class="tb" x="340" y="50" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="450" cy="50" r="20"/>
<text class="tb" x="450" y="50" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="560" cy="50" r="20"/>
<text class="tb" x="560" y="50" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="l" x1="252" y1="50" x2="314" y2="50" marker-end="url(#arr)"/>
<line class="l" x1="362" y1="50" x2="424" y2="50" marker-end="url(#arr)"/>
<line class="l" x1="472" y1="50" x2="534" y2="50" marker-end="url(#arr)"/>
<line class="l" x1="582" y1="50" x2="624" y2="50" marker-end="url(#arr)"/>
<text class="tm" x="648" y="50" text-anchor="middle" dominant-baseline="middle">null</text>
<text class="ta" x="230" y="20" text-anchor="middle">cur</text>
<text class="ta" x="142" y="50" text-anchor="middle" dominant-baseline="middle">prev = null</text>
<text class="ts" x="20" y="140">第 2 轮结束</text>
<circle class="b2" cx="230" cy="136" r="20"/>
<text class="tb" x="230" y="136" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b2" cx="340" cy="136" r="20"/>
<text class="tb" x="340" y="136" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="450" cy="136" r="20"/>
<text class="tb" x="450" y="136" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="560" cy="136" r="20"/>
<text class="tb" x="560" y="136" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="l" x1="208" y1="136" x2="166" y2="136" marker-end="url(#arr)"/>
<text class="tm" x="142" y="136" text-anchor="middle" dominant-baseline="middle">null</text>
<line class="la" x1="318" y1="136" x2="256" y2="136" marker-end="url(#arr-a)"/>
<line class="l" x1="472" y1="136" x2="534" y2="136" marker-end="url(#arr)"/>
<line class="l" x1="582" y1="136" x2="624" y2="136" marker-end="url(#arr)"/>
<text class="tm" x="648" y="136" text-anchor="middle" dominant-baseline="middle">null</text>
<text class="ta" x="340" y="106" text-anchor="middle">prev</text>
<text class="ta" x="450" y="106" text-anchor="middle">cur</text>
<text class="ts" x="20" y="226">第 4 轮结束</text>
<circle class="b2" cx="230" cy="222" r="20"/>
<text class="tb" x="230" y="222" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b2" cx="340" cy="222" r="20"/>
<text class="tb" x="340" y="222" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b2" cx="450" cy="222" r="20"/>
<text class="tb" x="450" y="222" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b2" cx="560" cy="222" r="20"/>
<text class="tb" x="560" y="222" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="l" x1="208" y1="222" x2="166" y2="222" marker-end="url(#arr)"/>
<text class="tm" x="142" y="222" text-anchor="middle" dominant-baseline="middle">null</text>
<line class="la" x1="318" y1="222" x2="256" y2="222" marker-end="url(#arr-a)"/>
<line class="la" x1="428" y1="222" x2="366" y2="222" marker-end="url(#arr-a)"/>
<line class="la" x1="538" y1="222" x2="476" y2="222" marker-end="url(#arr-a)"/>
<text class="ta" x="560" y="192" text-anchor="middle">prev</text>
<text class="ta" x="670" y="222" text-anchor="middle" dominant-baseline="middle">cur = null</text>
</svg>
<figcaption>图 1：绿色是已反转的部分，蓝色是未处理的部分；每轮结束时两段互不相连，全靠 prev 与 cur 各拿住一头</figcaption>
</figure>

| 轮 | prev 开头的链 | cur 开头的链 |
| --- | --- | --- |
| 初始 | null | 1→2→3→4 |
| 1 | 1 | 2→3→4 |
| 2 | 2→1 | 3→4 |
| 3 | 3→2→1 | 4 |
| 4 | 4→3→2→1 | null，结束，返回 prev |

递归版的思路是：相信后面的部分已经反转好，只处理自己和下一个节点。

```java
static Node reverseRecursive(Node head) {
    if (head == null || head.next == null) return head;
    Node newHead = reverseRecursive(head.next);
    head.next.next = head;                // 让下一个节点指回自己
    head.next = null;                     // 自己成为新的尾
    return newHead;
}
```

处理节点 1 时，后面已是 `4→3→2`，而 `1.next` 仍指向 2，所以 `head.next.next = head` 就是 `2→1`。漏写 `head.next = null`，1 和 2 会互相指向，形成环。递归深度等于链表长度，空间 O(n)，100 万个节点在默认栈大小下会 `StackOverflowError`，迭代版只要 O(1) 空间。

## 四、快慢指针：用距离差代替长度

**找中点。** 快指针走两步、慢指针走一步，快的到头时慢的在中间：

```java
static Node middle(Node head) {
    Node slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
    }
    return slow;
}
```

`1→2→3→4→5` 返回 3；`1→2→3→4` 返回后一个中点 3。链表归并排序需要前一个中点来断开，让 `fast` 从 `head.next` 出发即可。

**删除倒数第 n 个。** 不用先数长度：让 `fast` 先走 n 步，之后同速前进，`fast` 到末节点时，`slow` 正好是待删节点的前驱。

<figure class="fig">
<svg viewBox="0 0 760 144" class="dg" role="img" aria-label="图 2：删除 1 2 3 4 5 的倒数第 2 个：fast 停在 5 时 slow 停在 3">
<circle class="b5" cx="90" cy="64" r="20"/>
<text class="tb" x="90" y="64" text-anchor="middle" dominant-baseline="middle">D</text>
<circle class="b" cx="210" cy="64" r="20"/>
<text class="tb" x="210" y="64" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b" cx="330" cy="64" r="20"/>
<text class="tb" x="330" y="64" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b2" cx="450" cy="64" r="20"/>
<text class="tb" x="450" y="64" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b4" cx="570" cy="64" r="20"/>
<text class="tb" x="570" y="64" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b3" cx="690" cy="64" r="20"/>
<text class="tb" x="690" y="64" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="l" x1="112" y1="64" x2="184" y2="64" marker-end="url(#arr)"/>
<line class="l" x1="232" y1="64" x2="304" y2="64" marker-end="url(#arr)"/>
<line class="l" x1="352" y1="64" x2="424" y2="64" marker-end="url(#arr)"/>
<line class="ld" x1="472" y1="64" x2="544" y2="64" marker-end="url(#arr)"/>
<line class="ld" x1="592" y1="64" x2="664" y2="64" marker-end="url(#arr)"/>
<text class="ts" x="90" y="32" text-anchor="middle">哑节点</text>
<text class="ta" x="450" y="32" text-anchor="middle">slow</text>
<text class="ta" x="690" y="32" text-anchor="middle">fast</text>
<text class="ts" x="570" y="32" text-anchor="middle">待删</text>
<line class="la" x1="450" y1="86" x2="450" y2="116"/>
<line class="la" x1="450" y1="116" x2="690" y2="116"/>
<line class="la" x1="690" y1="116" x2="690" y2="90" marker-end="url(#arr-a)"/>
<text class="ts" x="330" y="120" text-anchor="middle">slow.next = slow.next.next</text>
</svg>
<figcaption>图 2：fast 与 slow 始终相隔 n = 2 步，fast 到末节点时 slow 正好在待删节点 4 的前一个</figcaption>
</figure>

```java
static Node removeNthFromEnd(Node head, int n) {
    Node dummy = new Node(0, head);
    Node fast = dummy, slow = dummy;
    for (int i = 0; i < n; i++) fast = fast.next;
    while (fast.next != null) {
        fast = fast.next;
        slow = slow.next;
    }
    slow.next = slow.next.next;
    return dummy.next;
}
```

两个指针都从 dummy 出发，所以删除头节点（n 等于长度）时 `slow` 停在 dummy，同样成立。

## 例子：判断有没有环，并找到入口

链表 `1→2→3→4→5→6`，6 又指回 3。

<figure class="fig">
<svg viewBox="0 0 760 226" class="dg" role="img" aria-label="图 3：链表 1 2 3 4 5 6 再指回 3，快慢指针在节点 5 相遇">
<circle class="b" cx="80" cy="60" r="20"/>
<text class="tb" x="80" y="60" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b" cx="200" cy="60" r="20"/>
<text class="tb" x="200" y="60" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b2" cx="320" cy="60" r="20"/>
<text class="tb" x="320" y="60" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="480" cy="60" r="20"/>
<text class="tb" x="480" y="60" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b3" cx="480" cy="170" r="20"/>
<text class="tb" x="480" y="170" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b1" cx="320" cy="170" r="20"/>
<text class="tb" x="320" y="170" text-anchor="middle" dominant-baseline="middle">6</text>
<line class="l" x1="102" y1="60" x2="174" y2="60" marker-end="url(#arr)"/>
<line class="l" x1="222" y1="60" x2="294" y2="60" marker-end="url(#arr)"/>
<line class="l" x1="342" y1="60" x2="454" y2="60" marker-end="url(#arr)"/>
<line class="l" x1="480" y1="82" x2="480" y2="144" marker-end="url(#arr)"/>
<line class="la" x1="458" y1="170" x2="346" y2="170" marker-end="url(#arr-a)"/>
<line class="la" x1="320" y1="148" x2="320" y2="86" marker-end="url(#arr-a)"/>
<text class="ts" x="80" y="28" text-anchor="middle">head</text>
<text class="ta" x="320" y="28" text-anchor="middle">入口</text>
<text class="ta" x="480" y="212" text-anchor="middle">相遇点</text>
<text class="ts" x="180" y="104" text-anchor="middle">a = 2：1→2→3</text>
<text class="ts" x="540" y="64">b = 2：3→4→5</text>
<text class="ts" x="540" y="172">c - b = 2：5→6→3</text>
</svg>
<figcaption>图 3：a = 2、环长 c = 4，相遇点 5 距入口 b = 2；从相遇点再走 c - b = 2 步也回到入口 3</figcaption>
</figure>

**第一阶段：找相遇点。** 快慢指针都从 1 出发：

| 步数 | slow | fast |
| --- | --- | --- |
| 0 | 1 | 1 |
| 1 | 2 | 3 |
| 2 | 3 | 5 |
| 3 | 4 | 3（5→6→3） |
| 4 | 5 | 5，相遇 |

有环就一定相遇：慢指针进环后，快指针每步把差距缩小 1，不可能跳过；而差距小于环长，所以慢指针走不满一圈就会被追上。没有环则 `fast` 先走到 null。

**第二阶段：找入口。** 一个指针从头出发，另一个从相遇点 5 出发，都走一步：`1→2→3`，`5→6→3`，在入口 3 会合。

```java
static Node cycleEntry(Node head) {
    Node slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) {
            Node p = head;
            while (p != slow) {
                p = p.next;
                slow = slow.next;
            }
            return p;
        }
    }
    return null;
}
```

**为什么会在入口会合？** 设头到入口 a 步，入口到相遇点 b 步，环长 c：

1. 相遇时慢指针走了 a + b 步，快指针走了两倍，即 2(a + b) 步。
2. 快指针多走的部分一定是整圈：2(a + b) − (a + b) = a + b = k·c。
3. 移项得 a = k·c − b。从相遇点（环内位置 b）再走 a 步，位置变成 b + a = k·c，正好回到入口。
4. 从头出发走 a 步也是入口，所以两者在入口会合；a 步之前，一个还在环外，不可能提前相遇。

本例 a = 2，b = 2，c = 4，a + b = 4 = 1 × 4，吻合。

## 深化：Java 里为什么很少该用 LinkedList

「链表增删 O(1)，所以增删多就用 `LinkedList`」是最常见的误解，它漏算了**定位**的时间。

| 操作 | ArrayList | LinkedList |
| --- | --- | --- |
| `get(i)` | O(1) | O(n)，从较近的一端走过去 |
| 尾部 `add` | 均摊 O(1) | O(1)，但每次都要 `new` 节点 |
| 头部插入 / 删除 | O(n) | O(1) |
| `add(i, x)` / `remove(i)` | O(n)，连续内存整块复制 | O(n)，花在逐个节点跳转上 |
| 迭代器遍历中删除当前元素 | O(n) | O(1) |
| 每个元素的额外内存 | 一个引用 4 字节，外加预留空间 | 一个节点对象约 24 字节 |

内存按 64 位 HotSpot 默认的压缩指针估算：节点有 12 字节对象头，加 item、next、prev 三个引用共 12 字节。

两点最关键：

- **中间增删并不快。** 10 万个元素，删除下标 5 万处，`LinkedList` 要先跳 49 999 次，每次都可能缓存未命中；`ArrayList` 搬约 5 万个引用，约 200 KB，是一次连续的内存复制。两者都是 O(n)，后者常数小得多。
- **用下标遍历是灾难。** `for (int i...) list.get(i)` 遍历 10 万个元素的 `LinkedList`，共要跳 2 499 950 000 次，约 n²/4；用迭代器只要 10 万次。

头部增删多，应该用 `ArrayDeque`（见 [栈、队列与单调栈](#/linear/stack-queue)），均摊 O(1) 且没有节点开销。`LinkedList` 剩下的场景很窄：遍历过程中频繁用迭代器删除，或者队列里必须放 null。

链表思想真正有价值的地方是**自己持有节点**：LRU 用哈希表直接定位到节点，再 O(1) 从双向链表摘下、移到头部，见 [缓存淘汰与跳表](#/practice/cache-skiplist)。`java.util.LinkedList` 不暴露节点，做不到这一点。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 先写 `cur.next = prev`，再取 `cur.next` | 后半段丢失，循环一轮就停 | 改指针前先保存 `next` |
| 删除后返回 `head` | 头节点被删时返回了已删除的节点 | 返回 `dummy.next` |
| 循环条件只写 `fast.next != null` | 偶数个节点时 `fast` 变 null，空指针异常 | `fast != null && fast.next != null` |
| 判断环时比较 `slow.val == fast.val` | 有重复值时误判 | 比较节点引用 `slow == fast` |
| 对 `LinkedList` 用下标循环 | 10 万个元素约 25 亿次跳转 | 用增强 for 或迭代器 |

## 自测题

> [!QUESTION] 单链表只给你待删节点 x（不给头节点），能 O(1) 删除吗？
> 不能直接删，因为拿不到前驱。变通做法是把后继的值复制过来，再删后继；但 x 是尾节点时没有后继，这招失效。双向链表有 `prev`，可以直接摘除。

> [!QUESTION] 递归反转里漏写 `head.next = null` 会怎样？
> 原来的头节点 1 仍指向 2，而 2 已指回 1，形成两个节点的环，之后遍历永远停不下来。

> [!QUESTION] 链表头到环入口 a = 2、环长 c = 4，快慢指针第几步相遇？
> 相遇步数是环长的倍数，且慢指针已进环（步数 ≥ a），满足条件的最小值是 4，此时慢指针在入口后 2 步。

> [!QUESTION] 快指针改成每次走 3 步，还能找到环和入口吗？
> 同起点出发仍会相遇：走到环长的倍数步时，两者相差的 2k 步必是整圈。但入口的推导失效了，此时只有 2(a + b) = k·c。例如 a = 1、c = 4，第 2 步就相遇，b = 1，从相遇点再走 1 步到不了入口。

> [!QUESTION] 为什么说「插入多就用 LinkedList」不成立？
> `add(i, x)` 要先走到 i，本身就是 O(n)，10 万个元素的中间位置要跳约 5 万个节点。只有已经拿着节点或迭代器时插入才是 O(1)。
