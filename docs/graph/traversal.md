---
level: 进阶
tags: [图, 邻接表, DFS, BFS, 连通分量, 判环, 网格搜索]
summary: 选对图的存储方式，写对 DFS 与 BFS，并用它们求最少步数、连通分量、判环和岛屿数量，重点讲清标记时机。
---

# 图的存储、DFS 与 BFS

> [!ABSTRACT] 一句话版本
> - 稀疏图用**邻接表**，空间 O(V + E)；点少边多，或要 O(1) 判断两点是否相邻，才用邻接矩阵。
> - DFS 一条路走到底，适合判环、连通、拓扑；BFS 一圈一圈向外，**无权图里第一次到达就是最少步数**。
> - 两者都必须标记访问过的点；BFS 要在**入队时**标记，不是出队时。

## 一、图和树差在哪

[树](#/tree/binary-tree)里每个节点只有一条路能走到，遍历不会重复。图里可以绕圈、可以有多条路，所以多两件事：

1. 要记录哪些点**访问过**，否则死循环；
2. 图可能**不连通**，从一个点出发不一定走得完，外面要再套一层循环。

很多题没有写「图」字，但有「状态」和「一步能变成什么」：迷宫的格子、单词接龙里的单词、课程的先后关系。先说清**点是什么、边是什么**，题就做了一半。

## 二、怎么存

10 万个点、50 万条边的无向图，各种存法的空间：

| 存法 | 空间 | 10 万点 50 万边 | 枚举邻居 | 判断 u-v 是否相邻 |
| --- | --- | --- | --- | --- |
| 邻接矩阵 `boolean[V][V]` | O(V²) | 约 10 GB | O(V) | O(1) |
| 邻接表 `List<List<Integer>>` | O(V + E) | 几十 MB（有对象开销） | O(度数) | O(度数) |
| 数组版邻接表（三个 `int[]`：head、next、to） | O(V + E) | 8.4 MB | O(度数) | O(度数) |

无向图的每条边要**存两次**，两个方向各一次。

```java
static List<List<Integer>> build(int n, int[][] edges, boolean directed) {
    List<List<Integer>> g = new ArrayList<>();
    for (int i = 0; i < n; i++) g.add(new ArrayList<>());
    for (int[] e : edges) {
        g.get(e[0]).add(e[1]);
        if (!directed) g.get(e[1]).add(e[0]);
    }
    return g;
}
```

<figure class="fig">
<svg viewBox="0 0 760 196" class="dg" role="img" aria-label="图 1：8 个点的无向图，以及从 0 出发的 BFS 分层">
<line class="la" x1="63.4" y1="93.3" x2="136.6" y2="56.7"/>
<line class="la" x1="63.4" y1="106.7" x2="136.6" y2="143.3"/>
<line class="la" x1="165" y1="50" x2="250" y2="50"/>
<line class="la" x1="161.3" y1="59.8" x2="253.7" y2="140.2"/>
<line class="l" x1="165" y1="150" x2="250" y2="150"/>
<line class="la" x1="278.4" y1="56.7" x2="351.6" y2="93.3"/>
<line class="l" x1="278.4" y1="143.3" x2="351.6" y2="106.7"/>
<line class="l" x1="420" y1="75" x2="420" y2="125"/>
<circle class="b3" cx="50" cy="100" r="15"/>
<text class="tb" x="50" y="100" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="150" cy="50" r="15"/>
<text class="tb" x="150" y="50" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="150" cy="150" r="15"/>
<text class="tb" x="150" y="150" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b2" cx="265" cy="50" r="15"/>
<text class="tb" x="265" y="50" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b2" cx="265" cy="150" r="15"/>
<text class="tb" x="265" y="150" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b5" cx="365" cy="100" r="15"/>
<text class="tb" x="365" y="100" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b" cx="420" cy="60" r="15"/>
<text class="tb" x="420" y="60" text-anchor="middle" dominant-baseline="middle">6</text>
<circle class="b" cx="420" cy="140" r="15"/>
<text class="tb" x="420" y="140" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="ts" x="50" y="184" text-anchor="middle" dominant-baseline="middle">距离 0</text>
<text class="ts" x="150" y="184" text-anchor="middle" dominant-baseline="middle">距离 1</text>
<text class="ts" x="265" y="184" text-anchor="middle" dominant-baseline="middle">距离 2</text>
<text class="ts" x="365" y="184" text-anchor="middle" dominant-baseline="middle">距离 3</text>
<text class="ts" x="440" y="184" text-anchor="middle" dominant-baseline="middle">到不了</text>
<text class="tb" x="540" y="24" text-anchor="middle" dominant-baseline="middle">0</text>
<line class="l" x1="552" y1="24" x2="578" y2="24" marker-end="url(#arr)"/>
<text class="tm" x="588" y="24" dominant-baseline="middle">1 2</text>
<text class="tb" x="540" y="46" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="552" y1="46" x2="578" y2="46" marker-end="url(#arr)"/>
<text class="tm" x="588" y="46" dominant-baseline="middle">0 3 4</text>
<text class="tb" x="540" y="68" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="552" y1="68" x2="578" y2="68" marker-end="url(#arr)"/>
<text class="tm" x="588" y="68" dominant-baseline="middle">0 4</text>
<text class="tb" x="540" y="90" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="l" x1="552" y1="90" x2="578" y2="90" marker-end="url(#arr)"/>
<text class="tm" x="588" y="90" dominant-baseline="middle">1 5</text>
<text class="tb" x="540" y="112" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="l" x1="552" y1="112" x2="578" y2="112" marker-end="url(#arr)"/>
<text class="tm" x="588" y="112" dominant-baseline="middle">1 2 5</text>
<text class="tb" x="540" y="134" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="l" x1="552" y1="134" x2="578" y2="134" marker-end="url(#arr)"/>
<text class="tm" x="588" y="134" dominant-baseline="middle">3 4</text>
<text class="tb" x="540" y="156" text-anchor="middle" dominant-baseline="middle">6</text>
<line class="l" x1="552" y1="156" x2="578" y2="156" marker-end="url(#arr)"/>
<text class="tm" x="588" y="156" dominant-baseline="middle">7</text>
<text class="tb" x="540" y="178" text-anchor="middle" dominant-baseline="middle">7</text>
<line class="l" x1="552" y1="178" x2="578" y2="178" marker-end="url(#arr)"/>
<text class="tm" x="588" y="178" dominant-baseline="middle">6</text>
<text class="ts" x="690" y="100" text-anchor="middle" dominant-baseline="middle">邻接表</text>
</svg>
<figcaption>图 1：加粗的边是每个点第一次被发现时走的边，组成一棵 BFS 树；6 和 7 属于另一个连通分量</figcaption>
</figure>

## 三、DFS：走到底再回头

```java
static void dfs(List<List<Integer>> g, int u, boolean[] seen, List<Integer> order) {
    seen[u] = true;
    order.add(u);
    for (int v : g.get(u)) {
        if (!seen[v]) dfs(g, v, seen, order);
    }
}
```

从 0 出发的访问顺序是 `0 1 3 5 4 2`。注意 4 是从 5 走过去的，尽管 1 和 4 直接相连：**DFS 找到的路径不一定短**。

时间 O(V + E)：每个点进入一次，每条边被检查两次。不连通时，对每个没访问过的点再启动一次，启动次数就是**连通分量数**，本图是 2：

```java
static int components(List<List<Integer>> g) {
    boolean[] seen = new boolean[g.size()];
    int count = 0;
    for (int i = 0; i < g.size(); i++) {
        if (seen[i]) continue;
        count++;
        dfs(g, i, seen, new ArrayList<>());
    }
    return count;
}
```

递归深度最多为 V。10 万个点连成一条链时很可能栈溢出，要改成显式的栈，或直接用 BFS。

## 四、BFS：一圈一圈往外

```java
static int[] bfs(List<List<Integer>> g, int s, int[] prev) {
    int[] dist = new int[g.size()];
    Arrays.fill(dist, -1);
    Arrays.fill(prev, -1);
    Queue<Integer> q = new ArrayDeque<>();
    dist[s] = 0;
    q.offer(s);
    while (!q.isEmpty()) {
        int u = q.poll();
        for (int v : g.get(u)) {
            if (dist[v] != -1) continue;
            dist[v] = dist[u] + 1;
            prev[v] = u;
            q.offer(v);
        }
        trace.add(u + " " + q);
    }
    return dist;
}
```

（源码里那行 `trace` 只用于记录下面的表格。）

为什么第一次到达就是最少步数？队列里的点按距离从小到大排列，且最多只有 d 和 d + 1 两种距离。如果有更短的路，那条路上的前一个点会更早出队，这个点早就被发现了。**这个结论只在每条边代价相同时成立**，边有权值要用[最短路算法](#/graph/shortest-path)。

`prev` 记录从谁走来，倒着走回去就能还原路径：5 ← 3 ← 1 ← 0。

| | DFS | BFS |
| --- | --- | --- |
| 数据结构 | 递归栈 | 队列 |
| 额外空间 | 最深路径的长度 | 最宽一层的点数 |
| 擅长 | 判环、拓扑、连通、枚举所有路径 | 最少步数、按层处理、多源扩散 |

## 例子：从 0 出发的 BFS

| 出队 | 新发现 | 出队后队列 | dist（0～7） |
| --- | --- | --- | --- |
| 0 | 1、2 | 1 2 | 0 1 1 – – – – – |
| 1 | 3、4 | 2 3 4 | 0 1 1 2 2 – – – |
| 2 | 无（4 已发现） | 3 4 | 不变 |
| 3 | 5 | 4 5 | 0 1 1 2 2 3 – – |
| 4 | 无 | 5 | 不变 |
| 5 | 无 | 空 | 不变 |

结束后 `dist = [0, 1, 1, 2, 2, 3, -1, -1]`，−1 就是到不了。

## 五、判断有没有环

**有向图**不能只记「访问过 / 没访问过」。菱形 0→1→3、0→2→3 里，3 会被遇到两次，但没有环。要区分「还在当前路径上」和「已经处理完」：

<figure class="fig">
<svg viewBox="0 0 760 206" class="dg" role="img" aria-label="图 2：有向图判环需要三种颜色">
<text class="tb" x="170" y="20" text-anchor="middle" dominant-baseline="middle">菱形：没有环</text>
<text class="tb" x="570" y="20" text-anchor="middle" dominant-baseline="middle">有环：1 → 2 → 3 → 1</text>
<line class="l" x1="74.6" y1="98.4" x2="155.4" y2="61.6" marker-end="url(#arr)"/>
<line class="l" x1="184.6" y1="61.6" x2="265.4" y2="98.4" marker-end="url(#arr)"/>
<line class="l" x1="74.6" y1="111.6" x2="155.4" y2="148.4" marker-end="url(#arr)"/>
<line class="la" x1="184.6" y1="148.4" x2="265.4" y2="111.6" marker-end="url(#arr-a)"/>
<circle class="b3" cx="60" cy="105" r="16"/>
<text class="tb" x="60" y="105" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b" cx="170" cy="55" r="16"/>
<text class="tb" x="170" y="55" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b3" cx="170" cy="155" r="16"/>
<text class="tb" x="170" y="155" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b" cx="280" cy="105" r="16"/>
<text class="tb" x="280" y="105" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="170" y="192" text-anchor="middle" dominant-baseline="middle">从 2 看 3：黑色，已经查完，安全</text>
<line class="l" x1="456" y1="105" x2="514" y2="105" marker-end="url(#arr)"/>
<line class="l" x1="544" y1="97.2" x2="606" y2="62.8" marker-end="url(#arr)"/>
<line class="l" x1="620" y1="71" x2="620" y2="139" marker-end="url(#arr)"/>
<line class="la" x1="606" y1="147.2" x2="544" y2="112.8" marker-end="url(#arr-a)"/>
<circle class="b3" cx="440" cy="105" r="16"/>
<text class="tb" x="440" y="105" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b3" cx="530" cy="105" r="16"/>
<text class="tb" x="530" y="105" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b3" cx="620" cy="55" r="16"/>
<text class="tb" x="620" y="55" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b3" cx="620" cy="155" r="16"/>
<text class="tb" x="620" y="155" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="570" y="192" text-anchor="middle" dominant-baseline="middle">从 3 看 1：灰色，还在当前路径上，有环</text>
<text class="ts" x="350" y="70" text-anchor="middle" dominant-baseline="middle">橙 = 灰色</text>
<text class="ts" x="350" y="92" text-anchor="middle" dominant-baseline="middle">正在处理</text>
<text class="ts" x="350" y="122" text-anchor="middle" dominant-baseline="middle">浅灰 = 黑色</text>
<text class="ts" x="350" y="144" text-anchor="middle" dominant-baseline="middle">已处理完</text>
</svg>
<figcaption>图 2：同样是「遇到访问过的点」，灰色才说明绕回了自己的祖先</figcaption>
</figure>

```java
static boolean visit(List<List<Integer>> g, int u, int[] color) {
    color[u] = 1;
    for (int v : g.get(u)) {
        if (color[v] == 1) return true;
        if (color[v] == 0 && visit(g, v, color)) return true;
    }
    color[u] = 2;
    return false;
}
```

**无向图**没有方向，走过去就能走回来，所以要排除「刚刚过来的那条边」，其余只要遇到访问过的点就是环：

```java
static boolean hasCycleUndirected(List<List<Integer>> g, int u, int parent, boolean[] seen) {
    seen[u] = true;
    for (int v : g.get(u)) {
        if (v == parent) continue;
        if (seen[v] || hasCycleUndirected(g, v, u, seen)) return true;
    }
    return false;
}
```

有向图判环还有一种做法是[拓扑排序](#/graph/mst-topo)；无向图也可以用[并查集](#/tree/trie-union-find)。

## 六、网格：不用建图的图

<figure class="fig">
<svg viewBox="0 0 760 196" class="dg" role="img" aria-label="图 3：网格中的 4 个岛屿">
<rect class="b1" x="60" y="20" width="46" height="38"/>
<text class="tb" x="83" y="39" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="106" y="20" width="46" height="38"/>
<text class="tb" x="129" y="39" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="152" y="20" width="46" height="38"/>
<text class="tb" x="175" y="39" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="198" y="20" width="46" height="38"/>
<text class="tb" x="221" y="39" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="244" y="20" width="46" height="38"/>
<text class="tb" x="267" y="39" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b1" x="60" y="58" width="46" height="38"/>
<text class="tb" x="83" y="77" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b1" x="106" y="58" width="46" height="38"/>
<text class="tb" x="129" y="77" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="152" y="58" width="46" height="38"/>
<text class="tb" x="175" y="77" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b2" x="198" y="58" width="46" height="38"/>
<text class="tb" x="221" y="77" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="244" y="58" width="46" height="38"/>
<text class="tb" x="267" y="77" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="60" y="96" width="46" height="38"/>
<text class="tb" x="83" y="115" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="106" y="96" width="46" height="38"/>
<text class="tb" x="129" y="115" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b3" x="152" y="96" width="46" height="38"/>
<text class="tb" x="175" y="115" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b" x="198" y="96" width="46" height="38"/>
<text class="tb" x="221" y="115" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="244" y="96" width="46" height="38"/>
<text class="tb" x="267" y="115" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="60" y="134" width="46" height="38"/>
<text class="tb" x="83" y="153" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="106" y="134" width="46" height="38"/>
<text class="tb" x="129" y="153" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b" x="152" y="134" width="46" height="38"/>
<text class="tb" x="175" y="153" text-anchor="middle" dominant-baseline="middle">0</text>
<rect class="b5" x="198" y="134" width="46" height="38"/>
<text class="tb" x="221" y="153" text-anchor="middle" dominant-baseline="middle">1</text>
<rect class="b5" x="244" y="134" width="46" height="38"/>
<text class="tb" x="267" y="153" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="t" x="350" y="40" dominant-baseline="middle">每个格子是一个点，上下左右相邻的 1 之间有边</text>
<text class="t" x="350" y="72" dominant-baseline="middle">遇到一个没标记过的 1：岛屿数加 1，</text>
<text class="t" x="350" y="94" dominant-baseline="middle">并用 BFS 把整座岛改成 0</text>
<text class="ta" x="350" y="130" dominant-baseline="middle">斜着相邻不算连通，所以这里是 4 座岛</text>
<text class="ts" x="350" y="158" dominant-baseline="middle">每格最多入队一次，总代价 O(行 × 列)</text>
</svg>
<figcaption>图 3：网格就是一张不用建表的图，邻居用方向数组算出来</figcaption>
</figure>

```java
static int countIslands(char[][] grid) {
    int m = grid.length, n = grid[0].length, count = 0;
    for (int i = 0; i < m; i++) {
        for (int j = 0; j < n; j++) {
            if (grid[i][j] != '1') continue;
            count++;
            Queue<int[]> q = new ArrayDeque<>();
            grid[i][j] = '0';
            q.offer(new int[]{i, j});
            while (!q.isEmpty()) {
                int[] c = q.poll();
                for (int[] d : DIRS) {
                    int x = c[0] + d[0], y = c[1] + d[1];
                    if (x < 0 || x >= m || y < 0 || y >= n || grid[x][y] != '1') continue;
                    grid[x][y] = '0';
                    q.offer(new int[]{x, y});
                }
            }
        }
    }
    return count;
}
```

直接把走过的 `1` 改成 `0`，省掉访问数组，但会修改输入，面试时要先问一句能不能改。

**多源 BFS**：如果问「每个空地离最近的 0 有多远」，不要从每个格子各跑一次，而是把**所有的 0 一起放进初始队列**，距离都是 0，再一圈圈扩散，总共仍是 O(行 × 列)。

## 深化：标记晚一步，代价差多少

BFS 应该在**入队时**标记。如果等到出队才标记，同一个点会在排队期间被多个邻居重复放进来。在空网格上从左上角出发，统计总入队次数：

| 写法 | 3 × 3 | 10 × 10 |
| --- | --- | --- |
| 入队时标记 | 9 | 100 |
| 出队时标记，重复的跳过 | 13 | 181 |
| 出队时标记，也不跳过 | 19 | 184 755 |

- 第二种每条边都可能多入队一次：10 × 10 网格有 180 条边，180 + 1 = 181。复杂度仍是 O(V + E)，只是浪费。
- 第三种每个格子的入队次数等于**从起点走到它的最短路径条数**，加起来是组合数 C(20, 10) − 1 = 184 755。边长每加 1，大约再乘 4，20 × 20 就跑不动了。

这类错误的麻烦在于**答案是对的**，小数据也很快，提交后才超时。看到 BFS 超时，先检查标记写在哪一行。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 出队时才标记 | 重复入队，严重时指数级 | 入队的同时标记 |
| 有向图判环只用两种状态 | 菱形被误判成有环 | 用三种颜色 |
| 只从 0 号点出发 | 漏掉其他连通分量 | 外层循环遍历所有点 |
| 无向图只加一个方向的边 | 有些点走不到 | 两个方向都加 |
| 带权图用 BFS 求最短路 | 得到的是边数最少，不是权值最小 | 用 Dijkstra |
| 越界判断写在取值之后 | 数组越界 | 先判断坐标范围，再读格子 |

## 自测题

> [!QUESTION] 1000 个点、40 万条边的无向图，用哪种存法？
> 最多可能有 1000 × 999 / 2 ≈ 50 万条边，这张图已经接近满了。邻接矩阵只占 1 MB（`boolean`），还能 O(1) 判断相邻，更合适。

> [!QUESTION] 用 DFS 能求无权图的最少步数吗？
> 能但代价高。DFS 第一次到达不保证最短，必须枚举所有路径取最小，最坏是指数级。例如本页的图里，DFS 走到 4 用了 4 步，最短只要 2 步。

> [!QUESTION] 无向图有 V 个点、E 条边、C 个连通分量，不遍历能判断有没有环吗？
> 能。没有环时每个分量都是树，共 V − C 条边。E > V − C 就一定有环。本页的图 E = 8、V − C = 6，所以有环。

> [!QUESTION] 三色标记里，如果忘了把处理完的点改成黑色，会怎样？
> 所有访问过的点都停留在灰色，等于退回两种状态，菱形会被误判成有环。

> [!QUESTION] 怎样用 BFS 判断一张图是不是二分图？
> 给起点染 0，邻居染 1，再下一层染 0，交替进行。遇到已染色的邻居和自己同色，就不是二分图。注意每个连通分量都要从头染一次。
