---
level: 进阶
tags: [字典树, 前缀匹配, 并查集, 路径压缩, 按大小合并, 带权并查集]
summary: 字典树用共享前缀换来与单词总数无关的查询，并查集用一个父指针数组回答「是否连通」，并实测路径压缩的效果。
---

# 字典树与并查集

> [!ABSTRACT] 一句话版本
> - **字典树**：把公共前缀合并成一条路径，查一个长度为 L 的单词或前缀只要 O(L)，与词库大小无关。
> - **并查集**：每个集合选一个代表，只支持「合并」和「查代表」，加上路径压缩和按大小合并后，均摊接近 O(1)。
> - 两者都是「结构简单、用途专一」：看到**前缀**想字典树，看到**连通、分组、等价**想并查集。

## 一、字典树：哈希表做不到的前缀查询

[哈希表](#/linear/hash)能 O(L) 判断一个单词在不在，但回答「有几个单词以 `car` 开头」只能把所有单词扫一遍。字典树的每条边是一个字符，从根走到某个节点，经过的字符连起来就是一个前缀：

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 1：6 个单词组成的字典树，每个节点标出经过的单词数">
<line class="l" x1="215.7" y1="35.2" x2="144.3" y2="70.8"/>
<line class="l" x1="244.8" y1="34.2" x2="335.2" y2="71.8"/>
<line class="l" x1="130" y1="94" x2="130" y2="112"/>
<line class="l" x1="350" y1="94" x2="350" y2="112"/>
<line class="l" x1="118.7" y1="139.3" x2="91.3" y2="166.7"/>
<line class="l" x1="142.3" y1="138.2" x2="177.7" y2="167.8"/>
<line class="l" x1="350" y1="144" x2="350" y2="162"/>
<line class="l" x1="70.2" y1="190.7" x2="49.8" y2="217.3"/>
<line class="l" x1="89.8" y1="190.7" x2="110.2" y2="217.3"/>
<circle class="b" cx="230" cy="28" r="16"/>
<text class="tb" x="230" y="28" text-anchor="middle" dominant-baseline="middle">根</text>
<circle class="b1" cx="130" cy="78" r="16"/>
<text class="tb" x="130" y="78" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="ta" x="154" y="78" dominant-baseline="middle">4</text>
<circle class="b1" cx="350" cy="78" r="16"/>
<text class="tb" x="350" y="78" text-anchor="middle" dominant-baseline="middle">d</text>
<text class="ta" x="374" y="78" dominant-baseline="middle">2</text>
<circle class="b1" cx="130" cy="128" r="16"/>
<text class="tb" x="130" y="128" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="ta" x="154" y="128" dominant-baseline="middle">4</text>
<circle class="b2" cx="350" cy="128" r="16"/>
<text class="tb" x="350" y="128" text-anchor="middle" dominant-baseline="middle">o</text>
<text class="ta" x="374" y="128" dominant-baseline="middle">2</text>
<circle class="b2" cx="80" cy="178" r="16"/>
<text class="tb" x="80" y="178" text-anchor="middle" dominant-baseline="middle">r</text>
<text class="ta" x="104" y="178" dominant-baseline="middle">3</text>
<circle class="b2" cx="190" cy="178" r="16"/>
<text class="tb" x="190" y="178" text-anchor="middle" dominant-baseline="middle">t</text>
<text class="ta" x="214" y="178" dominant-baseline="middle">1</text>
<circle class="b2" cx="350" cy="178" r="16"/>
<text class="tb" x="350" y="178" text-anchor="middle" dominant-baseline="middle">g</text>
<text class="ta" x="374" y="178" dominant-baseline="middle">1</text>
<circle class="b2" cx="40" cy="230" r="16"/>
<text class="tb" x="40" y="230" text-anchor="middle" dominant-baseline="middle">d</text>
<text class="ta" x="64" y="230" dominant-baseline="middle">1</text>
<circle class="b2" cx="120" cy="230" r="16"/>
<text class="tb" x="120" y="230" text-anchor="middle" dominant-baseline="middle">e</text>
<text class="ta" x="144" y="230" dominant-baseline="middle">1</text>
<text class="t" x="440" y="60" dominant-baseline="middle">绿色：有单词在这里结束</text>
<text class="t" x="440" y="90" dominant-baseline="middle">旁边的数字：有几个单词经过它</text>
<text class="tm" x="440" y="130" dominant-baseline="middle">countPrefix("car") = 3</text>
<text class="ts" x="440" y="154" dominant-baseline="middle">对应 car、card、care</text>
<text class="tm" x="440" y="190" dominant-baseline="middle">contains("ca") = false</text>
<text class="ts" x="440" y="214" dominant-baseline="middle">走得到，但不是绿色</text>
</svg>
<figcaption>图 1：car card care cat do dog 共 19 个字母，共享前缀后只要 9 个字母节点加 1 个根</figcaption>
</figure>

逐个插入时的节点数（含根）：

| 插入 | car | card | care | cat | do | dog |
| --- | --- | --- | --- | --- | --- | --- |
| 新增 | c a r | d | e | t | d o | g |
| 总节点 | 4 | 5 | 6 | 7 | 9 | 10 |

每个节点有三个字段：26 个孩子指针、经过它的单词数 `pass`、是否有单词结束 `end`。

```java
void insert(String word) {
    if (contains(word)) return;
    Node x = root;
    for (int i = 0; i < word.length(); i++) {
        int c = word.charAt(i) - 'a';
        if (x.next[c] == null) {
            x.next[c] = new Node();
            nodes++;
        }
        x = x.next[c];
        x.pass++;
    }
    x.end = true;
}

Node walk(String s) {
    Node x = root;
    for (int i = 0; i < s.length() && x != null; i++) {
        x = x.next[s.charAt(i) - 'a'];
    }
    return x;
}

boolean contains(String word) {
    Node x = walk(word);
    return x != null && x.end;
}

int countPrefix(String prefix) {
    Node x = walk(prefix);
    return x == null ? 0 : x.pass;
}
```

`contains` 和 `startsWith` 的唯一区别是最后要不要看 `end`。`ca` 走得到，但不是单词。

开头的 `contains` 判断是为了**重复插入不重复计数**，否则 `car` 插两次，`countPrefix("car")` 会从 3 变成 4。

### 删除：靠 pass 判断能不能摘

```java
void delete(String word) {
    if (!contains(word)) return;
    Node x = root;
    for (int i = 0; i < word.length(); i++) {
        int c = word.charAt(i) - 'a';
        if (--x.next[c].pass == 0) {          // 没有别的单词用它，整段摘掉
            nodes -= word.length() - i;
            x.next[c] = null;
            return;
        }
        x = x.next[c];
    }
    x.end = false;
}
```

- 删 `care`：走到 `e` 时计数减为 0，说明没有别的单词用它，摘掉，节点数 10 → 9。
- 再删 `car`：`r` 的计数还有 1（`card` 要用），节点不能摘，只把 `end` 改成 false。

## 二、字典树的内存账

数组版每个节点要存 26 个引用。64 位 JVM 开启压缩指针时，数组占 16 + 26 × 4 = 120 字节，节点对象约 24 字节，合计约 **144 字节**，而它只代表一个字母。

| 孩子的存法 | 查一步 | 适合 |
| --- | --- | --- |
| 数组 `Node[26]` | O(1)，最快 | 只有小写字母、前缀重叠多 |
| `HashMap<Character, Node>` | O(1)，常数大 | 中文等大字符集、孩子稀疏 |
| 压缩字典树（只有一个孩子的链合并成一条边） | 要比较一段字符串 | 长键、分叉少，例如 IP 路由表、URL 路由 |

单纯判断单词是否存在，用 `HashSet` 更省。只有用到前缀时字典树才值得，典型场景是搜索框自动补全、敏感词匹配、在网格里同时搜很多单词（配合[回溯](#/paradigm/backtracking)提前剪枝）。

## 三、并查集：只回答「是不是一伙的」

有 n 个人，陆续告诉你谁和谁认识，随时询问两人是否在同一个圈子。每次用 [BFS](#/graph/traversal) 查要 O(V + E)；并查集给每个集合选一个**代表**（树根），两人的代表相同就是一伙。

只需要一个 `parent` 数组，根指向自己：

```java
int find(int x) {
    int root = x;
    while (parent[root] != root) {
        root = parent[root];
    }
    while (compress && parent[x] != root) {      // 路径压缩：沿路的点都直接指向根
        int up = parent[x];
        parent[x] = root;
        x = up;
    }
    return root;
}
```

```java
boolean union(int a, int b) {
    int ra = find(a), rb = find(b);
    if (ra == rb) return false;
    if (bySize && size[ra] < size[rb]) {
        int t = ra;
        ra = rb;
        rb = t;
    }
    parent[rb] = ra;
    size[ra] += size[rb];
    count--;
    return true;
}
```

合并的是**两个根**，不是 a 和 b 本身；小的挂到大的下面，树才不会变高。返回值也有用：返回 false 表示两者早已连通，这条边会形成环。

## 例子：8 个点的 7 次合并

依次合并 (0,1) (2,3) (0,2) (4,5) (6,7) (4,6) (0,4)：

| 合并 | parent 数组（下标 0～7） | 剩余集合数 |
| --- | --- | --- |
| 初始 | 0 1 2 3 4 5 6 7 | 8 |
| (0,1) | 0 **0** 2 3 4 5 6 7 | 7 |
| (2,3) | 0 0 2 **2** 4 5 6 7 | 6 |
| (0,2) | 0 0 **0** 2 4 5 6 7 | 5 |
| (4,5) | 0 0 0 2 4 **4** 6 7 | 4 |
| (6,7) | 0 0 0 2 4 4 6 **6** | 3 |
| (4,6) | 0 0 0 2 4 4 **4** 6 | 2 |
| (0,4) | 0 0 0 2 **0** 4 4 6 | 1 |

每次只改一个数。最后 7 → 6 → 4 → 0 要走 3 步，这也是 8 个点按大小合并时的最坏深度 log₂8。查一次 `find(7)`：

<figure class="fig">
<svg viewBox="0 0 760 210" class="dg" role="img" aria-label="图 2：find(7) 前后的父指针">
<text class="ts" x="170" y="18" text-anchor="middle" dominant-baseline="middle">7 次合并之后：7 到根要走 3 步</text>
<text class="ts" x="570" y="18" text-anchor="middle" dominant-baseline="middle">find(7) 之后：6 和 7 直接指向根</text>
<line class="l" x1="83.4" y1="91.3" x2="156.6" y2="54.7" marker-end="url(#arr)"/>
<line class="l" x1="155.6" y1="84.1" x2="164.4" y2="61.9" marker-end="url(#arr)"/>
<line class="l" x1="246.9" y1="90.7" x2="183.1" y2="55.3" marker-end="url(#arr)"/>
<line class="l" x1="135.8" y1="132.2" x2="144.2" y2="111.8" marker-end="url(#arr)"/>
<line class="l" x1="229.6" y1="134.5" x2="250.4" y2="109.5" marker-end="url(#arr)"/>
<line class="la" x1="290.4" y1="134.5" x2="269.6" y2="109.5" marker-end="url(#arr-a)"/>
<line class="la" x1="300" y1="177" x2="300" y2="161" marker-end="url(#arr-a)"/>
<circle class="b3" cx="170" cy="48" r="15"/>
<text class="tb" x="170" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="70" cy="98" r="15"/>
<text class="tb" x="70" y="98" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="150" cy="98" r="15"/>
<text class="tb" x="150" y="98" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="260" cy="98" r="15"/>
<text class="tb" x="260" y="98" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b1" cx="130" cy="146" r="15"/>
<text class="tb" x="130" y="146" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="220" cy="146" r="15"/>
<text class="tb" x="220" y="146" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b2" cx="300" cy="146" r="15"/>
<text class="tb" x="300" y="146" text-anchor="middle" dominant-baseline="middle">6</text>
<circle class="b2" cx="300" cy="192" r="15"/>
<text class="tb" x="300" y="192" text-anchor="middle" dominant-baseline="middle">7</text>
<line class="l" x1="463.3" y1="103.1" x2="556.7" y2="54.9" marker-end="url(#arr)"/>
<line class="l" x1="520.4" y1="99.2" x2="559.6" y2="58.8" marker-end="url(#arr)"/>
<line class="l" x1="570" y1="95" x2="570" y2="63" marker-end="url(#arr)"/>
<line class="l" x1="495.4" y1="148" x2="504.6" y2="124" marker-end="url(#arr)"/>
<line class="l" x1="570" y1="147" x2="570" y2="125" marker-end="url(#arr)"/>
<line class="la" x1="619.6" y1="99.2" x2="580.4" y2="58.8" marker-end="url(#arr-a)"/>
<line class="la" x1="676.7" y1="103.1" x2="583.3" y2="54.9" marker-end="url(#arr-a)"/>
<circle class="b3" cx="570" cy="48" r="15"/>
<text class="tb" x="570" y="48" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="450" cy="110" r="15"/>
<text class="tb" x="450" y="110" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="510" cy="110" r="15"/>
<text class="tb" x="510" y="110" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="570" cy="110" r="15"/>
<text class="tb" x="570" y="110" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b2" cx="630" cy="110" r="15"/>
<text class="tb" x="630" y="110" text-anchor="middle" dominant-baseline="middle">6</text>
<circle class="b2" cx="690" cy="110" r="15"/>
<text class="tb" x="690" y="110" text-anchor="middle" dominant-baseline="middle">7</text>
<circle class="b1" cx="490" cy="162" r="15"/>
<text class="tb" x="490" y="162" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="570" cy="162" r="15"/>
<text class="tb" x="570" y="162" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="la" x1="350" y1="98" x2="410" y2="98" marker-end="url(#arr-a)"/>
<text class="ta" x="380" y="82" text-anchor="middle" dominant-baseline="middle">压缩</text>
</svg>
<figcaption>图 2：箭头从孩子指向父亲。find 顺手把路上每个点都改挂到根上，下次再查就只要 1 步</figcaption>
</figure>

## 四、两个优化各贡献多少

1 万个点，全部合并后再对每个点查一次，统计沿父指针走的总步数：

| 优化 | 故意连成链 | 随机合并 |
| --- | --- | --- |
| 都不用 | 49 995 000 | 7 592 671 |
| 只用路径压缩 | 19 997 | 48 372 |
| 只用按大小合并 | 19 996 | 34 755 |
| 两个都用 | 19 996 | 24 408 |

- 都不用时，链的总步数是 0 + 1 + … + 9999 = 49 995 000，单次最坏 O(n)。
- 只按大小合并，深度不超过 log₂n：一个点的深度加 1，它所在的集合至少翻倍，最多翻 log₂n 次。
- 两个都用，均摊 O(α(n))。α 是反阿克曼函数，n 取任何现实中的数时都不超过 4，当常数看即可。

实际写题只写路径压缩通常也够快；需要撤销合并时不能压缩路径，此时只用按大小合并。

**判断无向图是否有环**：逐条加边，第一条合并失败的边就是答案。

```java
static int[] firstCycleEdge(int n, int[][] edges) {
    UnionFind uf = new UnionFind(n);
    for (int[] e : edges) {
        if (!uf.union(e[0], e[1])) return e;
    }
    return null;
}
```

边序列 `0-1, 1-2, 3-4, 2-0, 2-3` 会返回 `2-0`。[Kruskal 最小生成树](#/graph/mst-topo)就是「按权值排序 + 这个判断」。

## 深化：带权并查集，不只问连通，还问差多少

> 陆续给出「b 比 a 大 d」这样的信息，随时询问两个数的差；如果新信息和旧信息矛盾，要能发现。

给每个点多存一个 `diff[x]`，表示**值(x) − 值(parent[x])**。路径压缩时 x 改挂到根，差值要沿路累加：

```java
int find(int x) {
    if (parent[x] == x) return x;
    int p = parent[x];
    int root = find(p);
    diff[x] += diff[p];
    parent[x] = root;
    return root;
}

boolean union(int a, int b, long d) {
    int ra = find(a), rb = find(b);
    if (ra == rb) return diff[b] - diff[a] == d;
    long w = diff[a] + d - diff[b];           // 值(rb) - 值(ra)
    if (size[ra] < size[rb]) {
        int t = ra;
        ra = rb;
        rb = t;
        w = -w;
    }
    parent[rb] = ra;
    diff[rb] = w;
    size[ra] += size[rb];
    return true;
}
```

`w = diff[a] + d - diff[b]` 的来历：两次 find 之后，`diff[a]` 是 a 与 ra 的差，`diff[b]` 是 b 与 rb 的差，于是

```text
值(rb) - 值(ra) = (值(b) - diff[b]) - (值(a) - diff[a]) = d + diff[a] - diff[b]
```

用 5 个数试一遍：

| 输入 | 得到的信息 |
| --- | --- |
| 1 比 0 大 3，2 比 1 大 4 | 2 比 0 大 7 |
| 4 比 3 大 10 | 0 和 3 还没有关系，查询返回「未知」 |
| 4 比 2 大 −5 | 两组连上：4 比 0 大 2，3 比 0 大 −8 |
| 4 比 0 大 9 | 矛盾，拒绝（已知是 2） |

汇率换算、「谁和谁是对立阵营」（差值对 2 取余）、食物链一类的题，都是这个模型。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 查单词时不看 `end` | `ca` 被当成单词 | 区分 `contains` 和 `startsWith` |
| 重复插入仍然累加 `pass` | 前缀计数偏大，删除后残留节点 | 先判断是否已存在 |
| 合并写成 `parent[a] = b` | a 原来的集合被拆散，其他成员丢失 | 合并两个根：`parent[find(a)] = find(b)` |
| 判断连通用 `parent[a] == parent[b]` | 没有压缩过的点会误判为不连通 | 比较 `find(a) == find(b)` |
| 递归版 `find` 加长链 | 栈溢出 | 用迭代，或保证按大小合并 |
| 想从并查集里删一条边 | 不支持，信息已经合并了 | 离线倒序处理，把删边变成加边 |

## 自测题

> [!QUESTION] 100 万个单词的字典树里查一个 8 字母的单词，要走几步？
> 最多 8 步，与 100 万无关。前缀不存在时还会提前停下。

> [!QUESTION] 删除 `car` 后，为什么图 1 里的 `r` 节点还在？
> `card`（以及 `care`）的路径要经过 `r`，它的 `pass` 减 1 后仍大于 0。只需把 `end` 改成 false，表示没有单词在这里结束。

> [!QUESTION] 按大小合并时，为什么深度不超过 log₂n？
> 一个点的深度加 1，只发生在它所在的集合被挂到另一个不更小的集合下面时，合并后集合大小至少翻倍。从 1 翻倍到 n，最多 log₂n 次。

> [!QUESTION] n 个点的无向图，怎样用并查集判断它是一棵树？
> 恰好 n − 1 条边，并且每条边合并时都返回 true（没有环），最后集合数为 1。

> [!QUESTION] 岛屿数量用 BFS 也能做，什么时候必须用并查集？
> 当格子是**一个一个变成陆地**、每次都要问当前岛屿数时。每次重跑 BFS 要 O(mn)；并查集每加一格只需和四个邻居合并，近似 O(1)。
