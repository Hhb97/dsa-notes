---
level: 深入
tags: [红黑树, 旋转, 变色, 2-3-4 树, TreeMap, 平衡树]
summary: 借 2-3-4 树理解红黑树的五条性质，逐步推演插入修复的变色与旋转，并用实测对比它与 AVL 的取舍。
---

# 红黑树：性质、旋转与插入修复

> [!ABSTRACT] 一句话版本
> - 红黑树用「红节点不能相连、黑高处处相等」保证最长路径不超过最短路径的 2 倍，高度 ≤ 2·log₂(n+1)。
> - 它就是 2-3-4 树的二叉写法：**红节点和它的黑父亲属于同一个节点**。变色对应节点分裂，旋转对应节点内部换个摆法。
> - 插入后只看叔叔：**叔红变色往上推，叔黑旋转就结束**，旋转最多 2 次。

## 一、它解决什么问题

[AVL 树](#/tree/bst-avl)平衡得很严，但删除可能从叶子一路旋转到根。红黑树放宽了平衡条件：允许一边最多是另一边的 2 倍高，换来的是**每次插入最多 2 次旋转、删除最多 3 次旋转**，其余只是改颜色。`TreeMap`、`TreeSet`、[`HashMap` 树化后的桶](#/linear/hash)，以及 Linux 内核里的许多有序集合都用它。

五条性质：

1. 每个节点是红色或黑色；
2. 根是黑色；
3. 空位（NIL）视为黑色；
4. **红节点的孩子都是黑色**，即没有红红相连；
5. 从任一节点往下走到任一 NIL，经过的**黑节点数相同**，这个数叫黑高。

由 4、5 直接得到高度上界：两条路径的黑节点一样多，最短的全黑，最长的红黑交替，所以最长不超过最短的 2 倍。

## 二、颜色是什么：看 2-3-4 树

五条性质背下来容易忘，换个角度就自然了。2-3-4 树的每个节点可以有 1～3 个键、2～4 个孩子，所有叶子在同一层。把每个红节点并进它的黑父亲：

<figure class="fig">
<svg viewBox="0 0 760 236" class="dg" role="img" aria-label="图 1：同一组键的红黑树和 2-3-4 树">
<line class="l" x1="61.9" y1="159.1" x2="40.1" y2="182.9"/>
<line class="l" x1="103.9" y1="113.1" x2="82.1" y2="136.9"/>
<line class="l" x1="124.1" y1="113.1" x2="145.9" y2="136.9"/>
<line class="l" x1="271.9" y1="113.1" x2="250.1" y2="136.9"/>
<line class="l" x1="292.1" y1="113.1" x2="313.9" y2="136.9"/>
<line class="l" x1="184.8" y1="63.2" x2="127.2" y2="94.8"/>
<line class="l" x1="211.2" y1="63.2" x2="268.8" y2="94.8"/>
<circle class="b4" cx="30" cy="194" r="15"/>
<text class="tb" x="30" y="194" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b" cx="72" cy="148" r="15"/>
<text class="tb" x="72" y="148" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b4" cx="114" cy="102" r="15"/>
<text class="tb" x="114" y="102" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b" cx="156" cy="148" r="15"/>
<text class="tb" x="156" y="148" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b" cx="198" cy="56" r="15"/>
<text class="tb" x="198" y="56" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b" cx="240" cy="148" r="15"/>
<text class="tb" x="240" y="148" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b4" cx="282" cy="102" r="15"/>
<text class="tb" x="282" y="102" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="324" cy="148" r="15"/>
<text class="tb" x="324" y="148" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="180" y="22" text-anchor="middle" dominant-baseline="middle">红黑树（红色圆是红节点，灰色圆是黑节点）</text>
<text class="ts" x="575" y="22" text-anchor="middle" dominant-baseline="middle">把红节点并进它的黑父亲</text>
<rect class="b4" x="520" y="50" width="36" height="32"/>
<text class="tb" x="538" y="66" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="556" y="50" width="36" height="32"/>
<text class="tb" x="574" y="66" text-anchor="middle" dominant-baseline="middle">12</text>
<rect class="b4" x="592" y="50" width="36" height="32"/>
<text class="tb" x="610" y="66" text-anchor="middle" dominant-baseline="middle">20</text>
<line class="l" x1="520" y1="82" x2="466" y2="136"/>
<rect class="b4" x="430" y="136" width="36" height="32"/>
<text class="tb" x="448" y="152" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="466" y="136" width="36" height="32"/>
<text class="tb" x="484" y="152" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="l" x1="556" y1="82" x2="548" y2="136"/>
<rect class="b" x="530" y="136" width="36" height="32"/>
<text class="tb" x="548" y="152" text-anchor="middle" dominant-baseline="middle">10</text>
<line class="l" x1="592" y1="82" x2="608" y2="136"/>
<rect class="b" x="590" y="136" width="36" height="32"/>
<text class="tb" x="608" y="152" text-anchor="middle" dominant-baseline="middle">15</text>
<line class="l" x1="628" y1="82" x2="668" y2="136"/>
<rect class="b" x="650" y="136" width="36" height="32"/>
<text class="tb" x="668" y="152" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ta" x="575" y="196" text-anchor="middle" dominant-baseline="middle">所有叶子在同一层 = 黑高处处相等</text>
<text class="ts" x="180" y="222" text-anchor="middle" dominant-baseline="middle">任何一条到底的路径都经过 2 个黑节点（再加空位 NIL 共 3 个）</text>
</svg>
<figcaption>图 1：红黑树是 2-3-4 树的二叉写法。12 吸收红孩子 5 和 20，成为一个有 3 个键、4 个孩子的节点</figcaption>
</figure>

| 2-3-4 树 | 红黑树 |
| --- | --- |
| 1 个键的节点 | 黑节点，没有红孩子 |
| 2 个键的节点 | 黑节点 + 1 个红孩子（左或右都行） |
| 3 个键的节点 | 黑节点 + 2 个红孩子 |
| 叶子都在同一层 | 黑高处处相等 |
| 节点最多 3 个键 | 不能红红相连 |

[B 树](#/tree/b-tree)插入时节点满了就分裂，把中间键送到上一层。红黑树的修复做的是同一件事，只是用颜色表达。

## 三、插入：为什么新节点染红

新节点总是挂在叶子的位置。染黑，这条路径立刻多一个黑节点，性质 5 被破坏，而且影响一大片；染红，最多只违反性质 4，并且只在它和父节点之间，是**局部问题**。

修复时父节点 p 是红色，所以祖父 g 一定存在且是黑色。只需看叔叔 u（p 的兄弟）：

| 情况 | 动作 | 对应 2-3-4 树 | 之后 |
| --- | --- | --- | --- |
| p 是黑 | 什么都不做 | 节点有空位，直接放入 | 结束 |
| p 红，u 红 | p、u 变黑，g 变红 | 节点已有 3 个键，分裂，中间键 g 上移 | 以 g 为新节点继续往上看 |
| p 红，u 黑，z 在**内侧** | 对 p 旋转 | 把三个键排成一条线 | 转成外侧情况 |
| p 红，u 黑，z 在**外侧** | p 变黑、g 变红，对 g 旋转 | 让中间键当代表 | 结束 |

「内侧」指 z、p、g 拐了弯，例如 p 是左孩子而 z 是右孩子。

```java
void fixAfterInsert(Node z) {
    while (isRed(z.parent)) {
        Node p = z.parent, g = p.parent;
        boolean left = p == g.left;
        Node u = left ? g.right : g.left;
        if (isRed(u)) {                              // 叔红：变色，问题上移两层
            p.color = u.color = BLACK;
            g.color = RED;
            z = g;
            continue;
        }
        if (z == (left ? p.right : p.left)) {        // 内侧：先掰直
            if (left) rotateLeft(p);
            else rotateRight(p);
            p = z;
        }
        p.color = BLACK;                             // 外侧：变色 + 旋转，结束
        g.color = RED;
        if (left) rotateRight(g);
        else rotateLeft(g);
        break;
    }
    root.color = BLACK;
}
```

循环不变量：整棵树**最多只有一处违规**，就是 z 和它的父节点同为红色。最后一行处理变色一直推到根的情况，根从红改黑，所有路径同时加 1，黑高仍然相等。

带父指针的旋转，比 AVL 页的版本多维护三处 `parent`：

```java
void rotateLeft(Node x) {
    Node y = x.right;
    x.right = y.left;
    if (y.left != null) y.left.parent = x;
    replaceChild(x, y);          // 让 y 顶替 x 在父节点下的位置
    y.left = x;
    x.parent = y;
}
```

## 例子：依次插入 10 20 30 15 12 5 3 1

`*` 表示红节点，`k(左,右)` 表示子树，`-` 表示空：

| 插入 | 动作 | 红黑树 | 对应的 2-3-4 树 |
| --- | --- | --- | --- |
| 10 | 根变黑 | `10` | `[10]` |
| 20 | 父黑，无需处理 | `10(-,*20)` | `[10 20]` |
| 30 | 左旋 10 | `20(*10,*30)` | `[10 20 30]` |
| 15 | 变色，祖父 20 | `20(10(-,*15),30)` | `[20]([10 15],[30])` |
| 12 | 右旋 15，左旋 10 | `20(12(*10,*15),30)` | `[20]([10 12 15],[30])` |
| 5 | 变色，祖父 12 | `20(*12(10(*5,-),15),30)` | `[12 20]([5 10],[15],[30])` |
| 3 | 右旋 10 | `20(*12(5(*3,*10),15),30)` | `[12 20]([3 5 10],[15],[30])` |
| 1 | 变色，祖父 5；右旋 20 | `12(*5(3(*1,-),10),*20(15,30))` | `[5 12 20]([1 3],[10],[15],[30])` |

对照最后一列：凡是「变色」的行，2-3-4 树都发生了分裂；只有旋转的行，键只是加进了原有节点。

插入 12 是内侧情况，要转两次：

<figure class="fig">
<svg viewBox="0 0 760 200" class="dg" role="img" aria-label="图 2：插入 12 触发内侧情况，先右旋 15 再左旋 10">
<line class="l" x1="109.7" y1="146.9" x2="90.3" y2="167.1"/>
<line class="l" x1="53.3" y1="101" x2="106.7" y2="129"/>
<line class="l" x1="145.8" y1="57" x2="54.2" y2="89"/>
<line class="l" x1="170.3" y1="62.9" x2="189.7" y2="83.1"/>
<circle class="b" cx="40" cy="94" r="15"/>
<text class="tb" x="40" y="94" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b4" cx="80" cy="178" r="15"/>
<text class="tb" x="80" y="178" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b4" cx="120" cy="136" r="15"/>
<text class="tb" x="120" y="136" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b" cx="160" cy="52" r="15"/>
<text class="tb" x="160" y="52" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="200" cy="94" r="15"/>
<text class="tb" x="200" y="94" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="120" y="20" text-anchor="middle" dominant-baseline="middle">插入 12：叔叔是空（黑）</text>
<line class="l" x1="350.3" y1="146.9" x2="369.7" y2="167.1"/>
<line class="l" x1="310.3" y1="104.9" x2="329.7" y2="125.1"/>
<line class="l" x1="405.8" y1="57" x2="314.2" y2="89"/>
<line class="l" x1="430.3" y1="62.9" x2="449.7" y2="83.1"/>
<circle class="b" cx="300" cy="94" r="15"/>
<text class="tb" x="300" y="94" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b4" cx="340" cy="136" r="15"/>
<text class="tb" x="340" y="136" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b4" cx="380" cy="178" r="15"/>
<text class="tb" x="380" y="178" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b" cx="420" cy="52" r="15"/>
<text class="tb" x="420" y="52" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="460" cy="94" r="15"/>
<text class="tb" x="460" y="94" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="380" y="20" text-anchor="middle" dominant-baseline="middle">右旋 15，掰直</text>
<line class="l" x1="589.7" y1="104.9" x2="570.3" y2="125.1"/>
<line class="l" x1="610.3" y1="104.9" x2="629.7" y2="125.1"/>
<line class="l" x1="666.7" y1="59" x2="613.3" y2="87"/>
<line class="l" x1="690.3" y1="62.9" x2="709.7" y2="83.1"/>
<circle class="b4" cx="560" cy="136" r="15"/>
<text class="tb" x="560" y="136" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b" cx="600" cy="94" r="15"/>
<text class="tb" x="600" y="94" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b4" cx="640" cy="136" r="15"/>
<text class="tb" x="640" y="136" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b" cx="680" cy="52" r="15"/>
<text class="tb" x="680" y="52" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="720" cy="94" r="15"/>
<text class="tb" x="720" y="94" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="640" y="20" text-anchor="middle" dominant-baseline="middle">变色并左旋 10</text>
<line class="la" x1="206" y1="60" x2="272" y2="60" marker-end="url(#arr-a)"/>
<line class="la" x1="466" y1="60" x2="532" y2="60" marker-end="url(#arr-a)"/>
</svg>
<figcaption>图 2：内侧情况。中间那棵树仍然是红红相连，说明只转一次不够；最终 10、12、15 的中间值 12 变黑并当上子树的根</figcaption>
</figure>

插入 1 是最完整的一步，变色之后问题上移，再旋转收尾：

<figure class="fig">
<svg viewBox="0 0 760 234" class="dg" role="img" aria-label="图 3：插入 1，先变色再旋转">
<line class="l" x1="45.6" y1="183.2" x2="32.4" y2="200.8"/>
<line class="l" x1="75.6" y1="143.2" x2="62.4" y2="160.8"/>
<line class="l" x1="92.4" y1="143.2" x2="105.6" y2="160.8"/>
<line class="l" x1="132.4" y1="99.8" x2="95.6" y2="124.2"/>
<line class="l" x1="152.4" y1="103.2" x2="165.6" y2="120.8"/>
<line class="l" x1="192.4" y1="59.8" x2="155.6" y2="84.2"/>
<line class="l" x1="212.4" y1="63.2" x2="225.6" y2="80.8"/>
<circle class="b4" cx="24" cy="212" r="14"/>
<text class="tb" x="24" y="212" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b4" cx="54" cy="172" r="14"/>
<text class="tb" x="54" y="172" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b" cx="84" cy="132" r="14"/>
<text class="tb" x="84" y="132" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b4" cx="114" cy="172" r="14"/>
<text class="tb" x="114" y="172" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b4" cx="144" cy="92" r="14"/>
<text class="tb" x="144" y="92" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b" cx="174" cy="132" r="14"/>
<text class="tb" x="174" y="132" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b" cx="204" cy="52" r="14"/>
<text class="tb" x="204" y="52" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="234" cy="92" r="14"/>
<text class="tb" x="234" y="92" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="124" y="20" text-anchor="middle" dominant-baseline="middle">插入 1：叔叔 10 是红</text>
<line class="l" x1="301.6" y1="183.2" x2="288.4" y2="200.8"/>
<line class="l" x1="331.6" y1="143.2" x2="318.4" y2="160.8"/>
<line class="l" x1="348.4" y1="143.2" x2="361.6" y2="160.8"/>
<line class="l" x1="388.4" y1="99.8" x2="351.6" y2="124.2"/>
<line class="l" x1="408.4" y1="103.2" x2="421.6" y2="120.8"/>
<line class="l" x1="448.4" y1="59.8" x2="411.6" y2="84.2"/>
<line class="l" x1="468.4" y1="63.2" x2="481.6" y2="80.8"/>
<circle class="b4" cx="280" cy="212" r="14"/>
<text class="tb" x="280" y="212" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b" cx="310" cy="172" r="14"/>
<text class="tb" x="310" y="172" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b4" cx="340" cy="132" r="14"/>
<text class="tb" x="340" y="132" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b" cx="370" cy="172" r="14"/>
<text class="tb" x="370" y="172" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b4" cx="400" cy="92" r="14"/>
<text class="tb" x="400" y="92" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b" cx="430" cy="132" r="14"/>
<text class="tb" x="430" y="132" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b" cx="460" cy="52" r="14"/>
<text class="tb" x="460" y="52" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="490" cy="92" r="14"/>
<text class="tb" x="490" y="92" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="380" y="20" text-anchor="middle" dominant-baseline="middle">变色：问题上移到 5</text>
<line class="l" x1="557.6" y1="143.2" x2="544.4" y2="160.8"/>
<line class="l" x1="587.6" y1="103.2" x2="574.4" y2="120.8"/>
<line class="l" x1="604.4" y1="103.2" x2="617.6" y2="120.8"/>
<line class="l" x1="707.6" y1="103.2" x2="694.4" y2="120.8"/>
<line class="l" x1="724.4" y1="103.2" x2="737.6" y2="120.8"/>
<line class="l" x1="644.4" y1="59.8" x2="607.6" y2="84.2"/>
<line class="l" x1="667.6" y1="59.8" x2="704.4" y2="84.2"/>
<circle class="b4" cx="536" cy="172" r="14"/>
<text class="tb" x="536" y="172" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b" cx="566" cy="132" r="14"/>
<text class="tb" x="566" y="132" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b4" cx="596" cy="92" r="14"/>
<text class="tb" x="596" y="92" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b" cx="626" cy="132" r="14"/>
<text class="tb" x="626" y="132" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b" cx="656" cy="52" r="14"/>
<text class="tb" x="656" y="52" text-anchor="middle" dominant-baseline="middle">12</text>
<circle class="b" cx="686" cy="132" r="14"/>
<text class="tb" x="686" y="132" text-anchor="middle" dominant-baseline="middle">15</text>
<circle class="b4" cx="716" cy="92" r="14"/>
<text class="tb" x="716" y="92" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b" cx="746" cy="132" r="14"/>
<text class="tb" x="746" y="132" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="ts" x="636" y="20" text-anchor="middle" dominant-baseline="middle">叔叔 30 是黑：右旋 20</text>
<line class="la" x1="232" y1="60" x2="266" y2="60" marker-end="url(#arr-a)"/>
<line class="la" x1="486" y1="60" x2="520" y2="60" marker-end="url(#arr-a)"/>
</svg>
<figcaption>图 3：变色把冲突交给上面两层，旋转则在原地结束。5 与父亲 12 又是红红相连，但这次叔叔是黑，一次旋转解决</figcaption>
</figure>

## 四、怎么验证一棵红黑树

写完实现，最有用的不是盯着图看，而是每次操作后跑一遍性质检查。一次递归可以同时验证三条：

```java
static int blackHeight(Node x, long lo, long hi) {
    if (x == null) return 1;                                     // NIL 是黑色
    if (x.key <= lo || x.key >= hi) throw new IllegalStateException("顺序错误 " + x.key);
    if (isRed(x) && (isRed(x.left) || isRed(x.right)))
        throw new IllegalStateException("红红相连 " + x.key);
    int l = blackHeight(x.left, lo, x.key);
    int r = blackHeight(x.right, x.key, hi);
    if (l != r) throw new IllegalStateException("黑高不等 " + x.key);
    return l + (isRed(x) ? 0 : 1);
}
```

本页代码用 300 轮随机插入，每次插入后都做这项检查，并与 `TreeSet` 对拍。

删除的修复更繁琐：删掉黑节点会让一条路径少一个黑，要向兄弟借，或与兄弟合并后把缺口往上推，正好对应 B 树的「借键」与「合并」。面试通常只问到这个程度，实现细节可以对照 `TreeMap` 的 `fixAfterDeletion`。

## 深化：红黑树真的比 AVL 高很多吗

理论上界：高度 h 的红黑树最少需要的节点数，h 为偶数时是 2·2^(h/2) − 2。37 层至少 786 430 个，38 层至少 1 048 574 个，所以 100 万个键最多 37 层；AVL 是 28 层。

实测（同样的键、同样的打乱顺序）：

| 键数 | 插入顺序 | 红黑树高 | AVL 树高 | 红黑树旋转 | 红黑树变色 |
| --- | --- | --- | --- | --- | --- |
| 1 000 | 升序 | 17 | 10 | 983 | 978 |
| 1 000 | 乱序 | 12 | 12 | 612 | 517 |
| 10 000 | 升序 | 24 | 14 | 9 976 | 9 971 |
| 10 000 | 乱序 | 16 | 16 | 5 848 | 5 118 |

- **乱序时两者一样高**，查找没有区别；升序插入时红黑树明显更高，因为右侧总是红黑交替。
- 旋转平均每次插入不到 1 次；变色虽然单次最坏 O(log n)，平均每次插入也不到 1 次。
- 所以选型要看写入模式：增删频繁选红黑树，建好之后几乎只读、又常按顺序插入的，AVL 更矮。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 新节点染黑 | 插入第 2 个键就破坏黑高：左边 1 个黑节点，右边 2 个 | 新节点染红 |
| 内侧情况只转一次 | `10(-,15(12,-))` 左旋后是 `15(*10(-,*12),-)`，还是红红相连 | 先对父节点转，再对祖父转 |
| 判断叔叔颜色时没考虑空 | 空指针异常 | `isRed(null)` 返回 false |
| 变色后没有继续向上检查 | 祖父变红后可能和曾祖父冲突 | `z = g` 后继续循环 |
| 认为红黑树「红黑节点数相等」 | 理解错误 | 相等的是每条路径上的**黑节点数** |

## 自测题

> [!QUESTION] 为什么最长路径不会超过最短路径的 2 倍？
> 每条路径的黑节点数相同，设为 b。最短路径可以全黑，长 b；最长路径在每个黑节点后面最多插一个红节点，长 2b。红节点不能相连，所以插不了更多。

> [!QUESTION] 插入时父节点是红色，为什么祖父一定存在而且是黑色？
> 根必须是黑色，红色的父节点不可能是根，所以它有父亲；插入前树是合法的，没有红红相连，所以祖父是黑色。

> [!QUESTION] 叔叔是红色时，为什么不旋转？
> g、p、u 加上新节点相当于 2-3-4 树里的 4 个键，超出上限 3，必须分裂。p、u 变黑就是分成两个节点，g 变红就是把中间键并到上一层，结构不用动。

> [!QUESTION] 全是黑节点的二叉搜索树可以是合法的红黑树吗？
> 可以，但必须是满二叉树。没有红节点时，黑高相等就是所有路径一样长。例如 3 个键的 `20(10,30)` 全黑合法。

> [!QUESTION] 数据库索引为什么不用红黑树？
> 100 万个键的红黑树有 20～37 层，每下一层可能是一次磁盘读。B+ 树一个节点放上千个键，三四层就够。红黑树适合数据全在内存的场景。
