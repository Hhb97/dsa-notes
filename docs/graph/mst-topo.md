---
level: 进阶
tags: [最小生成树, Kruskal, Prim, 拓扑排序, 关键路径, DAG]
summary: 用切分性质理解 Kruskal 和 Prim 为什么能贪心，再讲两种拓扑排序写法，并延伸到任务编排中的关键路径。
---

# 最小生成树与拓扑排序

> [!ABSTRACT] 一句话版本
> - **最小生成树**：无向图里选 V − 1 条边连通所有点，总权值最小。Kruskal 按边从小到大选，Prim 从一个点往外长。
> - **拓扑排序**：有向无环图里，把点排成一行，让所有箭头都朝同一个方向。每次取入度为 0 的点即可。
> - 拓扑排序顺带判环：**取不完就是有环**。在拓扑序上做一遍动态规划，就得到关键路径。

## 一、最小生成树解决什么问题

6 个机房要用光缆连通，每两点之间铺设代价不同，怎样总花费最少？连通 6 个点至少要 5 条边，多一条就会成环，而环上去掉最贵的那条仍然连通，所以答案一定是一棵树。

<figure class="fig">
<svg viewBox="0 0 760 204" class="dg" role="img" aria-label="图 1：6 个点的无向图和它的最小生成树">
<line class="la" x1="170" y1="61" x2="170" y2="139"/>
<text class="ta" x="158" y="100" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="la" x1="184.7" y1="51.2" x2="285.3" y2="93.8"/>
<text class="ta" x="241" y="59.5" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="la" x1="64.5" y1="106.7" x2="155.5" y2="148.3"/>
<text class="ta" x="104" y="141.5" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="ld" x1="184.7" y1="148.8" x2="285.3" y2="106.2"/>
<text class="ts" x="243" y="140.5" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="ld" x1="64.5" y1="93.3" x2="155.5" y2="51.7"/>
<text class="ts" x="104" y="59.5" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="la" x1="430" y1="61" x2="430" y2="139"/>
<text class="ta" x="442" y="100" text-anchor="middle" dominant-baseline="middle">6</text>
<line class="la" x1="314.7" y1="93.8" x2="415.3" y2="51.2"/>
<text class="ta" x="359" y="59.5" text-anchor="middle" dominant-baseline="middle">7</text>
<line class="ld" x1="314.7" y1="106.2" x2="415.3" y2="148.8"/>
<text class="ts" x="359" y="141.5" text-anchor="middle" dominant-baseline="middle">8</text>
<circle class="b1" cx="50" cy="100" r="16"/>
<text class="tb" x="50" y="100" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="170" cy="45" r="16"/>
<text class="tb" x="170" y="45" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="170" cy="155" r="16"/>
<text class="tb" x="170" y="155" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="300" cy="100" r="16"/>
<text class="tb" x="300" y="100" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="430" cy="45" r="16"/>
<text class="tb" x="430" y="45" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b1" cx="430" cy="155" r="16"/>
<text class="tb" x="430" y="155" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="500" y="44" dominant-baseline="middle">实线：选中的 5 条边</text>
<text class="ta" x="500" y="72" dominant-baseline="middle">1 + 2 + 3 + 6 + 7 = 19</text>
<text class="tb" x="500" y="106" dominant-baseline="middle">虚线：没选</text>
<text class="ts" x="500" y="132" dominant-baseline="middle">2-3（4）、0-1（5）会形成环</text>
<text class="ts" x="500" y="154" dominant-baseline="middle">3-5（8）轮到之前已经选够 5 条</text>
</svg>
<figcaption>图 1：6 个点只需要 5 条边就能连通，多选任何一条都会形成环</figcaption>
</figure>

**为什么可以贪心？** 把点任意分成两组，连接两组的边里，**权值最小的那条一定能出现在某棵最小生成树里**（切分性质）。理由：假设某棵最小生成树没用这条边 e，把 e 加进去会形成一个环，环上必有另一条跨越两组的边 f，且 f 不小于 e，用 e 换掉 f 仍是生成树，总权值不会变大。

