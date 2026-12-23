---
level: 进阶
tags: [B 树, B+ 树, 索引, 磁盘 IO, 分裂, 范围查询]
summary: 从磁盘按页读写出发，讲清 B 树与 B+ 树的结构、分裂过程和范围查询，并算出三层 B+ 树能放多少行。
---

# B 树与 B+ 树

> [!ABSTRACT] 一句话版本
> - 磁盘按页读，一次至少 4 KB、InnoDB 是 16 KB。既然读了一页，就把**上千个键塞进一个节点**，树高从二十几层压到三四层。
> - B 树每层都放数据；B+ 树**数据只在叶子**，上层只放分隔符，叶子之间相连，范围查询沿链表走。
> - 插入从叶子开始，满了就从中间分裂，把一个键送上去；树是**从根长高的**，所以叶子永远在同一层。

## 一、它解决什么问题

2190 万行数据，用完全平衡的二叉树也要 25 层。数据在内存里时没关系，每层几十到上百纳秒；放在磁盘上，每层就可能是一次随机读，机械硬盘约 10 毫秒，25 层就是 0.25 秒。

磁盘的特点是**读 1 字节和读一页的代价差不多**。所以把节点做成一页大小，里面放尽量多的键。假设主键 8 字节、页指针 6 字节，16 KB 的页能放 16384 / 14 = 1170 个，下一层就有约 1170 个分支，三层就能覆盖 2190 万行。

