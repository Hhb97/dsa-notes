---
level: 基础
tags: [二叉树, 遍历, 递归, 层序遍历, 重建二叉树, 最近公共祖先]
summary: 用一棵 8 个节点的树讲清四种遍历的递归与迭代写法，再学会从子树收集信息，解决重建、直径和公共祖先。
---

# 二叉树与遍历

> [!ABSTRACT] 一句话版本
> - 前、中、后序只差在**根什么时候处理**；层序用队列，一次处理一整层。
> - 大部分二叉树题都是同一句话：**左右子树各给我一个答案，我怎么拼出自己的答案**。
> - 遍历的时间是 O(n)，递归空间是 O(h)：平衡时 h ≈ log n，退化成链时 h = n，会爆栈。

## 一、先把几个量说清楚

二叉树的每个节点最多有两个孩子，**左右有别**：只有左孩子和只有右孩子是两棵不同的树。本页约定**高度按节点层数算**，空树为 0，单节点为 1（有的书按边数算，会差 1，读题时先确认）。

三个常用结论：

| 结论 | 原因 | 本页的树 |
| --- | --- | --- |
| 高度 h 最多 2ʰ − 1 个节点 | 每层最多翻倍：1 + 2 + 4 + … | h = 4，最多 15 个，实有 8 个 |
| n 个节点，高度至少 ⌈log₂(n+1)⌉ | 上一条反过来 | 100 万个节点至少 20 层 |
| 叶子数 = 度为 2 的节点数 + 1 | 每出现一个分叉，末端就多一个 | 叶子 4、7、8，分叉 1、2，3 = 2 + 1 |