Kruskal 和 Prim 只是选「两组」的方式不同。

## 二、Kruskal：从最便宜的边开始

按权值从小到大看每条边，两端还不连通就选，已经连通就跳过。判断是否连通正好用[并查集](#/tree/trie-union-find)：

```java
static long kruskal(int n, int[][] edges) {
    int[][] sorted = edges.clone();
    Arrays.sort(sorted, (a, b) -> Integer.compare(a[2], b[2]));
    UnionFind uf = new UnionFind(n);
    long total = 0;
    int picked = 0;
    for (int[] e : sorted) {
        if (picked == n - 1) break;            // 选够了
        boolean ok = uf.union(e[0], e[1]);
        if (!ok) continue;                     // 会成环
        total += e[2];
        picked++;
    }
    return picked == n - 1 ? total : -1;       // 不连通
}
```

瓶颈是排序：O(E log E)。

## 三、Prim：从一个点往外长

维护「已在树里」的点集，每次选**从树内连到树外**的最便宜的边。和 [Dijkstra](#/graph/shortest-path) 的代码几乎一样，区别只在堆里放什么：Prim 放**这条边的权值**，Dijkstra 放**从起点累计的距离**。

```java
boolean[] in = new boolean[n];
PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Integer.compare(a[2], b[2]));
in[0] = true;
heap.addAll(g.get(0));
long total = 0;
int count = 1;
while (!heap.isEmpty() && count < n) {
    int[] e = heap.poll();
    if (in[e[1]]) {                            // 另一端已经在树里
        continue;
    }
    in[e[1]] = true;
    count++;
    total += e[2];
    for (int[] next : g.get(e[1])) if (!in[next[1]]) heap.offer(next);
}
return count == n ? total : -1;
```

| | Kruskal | Prim（堆） | Prim（数组） |
| --- | --- | --- | --- |
| 复杂度 | O(E log E) | O(E log E) | O(V²) |
| 适合 | 边已给成列表、稀疏图 | 已有邻接表 | 稠密图、任意两点都有边 |
| 需要 | 并查集 | 堆 | 只要一个距离数组 |

## 例子：两种算法选边的过程

图 1 上，Kruskal 依次看的边：

| 边 | 权 | 结果 | 累计 |
| --- | --- | --- | --- |
| 1-2 | 1 | 选 | 1 |
| 1-3 | 2 | 选 | 3 |
| 0-2 | 3 | 选 | 6 |
| 2-3 | 4 | 2 和 3 已连通，跳过 | 6 |
| 0-1 | 5 | 跳过 | 6 |
| 4-5 | 6 | 选，此时有两棵不相连的树 | 12 |
| 3-4 | 7 | 选，连成一棵，选够 5 条 | 19 |

Prim 从 0 出发，右列是处理后堆里剩下的权值：

| 出堆的边 | 权 | 结果 | 堆 |
| --- | --- | --- | --- |
| 0-2 | 3 | 2 加入 | 1 4 5 |
| 2-1 | 1 | 1 加入 | 2 4 5 |
| 1-3 | 2 | 3 加入 | 4 5 7 8 |
| 2-3 | 4 | 两端都在树里，跳过 | 5 7 8 |
| 0-1 | 5 | 跳过 | 7 8 |
| 3-4 | 7 | 4 加入 | 6 8 |
| 4-5 | 6 | 5 加入，完成 | 8 |

顺序不同，总和都是 19。Prim 的树始终是一整块，Kruskal 的中间状态是一片森林。

> [!IMPORTANT] 最小生成树不是最短路
> 在图 1 的树上从 0 走到 5，要经过 0-2-1-3-4-5，共 19；原图里走 0-2-1-3-5 只要 14。最小生成树让**总和**最小，不保证任意两点之间最短。

## 四、拓扑排序：先做没有前置的

编译模块、安装依赖、排课程，都是「有些事必须在另一些事之前」。

<figure class="fig">
<svg viewBox="0 0 760 190" class="dg" role="img" aria-label="图 2：拓扑排序的依赖图">
<line class="l" x1="75.8" y1="57.6" x2="174.2" y2="42.4" marker-end="url(#arr)"/>
<line class="l" x1="75.6" y1="63.6" x2="174.4" y2="86.4" marker-end="url(#arr)"/>
<line class="l" x1="74.9" y1="134.3" x2="175.1" y2="95.7" marker-end="url(#arr)"/>
<line class="l" x1="75.9" y1="138.7" x2="414.1" y2="111.3" marker-end="url(#arr)"/>
<line class="l" x1="206" y1="40" x2="304" y2="40" marker-end="url(#arr)"/>
<line class="l" x1="333.5" y1="48.6" x2="416.5" y2="101.4" marker-end="url(#arr)"/>
<circle class="b3" cx="60" cy="60" r="16"/>
<text class="tb" x="60" y="60" text-anchor="middle" dominant-baseline="middle">5</text>
<circle class="b3" cx="60" cy="140" r="16"/>
<text class="tb" x="60" y="140" text-anchor="middle" dominant-baseline="middle">4</text>
<circle class="b1" cx="190" cy="40" r="16"/>
<text class="tb" x="190" y="40" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="190" cy="90" r="16"/>
<text class="tb" x="190" y="90" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="320" cy="40" r="16"/>
<text class="tb" x="320" y="40" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="430" cy="110" r="16"/>
<text class="tb" x="430" y="110" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="60" y="174" text-anchor="middle" dominant-baseline="middle">入度 0，可以先做</text>
<text class="tb" x="510" y="34" dominant-baseline="middle">入度（0～5）</text>
<text class="tm" x="510" y="58" dominant-baseline="middle">2 2 1 1 0 0</text>
<text class="tb" x="510" y="94" dominant-baseline="middle">一种合法顺序</text>
<text class="tm" x="510" y="118" dominant-baseline="middle">4 5 2 0 3 1</text>
<text class="ts" x="510" y="150" dominant-baseline="middle">每条箭头都从左指向右</text>
</svg>
<figcaption>图 2：箭头 u→v 表示 u 必须在 v 之前。5、4 没有前置，谁先都行，所以答案不唯一</figcaption>
</figure>

**Kahn 算法**：统计入度，把入度为 0 的放进队列；每取出一个，就把它指向的点入度减 1，减到 0 的入队。

```java
static List<Integer> kahn(List<List<Integer>> g) {
    int n = g.size();
    int[] indeg = new int[n];
    for (List<Integer> out : g) for (int v : out) indeg[v]++;
    Queue<Integer> q = new ArrayDeque<>();
    for (int i = 0; i < n; i++) if (indeg[i] == 0) q.offer(i);
    List<Integer> order = new ArrayList<>();
    while (!q.isEmpty()) {
        int u = q.poll();
        order.add(u);
        for (int v : g.get(u)) {
            if (--indeg[v] == 0) q.offer(v);
        }
    }
    return order;
}
```

| 取出 | 入度（0～5） | 队列 |
| --- | --- | --- |
| 4 | 1 1 1 1 0 0 | 5 |
| 5 | 0 1 0 1 0 0 | 2 0 |
| 2 | 0 1 0 0 0 0 | 0 3 |
| 0 | 不变 | 3 |
| 3 | 0 0 0 0 0 0 | 1 |
| 1 | 不变 | 空 |

环上的点互相等待，入度永远减不到 0。加一条 1→2，形成 2→3→1→2，就只能取出 `4 5 0` 三个点，**数量不足 6 就说明有环**。没取出的点是在环上，或者排在环的后面。

**DFS 写法**：一个点的所有后继都处理完才轮到它，所以把「完成顺序」倒过来就是拓扑序。这里同样要用[三种颜色](#/graph/traversal)判环：

```java
static List<Integer> topoDfs(List<List<Integer>> g) {
    int[] color = new int[g.size()];
    List<Integer> post = new ArrayList<>();
    for (int i = 0; i < g.size(); i++) {
        if (color[i] == 0 && !dfs(g, i, color, post)) return null;
    }
    Collections.reverse(post);
    return post;
}

static boolean dfs(List<List<Integer>> g, int u, int[] color, List<Integer> post) {
    color[u] = 1;
    for (int v : g.get(u)) {
        if (color[v] == 1) return false;
        if (color[v] == 0 && !dfs(g, v, color, post)) return false;
    }
    color[u] = 2;
    post.add(u);
    return true;
}
```

它得到 `5 4 2 3 1 0`，与 Kahn 的结果不同，但都合法。要求「字典序最小」时，把 Kahn 的队列换成小顶堆。

## 深化：关键路径，任务编排里谁是瓶颈

每个任务有耗时，没有依赖的可以并行，问最短多久能全部完成、哪些任务不能拖。给图 2 的任务 0～5 分别加上耗时 `5 1 4 2 2 3`。

- **最早开始**：所有前置都完成的时刻，按拓扑序从前往后取最大值；
- **最晚开始**：不耽误任何后继的最晚时刻，按拓扑序从后往前取最小值；
- 两者相等的任务没有余量，连起来就是**关键路径**。

```java
static int[][] schedule(List<List<Integer>> g, int[] cost) {
    int n = g.size();
    List<Integer> order = kahn(g);
    if (order.size() < n) throw new IllegalArgumentException("有环");
    int[] earliest = new int[n];
    int finish = 0;
    for (int u : order) {
        finish = Math.max(finish, earliest[u] + cost[u]);
        for (int v : g.get(u)) earliest[v] = Math.max(earliest[v], earliest[u] + cost[u]);
    }
    int[] latest = new int[n];
    for (int i = n - 1; i >= 0; i--) {
        int u = order.get(i), deadline = finish;
        for (int v : g.get(u)) deadline = Math.min(deadline, latest[v]);
        latest[u] = deadline - cost[u];
    }
    return new int[][]{earliest, latest};
}
```

| 任务 | 耗时 | 最早开始 | 最晚开始 | 余量 |
| --- | --- | --- | --- | --- |
| 5 | 3 | 0 | 0 | 0 |
| 2 | 4 | 3 | 3 | 0 |
| 3 | 2 | 7 | 7 | 0 |
| 1 | 1 | 9 | 9 | 0 |
| 4 | 2 | 0 | 3 | 3 |
| 0 | 5 | 3 | 5 | 2 |

<figure class="fig">
<svg viewBox="0 0 760 248" class="dg" role="img" aria-label="图 3：关键路径的甘特图">
<line class="ld" x1="110" y1="28" x2="110" y2="214"/>
<text class="ts" x="110" y="16" text-anchor="middle" dominant-baseline="middle">0</text>
<line class="ld" x1="164" y1="28" x2="164" y2="214"/>
<text class="ts" x="164" y="16" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="ld" x1="218" y1="28" x2="218" y2="214"/>
<text class="ts" x="218" y="16" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="ld" x1="272" y1="28" x2="272" y2="214"/>
<text class="ts" x="272" y="16" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="ld" x1="326" y1="28" x2="326" y2="214"/>
<text class="ts" x="326" y="16" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="ld" x1="380" y1="28" x2="380" y2="214"/>
<text class="ts" x="380" y="16" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="ld" x1="434" y1="28" x2="434" y2="214"/>
<text class="ts" x="434" y="16" text-anchor="middle" dominant-baseline="middle">6</text>
<line class="ld" x1="488" y1="28" x2="488" y2="214"/>
<text class="ts" x="488" y="16" text-anchor="middle" dominant-baseline="middle">7</text>
<line class="ld" x1="542" y1="28" x2="542" y2="214"/>
<text class="ts" x="542" y="16" text-anchor="middle" dominant-baseline="middle">8</text>
<line class="ld" x1="596" y1="28" x2="596" y2="214"/>
<text class="ts" x="596" y="16" text-anchor="middle" dominant-baseline="middle">9</text>
<line class="ld" x1="650" y1="28" x2="650" y2="214"/>
<text class="ts" x="650" y="16" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="tb" x="60" y="45" text-anchor="middle" dominant-baseline="middle">任务 5</text>
<rect class="b3" x="110" y="34" width="162" height="22"/>
<text class="tb" x="191" y="45" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="60" y="75" text-anchor="middle" dominant-baseline="middle">任务 2</text>
<rect class="b3" x="272" y="64" width="216" height="22"/>
<text class="tb" x="380" y="75" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="tb" x="60" y="105" text-anchor="middle" dominant-baseline="middle">任务 3</text>
<rect class="b3" x="488" y="94" width="108" height="22"/>
<text class="tb" x="542" y="105" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="60" y="135" text-anchor="middle" dominant-baseline="middle">任务 1</text>
<rect class="b3" x="596" y="124" width="54" height="22"/>
<text class="tb" x="623" y="135" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="t" x="60" y="165" text-anchor="middle" dominant-baseline="middle">任务 4</text>
<rect class="bg" x="110" y="154" width="270" height="22"/>
<rect class="b1" x="110" y="154" width="108" height="22"/>
<text class="tb" x="164" y="165" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="t" x="60" y="195" text-anchor="middle" dominant-baseline="middle">任务 0</text>
<rect class="bg" x="272" y="184" width="378" height="22"/>
<rect class="b1" x="272" y="184" width="270" height="22"/>
<text class="tb" x="407" y="195" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="ts" x="380" y="234" text-anchor="middle" dominant-baseline="middle">橙色一环扣一环，是关键路径；虚线框是可以拖延的范围</text>
</svg>
<figcaption>图 3：总工期 10。任务 0 最多晚 2、任务 4 最多晚 3，不影响完工；橙色任务晚 1 天，总工期就晚 1 天</figcaption>
</figure>

所有任务串行要 17，并行后是 10。继续加机器也快不了，**只有缩短 5、2、3、1 才有用**；任务 0 虽然耗时最长，优化它没有任何效果。优化接口里多个并行的下游调用、缩短 CI 流水线，都是这个分析方法。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 对有向图用 Kruskal 或 Prim | 结果不一定正确 | 有向图是另一个问题（最小树形图） |
| 不检查是否选够 V − 1 条边 | 图不连通时返回了偏小的总和 | 判断数量，不够就报告无解 |
| 最小生成树当成最短路用 | 两点间的路可能很绕 | 最短路用 Dijkstra |
| Kahn 结束后不核对数量 | 有环时悄悄漏掉任务 | `order.size() < n` 就报错 |
| 依赖方向建反 | 拓扑序整个倒过来 | 「a 依赖 b」建 b→a |
| DFS 拓扑忘记反转 | 得到逆序 | 后序倒过来，或头插 |

## 自测题

> [!QUESTION] 所有边权互不相同时，最小生成树唯一吗？
> 唯一。每次切分中最小的跨越边都只有一条，没有第二种选择。有相同权值时可能有多棵，但总权值相同。

> [!QUESTION] Kruskal 能处理负权边吗？
> 能。它只比较大小，不依赖非负。切分性质的证明里也没有用到权值为正。

> [!QUESTION] 给最小生成树的每条边都加 10，它还是最小生成树吗？最短路呢？
> 最小生成树不变，因为所有生成树都恰好有 V − 1 条边，总和同时加 10(V − 1)。最短路可能变，因为不同路径的边数不同。

> [!QUESTION] 怎样判断拓扑序是否唯一？
> 运行 Kahn 时，每次取出前队列里都恰好只有 1 个点，就唯一。图 2 一开始有 4 和 5 两个点，所以不唯一。

> [!QUESTION] 关键路径上的任务缩短 1 天，总工期一定缩短 1 天吗？
> 不一定。如果有两条并列的关键路径，只缩短其中一条没有用；或者缩短后，另一条原本次长的路径变成了瓶颈。
