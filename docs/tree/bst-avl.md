---
level: 进阶
tags: [二叉搜索树, AVL, 旋转, 平衡因子, 树高]
summary: 从二叉搜索树的查找、插入、删除讲到退化问题，再用四种旋转把高度压回 log n，并推出 AVL 的高度上界。
---

# 二叉搜索树与 AVL 树

> [!ABSTRACT] 一句话版本
> - 二叉搜索树（BST）：左子树**全部**小于根，右子树**全部**大于根。所有操作的代价都是树高。
> - 按顺序插入会退化成链，1 万个键就有 1 万层；AVL 要求每个节点左右高度差不超过 1，同样的数据只有 14 层。
> - 失衡只有四种形状，旋转后**中序不变**，只调整高矮。

## 一、它解决什么问题

有序数组能[二分查找](#/sort/binary-search)，但插入要搬移 O(n) 个元素；链表插入只改指针，但找位置要 O(n)。BST 想两样都要：把二分的「中间点」固定成节点，用指针连接。

```java
boolean contains(int key) {
    Node x = root;
    while (x != null && x.key != key) {
        x = key < x.key ? x.left : x.right;
    }
    return x != null;
}
```

每比较一次就排除一整棵子树，和二分是同一件事，区别在于**排除掉多少由树的形状决定**。中序遍历 BST 得到升序序列，这也是检查它的办法之一。

## 二、插入与删除

插入：像查找一样走到空位，把新节点挂上去，新节点总是叶子。

删除分三种情况，以图 1 左边的树为例：

| 要删的节点 | 处理 | 例子 |
| --- | --- | --- |
| 叶子 | 直接摘掉 | 删 20 |
| 只有一个孩子 | 孩子顶上来 | 删 60，65 接到 70 下面 |
| 有两个孩子 | 用后继（右子树最小值）的值覆盖它，再到右子树删后继 | 删 50，换成 60 |

<figure class="fig">
<svg viewBox="0 0 760 214" class="dg" role="img" aria-label="图 1：在二叉搜索树里删除 50，用后继 60 顶替">
<line class="l" x1="68.4" y1="117.6" x2="49.6" y2="140.4"/>
<line class="l" x1="87.6" y1="117.6" x2="106.4" y2="140.4"/>
<line class="l" x1="201.6" y1="163.6" x2="220.4" y2="186.4"/>
<line class="l" x1="255.2" y1="113.8" x2="204.8" y2="144.2"/>
<line class="l" x1="277.6" y1="117.6" x2="296.4" y2="140.4"/>
<line class="l" x1="141.2" y1="67.8" x2="90.8" y2="98.2"/>
<line class="l" x1="167.9" y1="65.6" x2="254.1" y2="100.4"/>
<circle class="b1" cx="40" cy="152" r="15"/>
<text class="tb" x="40" y="152" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="78" cy="106" r="15"/>
<text class="tb" x="78" y="106" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b1" cx="116" cy="152" r="15"/>
<text class="tb" x="116" y="152" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b4" cx="154" cy="60" r="15"/>
<text class="tb" x="154" y="60" text-anchor="middle" dominant-baseline="middle">50</text>
<circle class="b3" cx="192" cy="152" r="15"/>
<text class="tb" x="192" y="152" text-anchor="middle" dominant-baseline="middle">60</text>
<circle class="b1" cx="230" cy="198" r="15"/>
<text class="tb" x="230" y="198" text-anchor="middle" dominant-baseline="middle">65</text>
<circle class="b1" cx="268" cy="106" r="15"/>
<text class="tb" x="268" y="106" text-anchor="middle" dominant-baseline="middle">70</text>
<circle class="b1" cx="306" cy="152" r="15"/>
<text class="tb" x="306" y="152" text-anchor="middle" dominant-baseline="middle">80</text>
<line class="l" x1="480.2" y1="117.3" x2="459.8" y2="140.7"/>
<line class="l" x1="499.8" y1="117.3" x2="520.2" y2="140.7"/>
<line class="l" x1="640.2" y1="117.3" x2="619.8" y2="140.7"/>
<line class="l" x1="659.8" y1="117.3" x2="680.2" y2="140.7"/>
<line class="l" x1="557" y1="67.5" x2="503" y2="98.5"/>
<line class="l" x1="583" y1="67.5" x2="637" y2="98.5"/>
<circle class="b1" cx="450" cy="152" r="15"/>
<text class="tb" x="450" y="152" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="490" cy="106" r="15"/>
<text class="tb" x="490" y="106" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b1" cx="530" cy="152" r="15"/>
<text class="tb" x="530" y="152" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b3" cx="570" cy="60" r="15"/>
<text class="tb" x="570" y="60" text-anchor="middle" dominant-baseline="middle">60</text>
<circle class="b2" cx="610" cy="152" r="15"/>
<text class="tb" x="610" y="152" text-anchor="middle" dominant-baseline="middle">65</text>
<circle class="b1" cx="650" cy="106" r="15"/>
<text class="tb" x="650" y="106" text-anchor="middle" dominant-baseline="middle">70</text>
<circle class="b1" cx="690" cy="152" r="15"/>
<text class="tb" x="690" y="152" text-anchor="middle" dominant-baseline="middle">80</text>
<line class="la" x1="350" y1="106" x2="425" y2="106" marker-end="url(#arr-a)"/>
<text class="ta" x="388" y="90" text-anchor="middle" dominant-baseline="middle">删除 50</text>
<text class="ts" x="170" y="24" text-anchor="middle" dominant-baseline="middle">后继：右子树里最左的 60</text>
<text class="ts" x="570" y="24" text-anchor="middle" dominant-baseline="middle">60 顶上来，65 接到 70 的左边</text>
</svg>
<figcaption>图 1：删除有两个孩子的 50。先用后继的值覆盖它，再去右子树删掉后继；后继没有左孩子，删起来是简单情况</figcaption>
</figure>

```java
static Node delete(Node x, int key) {
    if (x == null) return null;
    if (key < x.key) {
        x.left = delete(x.left, key);
    } else if (key > x.key) {
        x.right = delete(x.right, key);
    } else {
        if (x.left == null) return x.right;
        if (x.right == null) return x.left;
        Node s = x.right;
        while (s.left != null) s = s.left;
        x.key = s.key;
        x.right = delete(x.right, s.key);
    }
    return x;
}
```

为什么选后继？顶替者必须大于左边所有、小于右边其余所有，只有前驱和后继满足。后继一定**没有左孩子**（否则左孩子更小，它才是后继），所以第二次删除必定落入前两种简单情况。

## 三、退化：BST 自己不保证高度

先按升序插入，再用固定种子打乱后插入，实测树高：

| 键数 | BST 升序插入 | BST 乱序插入 | AVL 升序插入 | AVL 乱序插入 | AVL 理论最高 |
| --- | --- | --- | --- | --- | --- |
| 1 000 | 1 000 | 27 | 10 | 12 | 14 |
| 10 000 | 10 000 | 30 | 14 | 16 | 18 |

数据随机时 BST 表现不错，问题是现实里的数据常常有序：自增 ID、时间戳。这时每次插入都走到最右边，n 个键总共要 O(n²)。

## 四、AVL：高度差超过 1 就旋转

每个节点记录自己的高度，**平衡因子 = 左高 − 右高**，只允许 −1、0、1。插入或删除后沿路返回时更新高度，发现 ±2 就修复。

<figure class="fig">
<svg viewBox="0 0 760 216" class="dg" role="img" aria-label="图 2：LL 型失衡，对 50 右旋">
<line class="l" x1="71.9" y1="163.1" x2="50.1" y2="186.9"/>
<line class="l" x1="113.9" y1="117.1" x2="92.1" y2="140.9"/>
<line class="l" x1="134.1" y1="117.1" x2="155.9" y2="140.9"/>
<line class="l" x1="194.8" y1="67.2" x2="137.2" y2="98.8"/>
<line class="l" x1="218.1" y1="71.1" x2="239.9" y2="94.9"/>
<circle class="b1" cx="40" cy="198" r="15"/>
<text class="tb" x="40" y="198" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b1" cx="82" cy="152" r="15"/>
<text class="tb" x="82" y="152" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="124" cy="106" r="15"/>
<text class="tb" x="124" y="106" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b3" cx="166" cy="152" r="15"/>
<text class="tb" x="166" y="152" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b4" cx="208" cy="60" r="15"/>
<text class="tb" x="208" y="60" text-anchor="middle" dominant-baseline="middle">50</text>
<circle class="b1" cx="250" cy="106" r="15"/>
<text class="tb" x="250" y="106" text-anchor="middle" dominant-baseline="middle">60</text>
<line class="l" x1="473.6" y1="116.8" x2="450.4" y2="141.2"/>
<line class="l" x1="605.6" y1="116.8" x2="582.4" y2="141.2"/>
<line class="l" x1="626.4" y1="116.8" x2="649.6" y2="141.2"/>
<line class="l" x1="517.6" y1="70.8" x2="494.4" y2="95.2"/>
<line class="l" x1="541.3" y1="66.9" x2="602.7" y2="99.1"/>
<circle class="b1" cx="440" cy="152" r="15"/>
<text class="tb" x="440" y="152" text-anchor="middle" dominant-baseline="middle">10</text>
<circle class="b1" cx="484" cy="106" r="15"/>
<text class="tb" x="484" y="106" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="528" cy="60" r="15"/>
<text class="tb" x="528" y="60" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b3" cx="572" cy="152" r="15"/>
<text class="tb" x="572" y="152" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b4" cx="616" cy="106" r="15"/>
<text class="tb" x="616" y="106" text-anchor="middle" dominant-baseline="middle">50</text>
<circle class="b1" cx="660" cy="152" r="15"/>
<text class="tb" x="660" y="152" text-anchor="middle" dominant-baseline="middle">60</text>
<line class="la" x1="320" y1="106" x2="415" y2="106" marker-end="url(#arr-a)"/>
<text class="ta" x="367" y="90" text-anchor="middle" dominant-baseline="middle">右旋 50</text>
<text class="ts" x="150" y="24" text-anchor="middle" dominant-baseline="middle">50 的左边高 3、右边高 1</text>
<text class="ts" x="550" y="24" text-anchor="middle" dominant-baseline="middle">高度从 4 降回 3，中序不变</text>
</svg>
<figcaption>图 2：右旋后 30 成为新根，它原来的右子树 40 改挂到 50 的左边。40 本来就在 30 和 50 之间，顺序没有破坏</figcaption>
</figure>

```java
static Node rotateRight(Node x) {
    Node y = x.left;
    x.left = y.right;
    y.right = x;
    update(x);
    update(y);
    return y;
}
```

旋转只动三个指针，O(1)。`update` 的顺序不能反：x 已经变成 y 的孩子，要先算 x，再算 y。

图 2 是「左孩子的左边高」（LL）。如果是「左孩子的**右边**高」（LR），直接右旋没有用：高的那棵子树会被改挂到另一边，依旧失衡。先对左孩子左旋，变成 LL，再右旋：

<figure class="fig">
<svg viewBox="0 0 760 214" class="dg" role="img" aria-label="图 3：LR 型失衡需要两次旋转">
<line class="l" x1="105.5" y1="161.6" x2="122.5" y2="182.4"/>
<line class="l" x1="50.5" y1="117.6" x2="33.5" y2="138.4"/>
<line class="l" x1="69.5" y1="117.6" x2="86.5" y2="138.4"/>
<line class="l" x1="154.1" y1="67.7" x2="73.9" y2="100.3"/>
<line class="l" x1="177.5" y1="73.6" x2="194.5" y2="94.4"/>
<circle class="b1" cx="24" cy="150" r="15"/>
<text class="tb" x="24" y="150" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="60" cy="106" r="15"/>
<text class="tb" x="60" y="106" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b3" cx="96" cy="150" r="15"/>
<text class="tb" x="96" y="150" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b1" cx="132" cy="194" r="15"/>
<text class="tb" x="132" y="194" text-anchor="middle" dominant-baseline="middle">45</text>
<circle class="b4" cx="168" cy="62" r="15"/>
<text class="tb" x="168" y="62" text-anchor="middle" dominant-baseline="middle">50</text>
<circle class="b1" cx="204" cy="106" r="15"/>
<text class="tb" x="204" y="106" text-anchor="middle" dominant-baseline="middle">60</text>
<line class="l" x1="308.5" y1="161.6" x2="291.5" y2="182.4"/>
<line class="l" x1="344.5" y1="117.6" x2="327.5" y2="138.4"/>
<line class="l" x1="363.5" y1="117.6" x2="380.5" y2="138.4"/>
<line class="l" x1="413.2" y1="69.8" x2="366.8" y2="98.2"/>
<line class="l" x1="435.5" y1="73.6" x2="452.5" y2="94.4"/>
<circle class="b1" cx="282" cy="194" r="15"/>
<text class="tb" x="282" y="194" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="318" cy="150" r="15"/>
<text class="tb" x="318" y="150" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b3" cx="354" cy="106" r="15"/>
<text class="tb" x="354" y="106" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b1" cx="390" cy="150" r="15"/>
<text class="tb" x="390" y="150" text-anchor="middle" dominant-baseline="middle">45</text>
<circle class="b4" cx="426" cy="62" r="15"/>
<text class="tb" x="426" y="62" text-anchor="middle" dominant-baseline="middle">50</text>
<circle class="b1" cx="462" cy="106" r="15"/>
<text class="tb" x="462" y="106" text-anchor="middle" dominant-baseline="middle">60</text>
<line class="l" x1="576.5" y1="117.6" x2="559.5" y2="138.4"/>
<line class="l" x1="684.5" y1="117.6" x2="667.5" y2="138.4"/>
<line class="l" x1="703.5" y1="117.6" x2="720.5" y2="138.4"/>
<line class="l" x1="612.5" y1="73.6" x2="595.5" y2="94.4"/>
<line class="l" x1="634.8" y1="69.8" x2="681.2" y2="98.2"/>
<circle class="b1" cx="550" cy="150" r="15"/>
<text class="tb" x="550" y="150" text-anchor="middle" dominant-baseline="middle">20</text>
<circle class="b1" cx="586" cy="106" r="15"/>
<text class="tb" x="586" y="106" text-anchor="middle" dominant-baseline="middle">30</text>
<circle class="b3" cx="622" cy="62" r="15"/>
<text class="tb" x="622" y="62" text-anchor="middle" dominant-baseline="middle">40</text>
<circle class="b1" cx="658" cy="150" r="15"/>
<text class="tb" x="658" y="150" text-anchor="middle" dominant-baseline="middle">45</text>
<circle class="b4" cx="694" cy="106" r="15"/>
<text class="tb" x="694" y="106" text-anchor="middle" dominant-baseline="middle">50</text>
<circle class="b1" cx="730" cy="150" r="15"/>
<text class="tb" x="730" y="150" text-anchor="middle" dominant-baseline="middle">60</text>
<line class="la" x1="222" y1="106" x2="264" y2="106" marker-end="url(#arr-a)"/>
<line class="la" x1="480" y1="106" x2="522" y2="106" marker-end="url(#arr-a)"/>
<text class="ts" x="243" y="90" text-anchor="middle" dominant-baseline="middle">左旋 30</text>
<text class="ts" x="501" y="90" text-anchor="middle" dominant-baseline="middle">右旋 50</text>
<text class="ts" x="114" y="24" text-anchor="middle" dominant-baseline="middle">插入 45：30 的右边更高</text>
<text class="ts" x="372" y="24" text-anchor="middle" dominant-baseline="middle">变成 LL 型</text>
<text class="ts" x="640" y="24" text-anchor="middle" dominant-baseline="middle">40 成为新根</text>
</svg>
<figcaption>图 3：高的一侧拐了弯，要先把它掰直，再按 LL 处理。最终总是三个键里的中间值当根</figcaption>
</figure>

四种情况汇总：

| 类型 | 判断 | 动作 | 例子（依次插入） | 结果的根 |
| --- | --- | --- | --- | --- |
| LL | 左高，左孩子的左边不低于右边 | 右旋 | 50 30 60 20 40 10 | 30 |
| RR | 右高，右孩子的右边不低于左边 | 左旋 | 50 40 70 60 80 90 | 70 |
| LR | 左高，左孩子的右边更高 | 左孩子左旋，再右旋 | 50 30 60 20 40 45 | 40 |
| RL | 右高，右孩子的左边更高 | 右孩子右旋，再左旋 | 50 40 70 60 80 55 | 60 |

代码里把四种情况合成两个分支：

```java
Node rebalance(Node x) {
    update(x);
    int bf = height(x.left) - height(x.right);
    if (bf > 1) {
        boolean inner = height(x.left.left) < height(x.left.right);
        if (inner) x.left = rotateLeft(x.left);        // LR 先掰直
        return rotateRight(x);
    }
    if (bf < -1) {
        boolean inner = height(x.right.right) < height(x.right.left);
        if (inner) x.right = rotateRight(x.right);     // RL 先掰直
        return rotateLeft(x);
    }
    return x;
}
```

## 例子：依次插入 30 20 10 40 50 25 5 7

`k(左,右)` 表示子树，`-` 表示空：

| 插入 | 触发 | 插入后的树 |
| --- | --- | --- |
| 30 | — | `30` |
| 20 | — | `30(20,-)` |
| 10 | LL，在 30 | `20(10,30)` |
| 40 | — | `20(10,30(-,40))` |
| 50 | RR，在 30 | `20(10,40(30,50))` |
| 25 | RL，在 20 | `30(20(10,25),40(-,50))` |
| 5 | — | `30(20(10(5,-),25),40(-,50))` |
| 7 | LR，在 10 | `30(20(7(5,10),25),40(-,50))` |

看插入 25 的那一步：25 从 20 往右，再从 40 往左，挂在 30 下面。20 的右边高 3、左边高 1，且高的一侧拐了弯，所以先右旋 40，再左旋 20，30 成为新根，25 改挂到 20 的右边。

## 深化：高度上界，以及删除为什么更麻烦

**最高能有多高？** 反过来问：高度为 h 的 AVL 树最少要几个节点？根、一棵高 h−1 的子树、一棵高 h−2 的子树，都取最少：

```text
N(h) = N(h-1) + N(h-2) + 1
h      0  1  2  3  4   5   6   7
N(h)   0  1  2  4  7  12  20  33
```

和斐波那契数列同一个增长速度，约每层 1.618 倍，由此推出 **h < 1.4405·log₂(n+2) − 0.3277**。N(28) = 832 039，N(29) = 1 346 268，所以 100 万个键的 AVL 树最多 28 层，而理想的最矮高度是 20 层。

**插入最多修一次**：插入让某棵子树长高 1，旋转后恰好恢复成插入前的高度，上面的祖先感觉不到变化。

**删除可能一路修到根**：旋转后子树可能比删除前**矮** 1，于是父节点也可能失衡。用上面「节点最少」的树来试，删掉最右边的节点：

| 树高 | 节点数 | 触发的修复次数 |
| --- | --- | --- |
| 5 | 12 | 2 |
| 7 | 33 | 3 |
| 9 | 88 | 4 |

修复次数随高度增长，最坏 O(log n)。写入频繁时，旋转次数有常数上限的[红黑树](#/tree/red-black)更常用；读多写少、希望树更矮时，AVL 有优势。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 只检查「左孩子 < 根 < 右孩子」 | `50(30(20,60),70)` 被判为合法，其实 60 在 50 的左边 | 递归时带上下界，或检查中序是否严格递增 |
| 上下界用 `int` 的最小、最大值 | 键恰好等于 `Integer.MIN_VALUE` 时误判 | 上下界用 `long`，或用 `null` 表示无界 |
| 左孩子两侧等高时当成 LR | 删除后会出现这种情况，双旋之后仍然失衡 | 等高按 LL 处理，判断用严格小于 |
| 旋转后忘记返回新根 | 父节点还指着旧根，一部分节点丢失 | 写成 `x.left = insert(x.left, key)` |
| 旋转时先更新新根的高度 | 新根用到了旧根的过期高度 | 先更新下沉的节点 |

验证 BST 的正确写法：

```java
static boolean isBst(Node x, long lo, long hi) {
    if (x == null) return true;
    if (x.key <= lo || x.key >= hi) return false;
    return isBst(x.left, lo, x.key) && isBst(x.right, x.key, hi);
}
```

## 自测题

> [!QUESTION] 按 1、2、3、4、5、6、7 的顺序插入 AVL 树，最后是什么样子？
> 恰好是满二叉树：根 4，左子树 2(1,3)，右子树 6(5,7)，高度 3。普通 BST 会得到 7 层的链。

> [!QUESTION] LR 型为什么不能只做一次右旋？
> 例如 `30(10(-,20),-)`，右旋 30 得到 `10(-,30(20,-))`，高度还是 3，只是左高变成了右高。20 是三者的中间值，必须由它当根，所以要先左旋 10。

> [!QUESTION] 旋转为什么不会破坏 BST 的顺序？
> 右旋把 `A y B x C`（中序）从 x 为根改成 y 为根，中序还是 `A y B x C`。唯一换父节点的是 B，它的键本来就大于 y、小于 x，挂到 x 左边正合适。

> [!QUESTION] AVL 查找 100 万个键，最多比较多少次？
> 最多 28 次，因为 29 层至少需要 1 346 268 个节点。完美平衡时是 20 次。

> [!QUESTION] 删除有两个孩子的节点时，能不能用前驱代替后继？
> 可以。前驱是左子树的最大值，同样满足大小关系，而且没有右孩子。始终固定用一侧会让普通 BST 在大量删除后逐渐偏斜，可以交替使用。
