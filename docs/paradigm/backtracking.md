---
level: 进阶
tags: [回溯, 排列, 组合, 去重, 剪枝, N 皇后]
summary: 用一棵决策树把子集、组合、排列统一起来，讲清去重条件为什么那样写，并用实测节点数看剪枝到底省了多少。
---

# 回溯：排列、组合与剪枝

> [!ABSTRACT] 一句话版本
> - 回溯就是在**决策树**上做 DFS：选一个、递归下去、撤销选择，再试下一个。
> - 子集、组合用 `start` 控制「只往后选」，排列用 `used[]` 控制「没用过的都能选」；有重复元素时，先排序，再跳过**同一层**的相同值。
> - 指数级的规模改变不了，能改变的是进入多少节点：8 皇后从 1917 万个节点剪到 2057 个。

## 一、它解决什么问题

从 `[1, 2, 3]` 里列出所有子集，可以写三层循环；换成 n 个数，循环层数就不固定了。回溯用递归代替「层数不定的循环」：每一层递归做一次选择，`path` 记录从根走到当前节点的所有选择。

它枚举的是全部可能，所以只用在两种场合：题目要**列出所有方案**，或者只求一个解但没有更好的结构可用。如果只问「有几种」「最大多少」，先想[动态规划](#/paradigm/dp-basics)。

## 二、模板：选择、探索、撤销

```java
static void subsets(int[] a, int start, List<Integer> path, List<List<Integer>> out) {
    nodes++;
    out.add(new ArrayList<>(path));            // 每个节点都是一个答案，存副本
    for (int i = start; i < a.length; i++) {
        path.add(a[i]);                        // 选择
        subsets(a, i + 1, path, out);          // 探索
        path.remove(path.size() - 1);          // 撤销
    }
}
```

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 1：数组 1 2 3 的子集决策树，8 个节点就是 8 个子集，方框旁的数字是访问顺序">
<line class="l" x1="380" y1="50" x2="200" y2="86"/>
<text class="ts" x="282" y="72" text-anchor="end">选 1</text>
<line class="l" x1="380" y1="50" x2="440" y2="86"/>
<text class="ts" x="418" y="72">选 2</text>
<line class="l" x1="380" y1="50" x2="620" y2="86"/>
<text class="ts" x="508" y="72">选 3</text>
<line class="l" x1="200" y1="116" x2="120" y2="152"/>
<text class="ts" x="152" y="138" text-anchor="end">选 2</text>
<line class="l" x1="200" y1="116" x2="280" y2="152"/>
<text class="ts" x="248" y="138">选 3</text>
<line class="l" x1="440" y1="116" x2="440" y2="152"/>
<text class="ts" x="448" y="138">选 3</text>
<line class="l" x1="120" y1="182" x2="120" y2="218"/>
<text class="ts" x="128" y="204">选 3</text>
<rect class="b2" x="342" y="20" width="76" height="30"/>
<text class="tb" x="380" y="35" text-anchor="middle" dominant-baseline="middle">[]</text>
<text class="ts" x="334" y="32" text-anchor="end">1</text>
<rect class="b2" x="162" y="86" width="76" height="30"/>
<text class="tb" x="200" y="101" text-anchor="middle" dominant-baseline="middle">[1]</text>
<text class="ts" x="154" y="98" text-anchor="end">2</text>
<rect class="b2" x="402" y="86" width="76" height="30"/>
<text class="tb" x="440" y="101" text-anchor="middle" dominant-baseline="middle">[2]</text>
<text class="ts" x="394" y="98" text-anchor="end">6</text>
<rect class="b2" x="582" y="86" width="76" height="30"/>
<text class="tb" x="620" y="101" text-anchor="middle" dominant-baseline="middle">[3]</text>
<text class="ts" x="574" y="98" text-anchor="end">8</text>
<rect class="b2" x="82" y="152" width="76" height="30"/>
<text class="tb" x="120" y="167" text-anchor="middle" dominant-baseline="middle">[1, 2]</text>
<text class="ts" x="74" y="164" text-anchor="end">3</text>
<rect class="b2" x="242" y="152" width="76" height="30"/>
<text class="tb" x="280" y="167" text-anchor="middle" dominant-baseline="middle">[1, 3]</text>
<text class="ts" x="234" y="164" text-anchor="end">5</text>
<rect class="b2" x="402" y="152" width="76" height="30"/>
<text class="tb" x="440" y="167" text-anchor="middle" dominant-baseline="middle">[2, 3]</text>
<text class="ts" x="394" y="164" text-anchor="end">7</text>
<rect class="b2" x="82" y="218" width="76" height="30"/>
<text class="tb" x="120" y="233" text-anchor="middle" dominant-baseline="middle">[1, 2, 3]</text>
<text class="ts" x="74" y="230" text-anchor="end">4</text>
</svg>
<figcaption>图 1：[1, 2, 3] 的子集决策树。左上角小字是访问顺序，每个节点都收进答案，共 8 个</figcaption>
</figure>

不变量是：**进入和离开同一次递归时，`path` 的内容完全一样**。`add` 和 `remove` 必须成对，下一个分支才能从干净的状态开始。

`start` 的作用是只往后选，避免 `[1, 2]` 和 `[2, 1]` 都出现。每个元素有选与不选两种可能，共 2ⁿ 个子集，每个拷贝最多 O(n)，总时间 O(n · 2ⁿ)；额外空间是递归深度 O(n)，不算答案。

## 三、组合：先剪掉凑不够的分支

从 1～n 里选 k 个数，与子集的区别是只在 `path.size() == k` 时收答案。

```java
static void combine(int n, int k, int start, boolean prune, List<Integer> path, List<List<Integer>> out) {
    nodes++;
    if (path.size() == k) {
        out.add(new ArrayList<>(path));
        return;
    }
    int need = k - path.size();
    int last = prune ? n - need + 1 : n;       // 从 last 之后开始选，剩下的数不够凑 need 个
    for (int i = start; i <= last; i++) {
        path.add(i);
        combine(n, k, i + 1, prune, path, out);
        path.remove(path.size() - 1);
    }
}
```

`last = n - need + 1` 的来历：还差 `need` 个数，从 i 开始（含 i）一共有 `n - i + 1` 个数可用，要求 `n - i + 1 >= need`。例如 n = 4、k = 2，第一个数最多选到 3；选 4 的话后面已经没有数了。

带目标和的组合是另一种剪枝：数组升序时，`a[i] > remain` 说明后面的也都放不下，直接 `break`。

```java
static void combinationSum(int[] a, int start, int remain, boolean prune,
                           List<Integer> path, List<List<Integer>> out) {
    nodes++;
    if (remain == 0) {
        out.add(new ArrayList<>(path));
        return;
    }
    if (remain < 0) return;
    for (int i = start; i < a.length; i++) {
        if (prune && a[i] > remain) break;             // 已排序，后面只会更大
        if (i > start && a[i] == a[i - 1]) continue;   // 同一层不重复选相同的值
        path.add(a[i]);
        combinationSum(a, i + 1, remain - a[i], prune, path, out);
        path.remove(path.size() - 1);
    }
}
```

在 `[1, 1, 2, 5, 6, 7, 10]` 里凑 8，得到 `[1,1,6]`、`[1,2,5]`、`[1,7]`、`[2,6]`。

## 四、去重：跳过条件为什么是 i > start

上面代码里的这一行是最容易写错的：

```java
if (i > start && a[i] == a[i - 1]) continue;   // 同一层不重复选相同的值
```

要区分两种「重复」：

- **同一层**：循环里先试了第一个 1，又试第二个 1。两棵子树的前缀相同，后者能产生的结果前者都有，必须跳过。
- **上下层**：已经选了第一个 1，下一层再选第二个 1。这是合法的 `[1, 1]`，不能跳过。

`i == start` 表示这是本层的第一次尝试，它的「前一个」`a[i - 1]` 是上一层选的，不算重复。写成 `i > 0` 就把上下层也一起跳过了：

| 条件 | `[1, 1, 2]` 的子集 | 个数 |
| --- | --- | --- |
| `i > start`（正确） | [] [1] [1,1] [1,1,2] [1,2] [2] | 6 |
| `i > 0`（错误） | [] [1] [1,2] [2] | 4，漏掉 [1,1] 与 [1,1,2] |

前提是**先排序**，相同的值才会挨在一起。

## 五、排列：换成 used 数组

排列在意顺序，每一层都要从头扫，用 `used[]` 排除已经在 `path` 里的下标。

```java
static void permute(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> out) {
    nodes++;
    if (path.size() == a.length) {
        out.add(new ArrayList<>(path));
        return;
    }
    for (int i = 0; i < a.length; i++) {
        if (used[i]) continue;
        if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;
        used[i] = true;
        path.add(a[i]);
        permute(a, used, path, out);
        path.remove(path.size() - 1);
        used[i] = false;
    }
}
```

去重条件多了 `!used[i - 1]`。它等于规定：**相同的值只能按下标从左到右使用**。前一个相同的数还没用，就不许用后一个，于是 k 个相同元素的 k! 种内部次序只留下 1 种。

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 2：数组 1a 1b 2 的全排列决策树，两处 1b 因为 1a 没用过而被剪掉，剩下 3 个排列">
<line class="l" x1="380" y1="48" x2="190" y2="80"/>
<line class="ld" x1="380" y1="48" x2="400" y2="80"/>
<line class="l" x1="380" y1="48" x2="600" y2="80"/>
<line class="l" x1="190" y1="110" x2="110" y2="142"/>
<line class="l" x1="190" y1="110" x2="270" y2="142"/>
<line class="l" x1="600" y1="110" x2="540" y2="142"/>
<line class="ld" x1="600" y1="110" x2="670" y2="142"/>
<line class="l" x1="110" y1="172" x2="110" y2="204"/>
<line class="l" x1="270" y1="172" x2="270" y2="204"/>
<line class="l" x1="540" y1="172" x2="540" y2="204"/>
<rect class="b" x="338" y="18" width="84" height="30"/>
<text class="tb" x="380" y="33" text-anchor="middle" dominant-baseline="middle">[ ]</text>
<rect class="b" x="148" y="80" width="84" height="30"/>
<text class="tb" x="190" y="95" text-anchor="middle" dominant-baseline="middle">1a</text>
<rect class="b4" x="358" y="80" width="84" height="30"/>
<text class="tb" x="400" y="95" text-anchor="middle" dominant-baseline="middle">1b  剪</text>
<rect class="b" x="558" y="80" width="84" height="30"/>
<text class="tb" x="600" y="95" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b" x="68" y="142" width="84" height="30"/>
<text class="tb" x="110" y="157" text-anchor="middle" dominant-baseline="middle">1a1b</text>
<rect class="b" x="228" y="142" width="84" height="30"/>
<text class="tb" x="270" y="157" text-anchor="middle" dominant-baseline="middle">1a2</text>
<rect class="b" x="498" y="142" width="84" height="30"/>
<text class="tb" x="540" y="157" text-anchor="middle" dominant-baseline="middle">21a</text>
<rect class="b4" x="628" y="142" width="84" height="30"/>
<text class="tb" x="670" y="157" text-anchor="middle" dominant-baseline="middle">21b  剪</text>
<rect class="b2" x="68" y="204" width="84" height="30"/>
<text class="tb" x="110" y="219" text-anchor="middle" dominant-baseline="middle">1a1b2</text>
<rect class="b2" x="228" y="204" width="84" height="30"/>
<text class="tb" x="270" y="219" text-anchor="middle" dominant-baseline="middle">1a21b</text>
<rect class="b2" x="498" y="204" width="84" height="30"/>
<text class="tb" x="540" y="219" text-anchor="middle" dominant-baseline="middle">21a1b</text>
<text class="ts" x="110" y="252" text-anchor="middle">1 1 2</text>
<text class="ts" x="270" y="252" text-anchor="middle">1 2 1</text>
<text class="ts" x="540" y="252" text-anchor="middle">2 1 1</text>
</svg>
<figcaption>图 2：[1a, 1b, 2] 的全排列。两个红色节点都是「1a 没用，却先用 1b」，剪掉后每种排列只出现一次</figcaption>
</figure>

换成 `used[i - 1]`（不带感叹号）结果也对，它规定的是从右到左使用，但要走到更深处才发现走不通：`[1, 1, 2]` 要访问 12 个节点，而不是 9 个；8 个相同元素时是 2781 个对 9 个。

| 问题 | 循环起点 | 收答案的时机 | 规模 |
| --- | --- | --- | --- |
| 子集 | `start` | 每个节点 | 2ⁿ |
| 组合 | `start` | 长度到 k | C(n, k) |
| 排列 | 0，配 `used` | 长度到 n | n! |

## 例子：4 皇后逐步推演

每行放一个皇后，任意两个不能同列、同对角线。同一条「/」对角线上 `行 + 列` 相等，同一条「\」对角线上 `行 − 列` 相等，所以三个布尔数组就能 O(1) 判断冲突。

```java
static int place(int n, int row, int[] col, boolean[] c, boolean[] d1, boolean[] d2) {
    nodes++;
    if (row == n) return 1;
    int count = 0;
    for (int x = 0; x < n; x++) {
        int p = row + x, q = row - x + n;                // 两条对角线的编号
        if (c[x] || d1[p] || d2[q]) continue;            // 冲突就不进入这棵子树
        c[x] = d1[p] = d2[q] = true;
        col[row] = x;
        count += place(n, row + 1, col, c, d1, d2);
        c[x] = d1[p] = d2[q] = false;
    }
    return count;
}
```

| 步 | 已放的列（第 0 行起） | 下一行可放的列 | 动作 |
| --- | --- | --- | --- |
| 1 | [ ] | 0, 1, 2, 3 | 放 0 |
| 2 | [0] | 2, 3 | 放 2 |
| 3 | [0, 2] | 无 | 回退，第 1 行改放 3 |
| 4 | [0, 3] | 1 | 放 1 |
| 5 | [0, 3, 1] | 无 | 一路退回第 0 行，改放 1 |
| 6 | [1] | 3 | 放 3 |
| 7 | [1, 3] | 0 | 放 0 |
| 8 | [1, 3, 0] | 2 | 放 2，得到解 [1, 3, 0, 2] |

<figure class="fig">
<svg viewBox="0 0 760 232" class="dg" role="img" aria-label="图 3：四皇后前三次走到底的棋盘：两次死路，第三次得到解 1 3 0 2">
<text class="ts" x="140" y="24" text-anchor="middle">第 0 行放列 0，第 1 行放列 2</text>
<rect class="b2" x="60" y="40" width="40" height="40"/>
<text class="tb" x="80" y="60" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="100" y="40" width="40" height="40"/>
<rect class="b" x="140" y="40" width="40" height="40"/>
<rect class="b" x="180" y="40" width="40" height="40"/>
<rect class="b" x="60" y="80" width="40" height="40"/>
<rect class="b" x="100" y="80" width="40" height="40"/>
<rect class="b2" x="140" y="80" width="40" height="40"/>
<text class="tb" x="160" y="100" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="180" y="80" width="40" height="40"/>
<rect class="b4" x="60" y="120" width="40" height="40"/>
<text class="ts" x="80" y="140" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b4" x="100" y="120" width="40" height="40"/>
<text class="ts" x="120" y="140" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b4" x="140" y="120" width="40" height="40"/>
<text class="ts" x="160" y="140" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b4" x="180" y="120" width="40" height="40"/>
<text class="ts" x="200" y="140" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b" x="60" y="160" width="40" height="40"/>
<rect class="b" x="100" y="160" width="40" height="40"/>
<rect class="b" x="140" y="160" width="40" height="40"/>
<rect class="b" x="180" y="160" width="40" height="40"/>
<text class="ts" x="140" y="222" text-anchor="middle">第 2 行无处可放，回退</text>
<text class="ts" x="380" y="24" text-anchor="middle">第 1 行改放列 3，第 2 行放列 1</text>
<rect class="b2" x="300" y="40" width="40" height="40"/>
<text class="tb" x="320" y="60" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="340" y="40" width="40" height="40"/>
<rect class="b" x="380" y="40" width="40" height="40"/>
<rect class="b" x="420" y="40" width="40" height="40"/>
<rect class="b" x="300" y="80" width="40" height="40"/>
<rect class="b" x="340" y="80" width="40" height="40"/>
<rect class="b" x="380" y="80" width="40" height="40"/>
<rect class="b2" x="420" y="80" width="40" height="40"/>
<text class="tb" x="440" y="100" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="300" y="120" width="40" height="40"/>
<rect class="b2" x="340" y="120" width="40" height="40"/>
<text class="tb" x="360" y="140" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="380" y="120" width="40" height="40"/>
<rect class="b" x="420" y="120" width="40" height="40"/>
<rect class="b4" x="300" y="160" width="40" height="40"/>
<text class="ts" x="320" y="180" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b4" x="340" y="160" width="40" height="40"/>
<text class="ts" x="360" y="180" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b4" x="380" y="160" width="40" height="40"/>
<text class="ts" x="400" y="180" text-anchor="middle" dominant-baseline="middle">×</text>
<rect class="b4" x="420" y="160" width="40" height="40"/>
<text class="ts" x="440" y="180" text-anchor="middle" dominant-baseline="middle">×</text>
<text class="ts" x="380" y="222" text-anchor="middle">第 3 行无处可放，回退</text>
<text class="ts" x="620" y="24" text-anchor="middle">第 0 行改放列 1</text>
<rect class="b" x="540" y="40" width="40" height="40"/>
<rect class="b2" x="580" y="40" width="40" height="40"/>
<text class="tb" x="600" y="60" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="620" y="40" width="40" height="40"/>
<rect class="b" x="660" y="40" width="40" height="40"/>
<rect class="b" x="540" y="80" width="40" height="40"/>
<rect class="b" x="580" y="80" width="40" height="40"/>
<rect class="b" x="620" y="80" width="40" height="40"/>
<rect class="b2" x="660" y="80" width="40" height="40"/>
<text class="tb" x="680" y="100" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b2" x="540" y="120" width="40" height="40"/>
<text class="tb" x="560" y="140" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="580" y="120" width="40" height="40"/>
<rect class="b" x="620" y="120" width="40" height="40"/>
<rect class="b" x="660" y="120" width="40" height="40"/>
<rect class="b" x="540" y="160" width="40" height="40"/>
<rect class="b" x="580" y="160" width="40" height="40"/>
<rect class="b2" x="620" y="160" width="40" height="40"/>
<text class="tb" x="640" y="180" text-anchor="middle" dominant-baseline="middle">Q</text>
<rect class="b" x="660" y="160" width="40" height="40"/>
<text class="ta" x="620" y="222" text-anchor="middle">第一个解 [1, 3, 0, 2]</text>
</svg>
<figcaption>图 3：4 皇后按行放置的前三个终点。红色行表示这一行 4 个格子全部被上面的皇后攻击</figcaption>
</figure>

继续下去还有对称的解 `[2, 0, 3, 1]`，共 2 个，整棵树 17 个节点。n 从 1 到 8 的解数是 1、0、0、2、10、4、40、92。

## 深化：剪枝到底省了多少

把「进入递归函数的次数」当作节点数，在同样的输入上实测：

| 问题 | 不剪枝 | 剪枝 | 倍数 | 剪枝方式 |
| --- | --- | --- | --- | --- |
| 从 20 个数里选 16 个 | 1 047 225 | 20 349 | 约 51 | 剩余个数不够就停 |
| 7 个数凑 8 | 47 | 17 | 约 2.8 | 排序后超出就 `break` |
| 8 个相同元素的排列 | 2 781 | 9 | 309 | 去重条件选 `!used[i-1]` |
| 8 皇后 | 19 173 961 | 2 057 | 约 9 321 | 放之前就查冲突 |

8 皇后「不剪枝」是每行任选一列，摆满 8 行才检查，节点数为 1 + 8 + 8² + … + 8⁸ = 19 173 961。差距这么大，是因为**越靠近根的分支，砍掉的子树越大**：前两行一冲突，下面 8⁶ 个叶子就全省了。

所以剪枝的优先级是：能在进入子树之前判断的，不要留到叶子；能让约束更早触发的顺序（先排序、先放限制最多的），优先采用。皇后问题还能把三个布尔数组压成三个整数：

```java
static int queensBits(int full, int c, int d1, int d2) {
    if (c == full) return 1;
    int count = 0;
    for (int free = full & ~(c | d1 | d2); free != 0; free &= free - 1) {
        int bit = free & -free;                          // 取最低位的 1
        count += queensBits(full, c | bit, (d1 | bit) << 1, (d2 | bit) >> 1);
    }
    return count;
}
```

节点数不变，但每个节点直接取出「可放的列」，不用逐列试。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| `out.add(path)` | 存的是同一个引用，回溯结束后 `path` 被清空，`[1,2,3]` 的结果是 8 个 `[]` | `out.add(new ArrayList<>(path))` |
| 去重写成 `i > 0` | 漏掉 `[1, 1]` 这类合法答案 | 组合、子集用 `i > start` |
| 忘记先排序就去重 | 相同值不相邻，跳不干净 | 先 `Arrays.sort` |
| 递归传 `start + 1` 而不是 `i + 1` | 同一个元素会被选两次，出现 `[2, 2]` 这种答案 | 下一层从 `i + 1` 开始 |
| 提前 `return` 时没有撤销 | `used` 或 `path` 残留，影响后面的分支 | 撤销紧跟在递归调用之后，中间不写 `return` |

> [!WARNING] path.remove 的重载
> `List<Integer>` 的 `remove(int)` 按下标删，`remove(Object)` 按值删。撤销时要删最后一个位置，所以写 `path.remove(path.size() - 1)`。

## 自测题

> [!QUESTION] 为什么存答案时要拷贝 path？
> 整个过程只有一个 `path` 对象，存引用等于把同一个列表加了很多次。递归结束时它被撤销成空，所以 `[1, 2, 3]` 会得到 8 个空列表，且 `out.get(0) == out.get(7)`。

> [!QUESTION] `[1, 1, 2]` 的全排列为什么是 3 个？去重后访问了几个节点？
> 3! / 2! = 3。加上 `!used[i - 1]` 的条件后访问 9 个节点（含根）；三个互不相同的数则要 1 + 3 + 6 + 6 = 16 个。

> [!QUESTION] 组合里的 `i > start` 能不能换成排列里的 `!used[i - 1]`？
> 可以，但要多维护一个数组。组合里 `i > start` 已经说明 `a[i - 1]` 是本层试过又撤销的，两者表达的是同一件事：前一个相同的值此刻不在 `path` 里。

> [!QUESTION] 4 皇后第 0 行放在列 0，为什么一定无解？
> 第 1 行只能放 2 或 3。放 2 时第 2 行四列全被攻击；放 3 时第 2 行只能放 1，之后第 3 行四列全被攻击。两条路都断了，所以整棵子树没有解。

> [!QUESTION] n = 20 时枚举全部子集可行吗？全排列呢？
> 2²⁰ ≈ 105 万，可行；20! ≈ 2.4 × 10¹⁸，不可行。看到 n ≤ 20 左右可以想子集枚举或[状态压缩](#/paradigm/dp-advanced)，全排列一般只到 n ≈ 10（10! ≈ 363 万）。