存储有两种方式。链式最通用：每个节点存值和左右指针。数组存法把根放在下标 0，`i` 的孩子放在 `2i+1`、`2i+2`，省掉指针，但**空位也要占格子**：本页 8 个节点的最大下标是 13，要 14 格；如果 8 个节点是一条只有右孩子的链，最后一个下标是 254，要 255 格。所以数组存法只适合完全二叉树，典型例子是[堆](#/tree/heap)。

## 二、四种遍历

<figure class="fig">
<svg viewBox="0 0 760 216" class="dg" role="img" aria-label="图 1：8 个节点的二叉树以及它的四种遍历结果">
<line class="l" x1="150.4" y1="137.5" x2="129.6" y2="162.5"/>
<line class="l" x1="70.4" y1="89.5" x2="49.6" y2="114.5"/>
<line class="l" x1="92.9" y1="85.7" x2="147.1" y2="118.3"/>
<line class="l" x1="310.4" y1="137.5" x2="289.6" y2="162.5"/>
<line class="l" x1="252.9" y1="85.7" x2="307.1" y2="118.3"/>
<line class="l" x1="186.1" y1="35.6" x2="93.9" y2="72.4"/>
<line class="l" x1="209.6" y1="41.5" x2="230.4" y2="66.5"/>
<circle class="b2" cx="40" cy="126" r="15"/>
<text class="tb" x="40" y="126" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b1" cx="80" cy="78" r="15"/>
<text class="tb" x="80" y="78" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b2" cx="120" cy="174" r="15"/>
<text class="tb" x="120" y="174" text-anchor="middle" dominant-baseline="middle">7</text>
<circle class="b1" cx="160" cy="126" r="15"/>
<text class="tb" x="160" y="126" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b3" cx="200" cy="30" r="15"/>
<text class="tb" x="200" y="30" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="240" cy="78" r="15"/>
<text class="tb" x="240" y="78" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b2" cx="280" cy="174" r="15"/>
<text class="tb" x="280" y="174" text-anchor="middle" dominant-baseline="middle">8</text>
<circle class="b1" cx="320" cy="126" r="15"/>
<text class="tb" x="320" y="126" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tb" x="400" y="46" dominant-baseline="middle">前序（根左右）</text>
<text class="tm" x="530" y="46" dominant-baseline="middle">1 2 4 5 7 3 6 8</text>
<text class="tb" x="400" y="82" dominant-baseline="middle">中序（左根右）</text>
<text class="tm" x="530" y="82" dominant-baseline="middle">4 2 7 5 1 3 8 6</text>
<text class="tb" x="400" y="118" dominant-baseline="middle">后序（左右根）</text>
<text class="tm" x="530" y="118" dominant-baseline="middle">4 7 5 2 8 6 3 1</text>
<text class="tb" x="400" y="154" dominant-baseline="middle">层序（逐层）</text>
<text class="tm" x="530" y="154" dominant-baseline="middle">1 | 2 3 | 4 5 6 | 7 8</text>
<text class="ts" x="180" y="204" text-anchor="middle" dominant-baseline="middle">高度 4（按节点层数），叶子 3 个：4、7、8</text>
</svg>
<figcaption>图 1：前、中、后序的区别只在「根」什么时候输出，左子树永远在右子树前面</figcaption>
</figure>

递归写法是定义的直译，三种只有 `out.add` 的位置不同：

```java
static void preorder(Node x, List<Integer> out) {
    if (x == null) return;
    out.add(x.val);
    preorder(x.left, out);
    preorder(x.right, out);
}

static void inorder(Node x, List<Integer> out) {
    if (x == null) return;
    inorder(x.left, out);
    out.add(x.val);
    inorder(x.right, out);
}

static void postorder(Node x, List<Integer> out) {
    if (x == null) return;
    postorder(x.left, out);
    postorder(x.right, out);
    out.add(x.val);
}
```

它们各自适合做什么：

- **前序**：先处理自己再处理孩子。适合复制、序列化一棵树，或从上往下传信息（例如路径和）。
- **中序**：[二叉搜索树](#/tree/bst-avl)的中序是升序，验证、找第 k 小都靠它。
- **后序**：孩子都处理完才轮到自己。适合求高度、删除整棵树、从下往上汇总。
- **层序**：按离根的距离处理，适合求最小深度、每层最大值、右视图。

## 三、迭代写法：自己管理栈

递归深度等于树高。一条 100 万个节点的链，递归中序会抛 `StackOverflowError`，迭代版则能正常跑完，因为栈放在堆内存里。

中序的迭代：**一路向左压栈，走不动了就弹出一个，再转向它的右子树**。

```java
static List<Integer> inorderIter(Node root) {
    List<Integer> out = new ArrayList<>();
    Deque<Node> stack = new ArrayDeque<>();
    Node cur = root;
    while (cur != null || !stack.isEmpty()) {
        while (cur != null) {
            stack.push(cur);
            cur = cur.left;
        }
        Node x = stack.pop();
        out.add(x.val);
        cur = x.right;
    }
    return out;
}
```

不变量是：栈里从底到顶的每个节点，都是「左边正在处理或已处理完，自己还没输出」。对本页的树，每次弹出前的栈是：

| 次序 | 弹出前的栈（左底右顶） | 弹出 | 接下来去哪 |
| --- | --- | --- | --- |
| 1 | 1 2 4 | 4 | 4 没有右孩子 |
| 2 | 1 2 | 2 | 右孩子 5，压 5、7 |
| 3 | 1 5 7 | 7 | 没有右孩子 |
| 4 | 1 5 | 5 | 没有右孩子 |
| 5 | 1 | 1 | 右孩子 3，压 3 |
| 6 | 3 | 3 | 右孩子 6，压 6、8 |
| 7 | 6 8 | 8 | 没有右孩子 |
| 8 | 6 | 6 | 结束 |

后序多一个问题：从右子树回来时会再次看到根，要分清「右边还没去」和「右边刚回来」。用 `last` 记住上一个输出的节点就够了：

```java
static List<Integer> postorderIter(Node root) {
    List<Integer> out = new ArrayList<>();
    Deque<Node> stack = new ArrayDeque<>();
    Node cur = root, last = null;
    while (cur != null || !stack.isEmpty()) {
        while (cur != null) {
            stack.push(cur);
            cur = cur.left;
        }
        Node top = stack.peek();
        if (top.right != null && top.right != last) {
            cur = top.right;
        } else {
            out.add(top.val);
            last = stack.pop();
        }
    }
    return out;
}
```

## 四、层序：先记下这一层有几个

```java
static List<List<Integer>> levelOrder(Node root) {
    List<List<Integer>> levels = new ArrayList<>();
    Deque<Node> queue = new ArrayDeque<>();
    if (root != null) queue.offer(root);
    while (!queue.isEmpty()) {
        int size = queue.size();
        List<Integer> level = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Node x = queue.poll();
            level.add(x.val);
            if (x.left != null) queue.offer(x.left);
            if (x.right != null) queue.offer(x.right);
        }
        levels.add(level);
    }
    return levels;
}
```

`size` 必须在进循环前取出来。队列里此刻恰好是这一层的全部节点，边弹边加进来的是下一层。若写成 `i < queue.size()`，队列长度一直在变，本页的树会得到 `[1, 2, 3] [4, 5] [6, 7] [8]`，层全混了。

空间是最宽一层的节点数，满二叉树的最后一层约有 n/2 个，所以最坏 O(n)。

## 例子：由前序和中序重建这棵树

已知前序 `1 2 4 5 7 3 6 8`，中序 `4 2 7 5 1 3 8 6`，没有重复值。

<figure class="fig">
<svg viewBox="0 0 760 190" class="dg" role="img" aria-label="图 2：用前序和中序切分左右子树">
<text class="ts" x="60" y="46" text-anchor="middle" dominant-baseline="middle">前序</text>
<rect class="b3" x="100" y="30" width="60" height="32"/>
<text class="tb" x="130" y="46" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="160" y="30" width="60" height="32"/>
<text class="tb" x="190" y="46" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="220" y="30" width="60" height="32"/>
<text class="tb" x="250" y="46" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b1" x="280" y="30" width="60" height="32"/>
<text class="tb" x="310" y="46" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b1" x="340" y="30" width="60" height="32"/>
<text class="tb" x="370" y="46" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b2" x="400" y="30" width="60" height="32"/>
<text class="tb" x="430" y="46" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b2" x="460" y="30" width="60" height="32"/>
<text class="tb" x="490" y="46" text-anchor="middle" dominant-baseline="middle">6</text>
<rect class="b2" x="520" y="30" width="60" height="32"/>
<text class="tb" x="550" y="46" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="ts" x="60" y="136" text-anchor="middle" dominant-baseline="middle">中序</text>
<rect class="b1" x="100" y="120" width="60" height="32"/>
<text class="tb" x="130" y="136" text-anchor="middle" dominant-baseline="middle">4</text>
<rect class="b1" x="160" y="120" width="60" height="32"/>
<text class="tb" x="190" y="136" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="220" y="120" width="60" height="32"/>
<text class="tb" x="250" y="136" text-anchor="middle" dominant-baseline="middle">7</text>
<rect class="b1" x="280" y="120" width="60" height="32"/>
<text class="tb" x="310" y="136" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b3" x="340" y="120" width="60" height="32"/>
<text class="tb" x="370" y="136" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b2" x="400" y="120" width="60" height="32"/>
<text class="tb" x="430" y="136" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b2" x="460" y="120" width="60" height="32"/>
<text class="tb" x="490" y="136" text-anchor="middle" dominant-baseline="middle">8</text>
<rect class="b2" x="520" y="120" width="60" height="32"/>
<text class="tb" x="550" y="136" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="ts" x="280" y="78" text-anchor="middle" dominant-baseline="middle">左子树 4 个：前序的第 2～5 个</text>
<text class="ts" x="490" y="78" text-anchor="middle" dominant-baseline="middle">右子树 3 个</text>
<text class="ts" x="220" y="104" text-anchor="middle" dominant-baseline="middle">1 的左边有 4 个</text>
<text class="ts" x="490" y="104" text-anchor="middle" dominant-baseline="middle">1 的右边有 3 个</text>
<text class="ta" x="370" y="104" text-anchor="middle" dominant-baseline="middle">根 = 1</text>
<text class="ts" x="340" y="176" text-anchor="middle" dominant-baseline="middle">中序负责告诉你左右各有几个，前序负责告诉你根是谁</text>
</svg>
<figcaption>图 2：前序第一个是根；在中序里找到它，左右子树的大小就定了，再对两段各自递归</figcaption>
</figure>

```java
static Node build(int[] pre, int[] in) {
    Map<Integer, Integer> pos = new HashMap<>();
    for (int i = 0; i < in.length; i++) pos.put(in[i], i);
    return build(pre, 0, pre.length, 0, pos);
}

static Node build(int[] pre, int preLo, int preHi, int inLo, Map<Integer, Integer> pos) {
    if (preLo == preHi) return null;
    Node root = new Node(pre[preLo]);
    int leftSize = pos.get(root.val) - inLo;
    int split = preLo + 1 + leftSize;
    if (pre.length <= 8) trace.add(root.val + ":" + leftSize + ":" + (preHi - split));
    root.left = build(pre, preLo + 1, split, inLo, pos);
    root.right = build(pre, split, preHi, inLo + leftSize + 1, pos);
    return root;
}
```

| 前序区间 | 根 | 左子树大小 | 右子树大小 |
| --- | --- | --- | --- |
| 1 2 4 5 7 3 6 8 | 1 | 4 | 3 |
| 2 4 5 7 | 2 | 1 | 2 |
| 4 | 4 | 0 | 0 |
| 5 7 | 5 | 1 | 0 |
| 7 | 7 | 0 | 0 |
| 3 6 8 | 3 | 0 | 2 |
| 6 8 | 6 | 1 | 0 |
| 8 | 8 | 0 | 0 |

用哈希表记住每个值在中序里的位置，每个节点只花 O(1)，总共 O(n)。如果每次都线性查找，退化成链时会变成 O(n²)。

**前序 + 后序不能唯一确定一棵树**：根是 1、只有一个孩子 2 时，2 在左还是在右，前序都是 `1 2`，后序都是 `2 1`。

## 五、从子树收集信息

「直径」是任意两节点间最长路径的边数。最长路径一定有一个最高点，经过这个点的最长路径 = 左子树深度 + 右子树深度。所以求深度时顺手更新最大值即可：

```java
static int depth(Node x) {
    if (x == null) return 0;
    int l = depth(x.left);
    int r = depth(x.right);
    best = Math.max(best, l + r);
    return 1 + Math.max(l, r);
}
```

<figure class="fig">
<svg viewBox="0 0 760 230" class="dg" role="img" aria-label="图 3：每个节点向上返回深度，同时用左右深度之和更新直径">
<line class="la" x1="193.6" y1="144.8" x2="166.4" y2="173.2"/>
<line class="l" x1="97.6" y1="94.8" x2="70.4" y2="123.2"/>
<line class="la" x1="121.3" y1="90.9" x2="190.7" y2="127.1"/>
<line class="la" x1="385.6" y1="144.8" x2="358.4" y2="173.2"/>
<line class="la" x1="313.3" y1="90.9" x2="382.7" y2="127.1"/>
<line class="la" x1="237.8" y1="38.9" x2="122.2" y2="79.1"/>
<line class="la" x1="262.4" y1="44.8" x2="289.6" y2="73.2"/>
<circle class="b1" cx="60" cy="134" r="15"/>
<text class="tb" x="60" y="134" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b1" cx="108" cy="84" r="15"/>
<text class="tb" x="108" y="84" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="156" cy="184" r="15"/>
<text class="tb" x="156" y="184" text-anchor="middle" dominant-baseline="middle">7</text>
<circle class="b1" cx="204" cy="134" r="15"/>
<text class="tb" x="204" y="134" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b3" cx="252" cy="34" r="15"/>
<text class="tb" x="252" y="34" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="300" cy="84" r="15"/>
<text class="tb" x="300" y="84" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="348" cy="184" r="15"/>
<text class="tb" x="348" y="184" text-anchor="middle" dominant-baseline="middle">8</text>
<circle class="b1" cx="396" cy="134" r="15"/>
<text class="tb" x="396" y="134" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="ts" x="108" y="109" text-anchor="middle" dominant-baseline="middle">返回 3</text>
<text class="ts" x="60" y="159" text-anchor="middle" dominant-baseline="middle">返回 1</text>
<text class="ts" x="204" y="159" text-anchor="middle" dominant-baseline="middle">返回 2</text>
<text class="ts" x="156" y="209" text-anchor="middle" dominant-baseline="middle">返回 1</text>
<text class="ts" x="300" y="109" text-anchor="middle" dominant-baseline="middle">返回 3</text>
<text class="ts" x="396" y="159" text-anchor="middle" dominant-baseline="middle">返回 2</text>
<text class="ts" x="348" y="209" text-anchor="middle" dominant-baseline="middle">返回 1</text>
<text class="ta" x="470" y="60" dominant-baseline="middle">在节点 1：左深 3 + 右深 3 = 6</text>
<text class="t" x="470" y="90" dominant-baseline="middle">在节点 2：左深 1 + 右深 2 = 3</text>
<text class="t" x="470" y="120" dominant-baseline="middle">在节点 3：左深 0 + 右深 2 = 2</text>
<text class="tb" x="470" y="150" dominant-baseline="middle">取最大值，直径 = 6 条边</text>
</svg>
<figcaption>图 3：深度往上返回，直径留在全局变量里。加粗的线就是最长路径 7-5-2-1-3-6-8</figcaption>
</figure>

注意**返回值**和**要求的答案**是两个量：往上返回的是深度，只能选一边；直径可以两边都用，存在全局变量里。「最大路径和」「最长同值路径」都是这个结构。

最近公共祖先也一样，左右子树各汇报「我这里有没有找到」：

```java
static Node lca(Node x, Node p, Node q) {
    if (x == null || x == p || x == q) return x;
    Node l = lca(x.left, p, q);
    Node r = lca(x.right, p, q);
    if (l != null && r != null) return x;
    return l != null ? l : r;
}
```

两边都有结果，说明 p、q 分居两侧，当前节点就是答案。例如 4 和 7 的公共祖先是 2；5 和 7 的公共祖先是 5 自己，因为走到 5 就直接返回，不再往下找。

> [!WARNING] 这个写法假设 p、q 都在树里
> 如果 7 换成一个不在树里的节点，函数照样返回 5。不确定是否存在时，要先查一遍，或者另外计数找到了几个。

## 深化：为什么「看起来更直观」的直径写法是 O(n²)

直观的写法是：对每个节点分别求左右高度，相加后取最大。结果正确，但每个节点都把它下面的整棵子树重新走了一遍。

一条 1000 个节点的链上，统计到的高度函数调用次数是 **1 001 000**，正好是 n(n+1)；上面的 `depth` 对每个节点只进入一次，空指针也算上，共 2n + 1 = 2001 次，差了 500 倍。

规律是：**父节点需要的信息，如果子节点计算时已经算出来过，就让它一起返回**，不要让父节点再去问一遍。判断平衡二叉树、统计子树和都可以这样从 O(n²) 降到 O(n)。这也是[树形动态规划](#/paradigm/dp-advanced)的雏形。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 直径只算经过根的那条 | 树 `1(2(3(4,-),5(-,6)),-)` 得到 3，正确答案是 4 | 每个节点都更新一次最大值 |
| 层序循环条件写 `queue.size()` | 不同层混在一起 | 进循环前先存 `size` |
| 最小深度写成 `1 + min(左, 右)` | 只有一侧孩子时，空的一侧返回 0，得到 1 | 有一侧为空时取另一侧 |
| 在 `ArrayDeque` 里放 `null` 占位 | 直接抛 `NullPointerException` | 先判空再入队，或用 `LinkedList` |
| 深树上用递归 | 链状的百万节点会栈溢出 | 改用迭代 |

## 自测题

> [!QUESTION] 一棵二叉树有 10 个叶子、5 个只有一个孩子的节点，一共多少个节点？
> 24 个。度为 2 的节点数 = 叶子数 − 1 = 9，总数 = 10 + 5 + 9 = 24。

> [!QUESTION] 前序迭代时为什么先压右孩子、再压左孩子？
> 栈是后进先出。左孩子要先被访问，所以必须后压进去，留在栈顶。顺序写反会得到「根右左」。

> [!QUESTION] 为什么递归遍历的空间复杂度写 O(h) 而不是 O(log n)？
> 栈里同时存在的只有从根到当前节点这条路径，长度最多为树高 h。只有树平衡时 h 才约等于 log n；1000 个节点的链，h 就是 1000。

> [!QUESTION] 知道中序和后序，能唯一重建二叉树吗？
> 可以（值不重复时）。后序的最后一个是根，用它在中序里切出左右两段；因为后序是「左右根」，从后往前取根时要**先建右子树**。

> [!QUESTION] 求直径时，`depth` 为什么返回 `1 + max(l, r)` 而不是 `l + r`？
> 返回值要给父节点继续拼路径，一条路径从父节点下来只能走一边。`l + r` 是在当前节点拐弯的路径，不能再向上延伸，所以只用来更新答案。