页内仍然用[二分查找](#/sort/binary-search)，1170 个键约 11 次比较，都在内存里，可以忽略。

## 二、B 树的定义

本页约定 **m 阶 = 每个节点最多 m 个孩子、m − 1 个键**（不同教材定义不同，做题先看清）：

- 除根以外，每个节点至少 ⌈m/2⌉ 个孩子，即至少半满；
- 有 k 个键的内部节点恰好有 k + 1 个孩子；
- 所有叶子在同一层。

<figure class="fig">
<svg viewBox="0 0 760 196" class="dg" role="img" aria-label="图 1：4 阶 B 树，13 个键">
<rect class="b3" x="373" y="20" width="34" height="30"/>
<text class="tb" x="390" y="35" text-anchor="middle" dominant-baseline="middle">50</text>
<rect class="b3" x="196" y="80" width="34" height="30"/>
<text class="tb" x="213" y="95" text-anchor="middle" dominant-baseline="middle">25</text>
<rect class="b3" x="230" y="80" width="34" height="30"/>
<text class="tb" x="247" y="95" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b3" x="573" y="80" width="34" height="30"/>
<text class="tb" x="590" y="95" text-anchor="middle" dominant-baseline="middle">80</text>
<line class="l" x1="373" y1="50" x2="230" y2="80"/>
<line class="l" x1="407" y1="50" x2="590" y2="80"/>
<line class="l" x1="196" y1="110" x2="95" y2="140"/>
<rect class="b1" x="44" y="140" width="34" height="30"/>
<text class="tb" x="61" y="155" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="78" y="140" width="34" height="30"/>
<text class="tb" x="95" y="155" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b1" x="112" y="140" width="34" height="30"/>
<text class="tb" x="129" y="155" text-anchor="middle" dominant-baseline="middle">20</text>
<line class="l" x1="230" y1="110" x2="230" y2="140"/>
<rect class="b1" x="213" y="140" width="34" height="30"/>
<text class="tb" x="230" y="155" text-anchor="middle" dominant-baseline="middle">27</text>
<line class="l" x1="264" y1="110" x2="345" y2="140"/>
<rect class="b1" x="311" y="140" width="34" height="30"/>
<text class="tb" x="328" y="155" text-anchor="middle" dominant-baseline="middle">35</text>
<rect class="b1" x="345" y="140" width="34" height="30"/>
<text class="tb" x="362" y="155" text-anchor="middle" dominant-baseline="middle">40</text>
<line class="l" x1="573" y1="110" x2="515" y2="140"/>
<rect class="b1" x="481" y="140" width="34" height="30"/>
<text class="tb" x="498" y="155" text-anchor="middle" dominant-baseline="middle">60</text>
<rect class="b1" x="515" y="140" width="34" height="30"/>
<text class="tb" x="532" y="155" text-anchor="middle" dominant-baseline="middle">70</text>
<line class="l" x1="607" y1="110" x2="665" y2="140"/>
<rect class="b1" x="648" y="140" width="34" height="30"/>
<text class="tb" x="665" y="155" text-anchor="middle" dominant-baseline="middle">90</text>
<text class="ts" x="380" y="186" text-anchor="middle" dominant-baseline="middle">每个键只出现一次；查 50 在根就命中，查 27 要读 3 个节点</text>
</svg>
<figcaption>图 1：B 树的键和数据分布在每一层。父节点的键把孩子分成几段，27 夹在 25 和 30 之间，所以在第二个孩子里</figcaption>
</figure>

查找就是「节点内二分 + 往下走一层」。`lowerBound` 返回第一个不小于 key 的位置，没命中时，它正好也是该走的孩子下标：

```java
boolean contains(int key) {
    Node x = root;
    while (true) {
        int i = lowerBound(x.keys, key);
        if (i < x.keys.size() && x.keys.get(i) == key) return true;
        if (x.isLeaf()) return false;
        x = x.children.get(i);
    }
}
```

## 三、B+ 树：数据全部放到叶子

<figure class="fig">
<svg viewBox="0 0 760 212" class="dg" role="img" aria-label="图 2：同样的键放进 4 阶 B+ 树，叶子串成链表">
<rect class="b3" x="373" y="20" width="34" height="30"/>
<text class="tb" x="390" y="35" text-anchor="middle" dominant-baseline="middle">50</text>
<rect class="b3" x="196" y="80" width="34" height="30"/>
<text class="tb" x="213" y="95" text-anchor="middle" dominant-baseline="middle">25</text>
<rect class="b3" x="230" y="80" width="34" height="30"/>
<text class="tb" x="247" y="95" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b3" x="578" y="80" width="34" height="30"/>
<text class="tb" x="595" y="95" text-anchor="middle" dominant-baseline="middle">70</text>
<line class="la" x1="373" y1="50" x2="230" y2="80"/>
<line class="l" x1="407" y1="50" x2="595" y2="80"/>
<line class="l" x1="196" y1="110" x2="85" y2="140"/>
<rect class="b1" x="34" y="140" width="34" height="30"/>
<text class="tb" x="51" y="155" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="68" y="140" width="34" height="30"/>
<text class="tb" x="85" y="155" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b1" x="102" y="140" width="34" height="30"/>
<text class="tb" x="119" y="155" text-anchor="middle" dominant-baseline="middle">20</text>
<line class="la" x1="230" y1="110" x2="225" y2="140"/>
<rect class="b1" x="191" y="140" width="34" height="30"/>
<text class="tb" x="208" y="155" text-anchor="middle" dominant-baseline="middle">25</text>
<rect class="b2" x="225" y="140" width="34" height="30"/>
<text class="tb" x="242" y="155" text-anchor="middle" dominant-baseline="middle">27</text>
<line class="l" x1="264" y1="110" x2="365" y2="140"/>
<rect class="b2" x="314" y="140" width="34" height="30"/>
<text class="tb" x="331" y="155" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b2" x="348" y="140" width="34" height="30"/>
<text class="tb" x="365" y="155" text-anchor="middle" dominant-baseline="middle">35</text>
<rect class="b2" x="382" y="140" width="34" height="30"/>
<text class="tb" x="399" y="155" text-anchor="middle" dominant-baseline="middle">40</text>
<line class="l" x1="578" y1="110" x2="515" y2="140"/>
<rect class="b2" x="481" y="140" width="34" height="30"/>
<text class="tb" x="498" y="155" text-anchor="middle" dominant-baseline="middle">50</text>
<rect class="b1" x="515" y="140" width="34" height="30"/>
<text class="tb" x="532" y="155" text-anchor="middle" dominant-baseline="middle">60</text>
<line class="l" x1="612" y1="110" x2="665" y2="140"/>
<rect class="b1" x="614" y="140" width="34" height="30"/>
<text class="tb" x="631" y="155" text-anchor="middle" dominant-baseline="middle">70</text>
<rect class="b1" x="648" y="140" width="34" height="30"/>
<text class="tb" x="665" y="155" text-anchor="middle" dominant-baseline="middle">80</text>
<rect class="b1" x="682" y="140" width="34" height="30"/>
<text class="tb" x="699" y="155" text-anchor="middle" dominant-baseline="middle">90</text>
<line class="la" x1="136" y1="155" x2="191" y2="155" marker-end="url(#arr-a)"/>
<line class="la" x1="259" y1="155" x2="314" y2="155" marker-end="url(#arr-a)"/>
<line class="la" x1="416" y1="155" x2="481" y2="155" marker-end="url(#arr-a)"/>
<line class="la" x1="549" y1="155" x2="614" y2="155" marker-end="url(#arr-a)"/>
<text class="ts" x="380" y="196" text-anchor="middle" dominant-baseline="middle">range(27, 55)：从根走到 27 所在的叶子，再沿链表往右，绿色是结果</text>
</svg>
<figcaption>图 2：上层只放分隔符，数据全在叶子。50 同时出现在根和叶子里。范围查询读 5 个节点，不用回到上层</figcaption>
</figure>

| 对比 | B 树 | B+ 树 |
| --- | --- | --- |
| 数据位置 | 每一层都有 | 只在叶子 |
| 上层的键 | 真实数据，只出现一次 | 分隔符，叶子里还有一份 |
| 一页能放的分支 | 少，被数据占掉 | 多，所以更矮 |
| 单点查询 | 可能在上层就命中 | 每次都走到叶子，耗时稳定 |
| 范围查询 | 中序遍历，在上下层之间来回 | 定位一次，沿链表往右 |

分隔符的规则是：**小于它走左边，大于等于它走右边**，所以内部节点用 `upperBound`：

```java
Node findLeaf(int key) {
    Node x = root;
    visited = 1;
    while (!x.isLeaf()) {
        x = x.children.get(upperBound(x.keys, key));
        visited++;
    }
    return x;
}

List<Integer> range(int from, int to) {
    List<Integer> out = new ArrayList<>();
    Node leaf = findLeaf(from);
    int i = lowerBound(leaf.keys, from);
    while (leaf != null) {
        for (; i < leaf.keys.size(); i++) {
            if (leaf.keys.get(i) > to) return out;
            out.add(leaf.keys.get(i));
        }
        leaf = leaf.next;
        i = 0;
        if (leaf != null) visited++;
    }
    return out;
}
```

图 2 里查 `range(27, 55)`：根 → `[25 30]` → 叶子 `[25 27]` 共读 3 个节点，再往右读 `[30 35 40]` 和 `[50 60]`，遇到 60 停止，一共 5 个节点，得到 27、30、35、40、50。

## 四、插入与分裂

先走到叶子插进去，如果超员（有 m 个键）就分裂，递归返回时逐层检查：

<figure class="fig">
<svg viewBox="0 0 760 222" class="dg" role="img" aria-label="图 3：叶子分裂和内部节点分裂的区别">
<text class="tb" x="190" y="20" text-anchor="middle" dominant-baseline="middle">叶子分裂：插入 40</text>
<text class="tb" x="570" y="20" text-anchor="middle" dominant-baseline="middle">内部节点分裂：插入 80 引起</text>
<rect class="b1" x="122" y="38" width="34" height="30"/>
<text class="tb" x="139" y="53" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b1" x="156" y="38" width="34" height="30"/>
<text class="tb" x="173" y="53" text-anchor="middle" dominant-baseline="middle">20</text>
<rect class="b2" x="190" y="38" width="34" height="30"/>
<text class="tb" x="207" y="53" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b2" x="224" y="38" width="34" height="30"/>
<text class="tb" x="241" y="53" text-anchor="middle" dominant-baseline="middle">40</text>
<line class="la" x1="190" y1="68" x2="190" y2="94" marker-end="url(#arr-a)"/>
<text class="ts" x="250" y="82" text-anchor="middle" dominant-baseline="middle">30 复制一份上去</text>
<rect class="b3" x="173" y="96" width="34" height="30"/>
<text class="tb" x="190" y="111" text-anchor="middle" dominant-baseline="middle">30</text>
<line class="l" x1="173" y1="126" x2="120" y2="156"/>
<line class="l" x1="207" y1="126" x2="260" y2="156"/>
<rect class="b1" x="86" y="156" width="34" height="30"/>
<text class="tb" x="103" y="171" text-anchor="middle" dominant-baseline="middle">10</text>
<rect class="b1" x="120" y="156" width="34" height="30"/>
<text class="tb" x="137" y="171" text-anchor="middle" dominant-baseline="middle">20</text>
<rect class="b2" x="226" y="156" width="34" height="30"/>
<text class="tb" x="243" y="171" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b2" x="260" y="156" width="34" height="30"/>
<text class="tb" x="277" y="171" text-anchor="middle" dominant-baseline="middle">40</text>
<line class="la" x1="154" y1="171" x2="226" y2="171" marker-end="url(#arr-a)"/>
<rect class="b1" x="502" y="38" width="34" height="30"/>
<text class="tb" x="519" y="53" text-anchor="middle" dominant-baseline="middle">25</text>
<rect class="b1" x="536" y="38" width="34" height="30"/>
<text class="tb" x="553" y="53" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b3" x="570" y="38" width="34" height="30"/>
<text class="tb" x="587" y="53" text-anchor="middle" dominant-baseline="middle">50</text>
<rect class="b2" x="604" y="38" width="34" height="30"/>
<text class="tb" x="621" y="53" text-anchor="middle" dominant-baseline="middle">70</text>
<line class="la" x1="570" y1="68" x2="570" y2="94" marker-end="url(#arr-a)"/>
<text class="ts" x="620" y="82" text-anchor="middle" dominant-baseline="middle">50 整个移上去</text>
<rect class="b3" x="553" y="96" width="34" height="30"/>
<text class="tb" x="570" y="111" text-anchor="middle" dominant-baseline="middle">50</text>
<line class="l" x1="553" y1="126" x2="500" y2="156"/>
<line class="l" x1="587" y1="126" x2="640" y2="156"/>
<rect class="b1" x="466" y="156" width="34" height="30"/>
<text class="tb" x="483" y="171" text-anchor="middle" dominant-baseline="middle">25</text>
<rect class="b1" x="500" y="156" width="34" height="30"/>
<text class="tb" x="517" y="171" text-anchor="middle" dominant-baseline="middle">30</text>
<rect class="b2" x="623" y="156" width="34" height="30"/>
<text class="tb" x="640" y="171" text-anchor="middle" dominant-baseline="middle">70</text>
<text class="ts" x="190" y="206" text-anchor="middle" dominant-baseline="middle">叶子里要留着 30，因为数据在叶子</text>
<text class="ts" x="570" y="206" text-anchor="middle" dominant-baseline="middle">分隔符不带数据，不必留副本</text>
</svg>
<figcaption>图 3：4 阶节点最多 3 个键，出现第 4 个就分裂。叶子是「复制」上移，内部节点是「搬走」上移</figcaption>
</figure>

```java
void splitChild(Node parent, int i) {
    Node left = parent.children.get(i), right = new Node(left.isLeaf());
    int mid = m / 2;
    parent.keys.add(i, left.keys.get(mid));
    parent.children.add(i + 1, right);
    if (left.isLeaf()) {                                          // 叶子：mid 留在右边
        right.keys.addAll(left.keys.subList(mid, m));
        right.values.addAll(left.values.subList(mid, m));
        left.values.subList(mid, m).clear();
        right.next = left.next;                                   // 接好链表
        left.next = right;
    } else {                                                      // 内部节点：mid 搬走
        right.keys.addAll(left.keys.subList(mid + 1, m));
        right.children.addAll(left.children.subList(mid + 1, m + 1));
        left.children.subList(mid + 1, m + 1).clear();
    }
    left.keys.subList(mid, m).clear();
}
```

根分裂时新建一个只有一个键的根，树高加 1。**这是唯一会长高的地方**，所有叶子同时下降一层，因此始终等高。

删除反过来：节点低于半满时，先向兄弟借一个键；兄弟也刚好半满，就两个合并，并从父节点拿走一个分隔符，可能一路影响到根。

## 例子：4 阶树依次插入 13 个键

顺序是 10 20 30 40 50 60 25 27 5 35 70 80 90，`[...]` 是节点，括号里是孩子。只列出发生分裂的几步：

| 插入 | B 树 | B+ 树 |
| --- | --- | --- |
| 40 | `[30]([10 20],[40])` | `[30]([10 20],[30 40])` |
| 60 | `[30]([10 20],[40 50 60])`，没分裂 | `[30 50]([10 20],[30 40],[50 60])` |
| 27 | `[25 30]([10 20],[27],[40 50 60])` | `[25 30 50]([10 20],[25 27],[30 40],[50 60])` |
| 35 | `[25 30 50]([5 10 20],[27],[35 40],[60])` | 放进 `[30 35 40]`，没分裂 |
| 80 | 放进 `[60 70 80]`，没分裂 | 叶子和根连续分裂，长到 3 层 |
| 90 | 叶子和根连续分裂，长到 3 层 | 放进 `[70 80 90]`，没分裂 |

第一步就能看出差别：插入 40 后，B 树的 30 离开了叶子，右边只剩 `[40]`；B+ 树的 30 在叶子里仍有一份。插完 90 的结果就是图 1 和图 2。

## 深化：三层 B+ 树到底能放多少行

流传很广的估算：每行 1 KB，每个叶子页 16 行；上层每页 1170 个分支：

| 层数 | 算式 | 行数 |
| --- | --- | --- |
| 2 | 1170 × 16 | 18 720 |
| 3 | 1170² × 16 | 21 902 400（约 2190 万） |
| 4 | 1170³ × 16 | 约 256 亿 |

「单表不要超过 2000 万」的说法就来自第二行。它其实只说明超过后可能变成 4 层，多一次页读取，而上层页通常都缓存在内存里，**不是性能断崖**。

这个估算还偏乐观。扣掉页内的固定开销（按可用 15 KB 算），每条目录记录再加 5 字节记录头，分支数是 15360 / 19 = 808，三层约 808² × 15 = **979 万行**。行更小、主键更短，结果又会变大。所以要按自己的表结构算，不要背 2000 万这个数。

**换成 B 树会怎样？** 每个键带着 1 KB 的数据，一页只放得下约 15 个，分支数 16。6 层最多 1677 万行，要放 2190 万行得 7 层，这就是 B+ 树把数据赶到叶子的理由。

**主键为什么推荐递增？** 100 阶、10 万个键的实测：

| 插入顺序 | 叶子数 | 平均每个叶子的键数（上限 99） |
| --- | --- | --- |
| 递增 | 2 000 | 50.0 |
| 随机 | 1 442 | 69.3 |

教科书式的对半分裂，在递增插入时反而更浪费：左半页分裂后再也不会有新键进来，永远停在半满。InnoDB 对此有专门优化，检测到顺序插入时不对半分，而是直接开新页，让旧页接近装满。随机主键（如 UUIDv4）的真正代价在于写入分散到大量不同的页，缓存命中率低，并且频繁分裂。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| B+ 树内部节点用 `lowerBound` 选孩子 | 查 50 时走到 50 的左边，找不到 | 分隔符左闭右开，用 `upperBound` |
| 叶子分裂也把中间键「搬走」 | 这一行数据丢失 | 叶子是复制上移，内部节点才是搬走 |
| 分裂叶子时忘了接 `next` | 单点查询正常，范围查询漏数据 | 先 `right.next = left.next`，再 `left.next = right` |
| 混淆「阶」的定义 | 键数上限差 1，甚至差一倍 | 先确认是最多 m 个孩子，还是最少 t 个孩子 |
| 认为 B+ 树单点查询一定比 B 树快 | 单次可能多走几层 | 优势在于整体更矮、更稳定、范围查询快 |

## 自测题

> [!QUESTION] 为什么说 B 树是「从根长高」的？
> 分裂只在同一层增加兄弟节点，不会让某个叶子变深。只有根分裂时才新增一层，此时所有叶子的深度同时加 1，所以叶子始终同层。

> [!QUESTION] 5 阶 B 树的非根节点，键数范围是多少？
> 孩子数在 ⌈5/2⌉ = 3 到 5 之间，键数是孩子数减 1，即 2 到 4 个。

> [!QUESTION] 三层 B+ 树查一行，通常要几次磁盘读？
> 最多 3 次。根和第二层加起来约 1171 页、不到 20 MB，一般都在内存里，实际常常只有叶子那 1 次。

> [!QUESTION] 主键从 8 字节换成 36 字节的字符串，三层能放的行数会怎样变化？
> 按 16 KB 页估算，分支数从 1170 降到 16384 / 42 ≈ 390，三层约 390² × 16 ≈ 243 万行，只剩九分之一。二级索引里也存主键，同样会变大。

> [!QUESTION] 内存里的有序表，为什么一般不用 B+ 树？
> B+ 树的优势来自减少读页次数。内存随机访问很快，红黑树和[跳表](#/practice/cache-skiplist)实现更简单、插入不用搬移节点内的数组。不过节点大小贴合 CPU 缓存行的 B 树在内存中也很快，一些语言的标准库就用它。
