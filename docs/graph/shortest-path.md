---
level: 进阶
tags: [最短路, Dijkstra, Bellman-Ford, Floyd, 负权边, 0-1 BFS]
summary: 按边权和问法选对最短路算法，逐步推演 Dijkstra，并用反例说明负权边、负环和 Floyd 循环顺序为什么会出错。
---

# 最短路：Dijkstra、Bellman-Ford 与 Floyd

> [!ABSTRACT] 一句话版本
> - 所有算法都在做同一个动作「松弛」：**经过 u 到 v 更近，就更新 v**，差别只在按什么顺序松弛。
> - 单源、边权非负用 **Dijkstra**；有负权用 **Bellman-Ford**，还能查负环；要任意两点且点数在几百以内用 **Floyd**。
> - 边权全相同直接 BFS，只有 0 和 1 用双端队列。

## 一、先选算法

[BFS](#/graph/traversal) 求的是**边数最少**，边有不同代价时就不对了。先按条件对号入座：

| 条件 | 算法 | 复杂度 |
| --- | --- | --- |
| 边权全相同 | BFS | O(V + E) |
| 边权只有 0 和 1 | 0-1 BFS | O(V + E) |
| 边权非负，单源 | Dijkstra + 堆 | O((V + E) log V) |
| 边权非负，稠密图 | Dijkstra + 数组 | O(V²) |
| 有负权边，或要判断负环 | Bellman-Ford | O(V·E) |
| 任意两点之间 | Floyd | O(V³) |

松弛的写法永远是 `if (dist[u] + w < dist[v]) dist[v] = dist[u] + w`。`dist[v]` 任何时刻都对应一条真实存在的路径，所以它只会从上往下逼近正确答案。

> [!WARNING] 「无穷大」不要用 Integer.MAX_VALUE
> `Integer.MAX_VALUE + 1` 溢出成负数，会被当成更短的路。本页用 `Long.MAX_VALUE / 4`，两个相加也不会溢出。

## 二、Dijkstra：每次确定一个最近的点

<figure class="fig">
<svg viewBox="0 0 760 206" class="dg" role="img" aria-label="图 1：5 个点的带权有向图，从 0 出发的最短路">
<line class="l" x1="64.7" y1="93.8" x2="165.3" y2="51.2" marker-end="url(#arr)"/>
<text class="tb" x="109" y="58.5" text-anchor="middle" dominant-baseline="middle">4</text>
<line class="la" x1="64.7" y1="106.2" x2="165.3" y2="148.8" marker-end="url(#arr-a)"/>
<text class="ta" x="109" y="142.5" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="la" x1="180" y1="139" x2="180" y2="61" marker-end="url(#arr-a)"/>
<text class="ta" x="168" y="100" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="la" x1="196" y1="45" x2="304" y2="45" marker-end="url(#arr-a)"/>
<text class="ta" x="250" y="33" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="192.6" y1="145.1" x2="307.4" y2="54.9" marker-end="url(#arr)"/>
<text class="tb" x="266" y="104" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="la" x1="333.6" y1="53.5" x2="426.4" y2="111.5" marker-end="url(#arr-a)"/>
<text class="ta" x="392" y="72.5" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="l" x1="195.9" y1="152.9" x2="424.1" y2="122.1" marker-end="url(#arr)"/>
<text class="tb" x="310" y="151.5" text-anchor="middle" dominant-baseline="middle">8</text>
<circle class="b3" cx="50" cy="100" r="16"/>
<text class="tb" x="50" y="100" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="180" cy="45" r="16"/>
<text class="tb" x="180" y="45" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="180" cy="155" r="16"/>
<text class="tb" x="180" y="155" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="320" cy="45" r="16"/>
<text class="tb" x="320" y="45" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="440" cy="120" r="16"/>
<text class="tb" x="440" y="120" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="tb" x="520" y="40" dominant-baseline="middle">最短路径树（蓝线）</text>
<text class="t" x="520" y="70" dominant-baseline="middle">到 2：1（0→2）</text>
<text class="t" x="520" y="96" dominant-baseline="middle">到 1：3（0→2→1），不是直达的 4</text>
<text class="t" x="520" y="122" dominant-baseline="middle">到 3：4（0→2→1→3）</text>
<text class="t" x="520" y="148" dominant-baseline="middle">到 4：7（0→2→1→3→4）</text>
</svg>
<figcaption>图 1：0→1 直达要 4，绕道 2 只要 3。边数少不等于代价小，所以普通 BFS 不够用</figcaption>
</figure>

从还没确定的点里取 dist 最小的 u。因为边权非负，任何绕道其他未确定点再到 u 的路只会更长，所以 **u 的距离已经是最终答案**，可以放心用它去松弛邻居。

「取最小」交给[堆](#/tree/heap)。Java 的 `PriorityQueue` 不能高效修改已有元素，通行做法是**重复入堆，出堆时丢掉过期的**：

```java
static long[] dijkstra(List<List<Edge>> g, int s, int[] prev) {
    long[] dist = new long[g.size()];
    Arrays.fill(dist, INF);
    Arrays.fill(prev, -1);
    dist[s] = 0;
    PriorityQueue<long[]> heap = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
    heap.offer(new long[]{0, s});
    while (!heap.isEmpty()) {
        long[] top = heap.poll();
        int u = (int) top[1];
        if (top[0] > dist[u]) {            // 过期的旧记录
            continue;
        }
        for (Edge e : g.get(u)) {
            long nd = dist[u] + e.w;
            if (nd < dist[e.to]) {
                dist[e.to] = nd;
                prev[e.to] = u;
                heap.offer(new long[]{nd, e.to});
            }
        }
    }
    return dist;
}
```

每条边最多让一个元素入堆，堆里最多 E 个，每次 O(log E)；E ≤ V²，log E ≤ 2 log V，所以写成 O((V + E) log V)。稠密图里 E 接近 V²，不用堆、每轮线性扫描找最小反而更快，是 O(V²)。

## 例子：逐步推演图 1

堆里的元素写成（距离, 点）：

| 出堆 | dist（0～4） | 处理后的堆 |
| --- | --- | --- |
| (0, 0) | 0 4 1 ∞ ∞ | (1,2) (4,1) |
| (1, 2) | 0 **3** 1 **6** **9** | (3,1) (4,1) (6,3) (9,4) |
| (3, 1) | 0 3 1 **4** 9 | (4,1) (4,3) (6,3) (9,4) |
| (4, 1) | 过期，跳过 | (4,3) (6,3) (9,4) |
| (4, 3) | 0 3 1 4 **7** | (6,3) (7,4) (9,4) |
| (6, 3) | 过期，跳过 | (7,4) (9,4) |
| (7, 4) | 不变 | (9,4) |
| (9, 4) | 过期，跳过 | 空 |

`prev = [-1, 2, 0, 1, 3]`，从 4 倒着走：4 ← 3 ← 1 ← 2 ← 0。

点 1 先以 4 入堆，后来找到更短的 3 又入了一次，旧的 (4,1) 就留在堆里等着被跳过。

## 三、负权边：为什么 Dijkstra 会错

<figure class="fig">
<svg viewBox="0 0 760 210" class="dg" role="img" aria-label="图 2：负权边让先定型的点出错">
<line class="l" x1="74.9" y1="99.1" x2="185.1" y2="55.9" marker-end="url(#arr)"/>
<text class="tb" x="124" y="63.5" text-anchor="middle" dominant-baseline="middle">2</text>
<line class="l" x1="74.9" y1="110.9" x2="185.1" y2="154.1" marker-end="url(#arr)"/>
<text class="tb" x="124" y="147.5" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="la" x1="200" y1="144" x2="200" y2="66" marker-end="url(#arr-a)"/>
<text class="ta" x="184" y="105" text-anchor="middle" dominant-baseline="middle">-2</text>
<line class="l" x1="216" y1="50" x2="314" y2="50" marker-end="url(#arr)"/>
<text class="tb" x="265" y="38" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b3" cx="60" cy="105" r="16"/>
<text class="tb" x="60" y="105" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b4" cx="200" cy="50" r="16"/>
<text class="tb" x="200" y="50" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b1" cx="200" cy="160" r="16"/>
<text class="tb" x="200" y="160" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b1" cx="330" cy="50" r="16"/>
<text class="tb" x="330" y="50" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="t" x="400" y="40" dominant-baseline="middle">① 0 定型，得到 1 = 2，2 = 3</text>
<text class="t" x="400" y="70" dominant-baseline="middle">② 最小的是 1，以距离 2 定型</text>
<text class="t" x="400" y="100" dominant-baseline="middle">③ 3 = 2 + 1 = 3</text>
<text class="ta" x="400" y="130" dominant-baseline="middle">④ 轮到 2：2→1 给出 3 − 2 = 1，比 2 更小</text>
<text class="tb" x="400" y="160" dominant-baseline="middle">但 1 已经定型，不再更新</text>
<text class="ts" x="200" y="198" text-anchor="middle" dominant-baseline="middle">正确：到 1 是 1，到 3 是 2</text>
</svg>
<figcaption>图 2：「堆里最小的不可能再变小」依赖边权非负。负权边 2→1 打破了这个前提</figcaption>
</figure>

教科书版「出堆即定型」得到 `0 2 3 3`，正确答案是 `0 1 3 2`。

**给每条边都加 2，消掉负数行不行？** 不行。路径加的总量等于 2 × 边数，边多的路吃亏。图 2 加完之后，直达 0→1 变成 4，绕道 0→2→1 变成 5，选了错的路。

上面那份允许重复入堆的代码，在这个小例子上**碰巧**能改正，因为 1 会以更小的距离再次入堆。但它失去了「每个点只处理一次」的保证，最坏会退化到指数级，遇到负环则不会停。不要依赖它。

## 四、Bellman-Ford：不挑顺序，多做几轮

最短路径最多经过 V − 1 条边（没有负环时不必重复经过同一个点）。把**所有边**都松弛一遍叫一轮，第 k 轮之后，所有「最多用 k 条边」的最短路都已正确，所以 V − 1 轮足够。

```java
static long[] bellmanFord(int n, int[][] edges, int s) {
    long[] dist = new long[n];
    Arrays.fill(dist, INF);
    dist[s] = 0;
    for (int round = 1; round <= n; round++) {
        boolean changed = false;
        for (int[] e : edges) {
            if (dist[e[0]] == INF) continue;          // 还到不了的点不能往外松弛
            if (dist[e[0]] + e[2] < dist[e[1]]) {
                dist[e[1]] = dist[e[0]] + e[2];
                changed = true;
            }
        }
        if (!changed) return dist;                    // 一轮没变化，提前结束
    }
    return null;                                      // 第 n 轮还在变：能走到负环
}
```

图 2 的边按 1→3、2→1、0→1、0→2 的顺序（故意排得很差）：

| 轮 | dist（0～3） |
| --- | --- |
| 1 | 0 2 3 ∞ |
| 2 | 0 1 3 3 |
| 3 | 0 1 3 2 |
| 4 | 不变，结束 |

再加一条 3→2、权值 0 的边，环 2→1→3→2 的总和是 −1，每绕一圈就更小，不存在最短路。这时第 V 轮仍有更新，返回 `null`。

> [!TIP] 「最多中转 k 次」的题
> 限制边数时，每轮松弛要读**上一轮的副本**，否则同一轮里会连着走好几条边，超出限制。

## 五、Floyd：三重循环求任意两点

`d[i][j]` 表示只允许经过前若干个点中转时，i 到 j 的最短距离。每次多允许一个点 k：要么不经过 k，要么是 i→k→j。这是一个[动态规划](#/paradigm/dp-basics)。

```java
static long[][] floyd(int n, int[][] edges, int[][] next) {
    long[][] d = matrix(n, edges);
    for (int i = 0; i < n; i++)
        for (int j = 0; j < n; j++) next[i][j] = d[i][j] < INF ? j : -1;
    for (int k = 0; k < n; k++) {
        for (int i = 0; i < n; i++) {
            if (d[i][k] == INF) continue;
            for (int j = 0; j < n; j++) {
                if (d[k][j] != INF && d[i][k] + d[k][j] < d[i][j]) {
                    d[i][j] = d[i][k] + d[k][j];
                    next[i][j] = next[i][k];
                }
            }
        }
    }
    return d;
}
```

`next[i][j]` 记录从 i 去 j 的第一步，用来还原路径。V = 400 时约 6400 万次内层运算，通常不到 1 秒；V = 5000 时是 1250 亿次，就不现实了。

跑完后如果某个 `d[i][i] < 0`，说明 i 在某个负环上。

## 深化：k 为什么必须在最外层

<figure class="fig">
<svg viewBox="0 0 760 196" class="dg" role="img" aria-label="图 3：Floyd 的 k 必须在最外层">
<line class="l" x1="76" y1="60" x2="144" y2="60" marker-end="url(#arr)"/>
<text class="tb" x="110" y="48" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="176" y1="60" x2="244" y2="60" marker-end="url(#arr)"/>
<text class="tb" x="210" y="48" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="276" y1="60" x2="344" y2="60" marker-end="url(#arr)"/>
<text class="tb" x="310" y="48" text-anchor="middle" dominant-baseline="middle">1</text>
<circle class="b3" cx="60" cy="60" r="16"/>
<text class="tb" x="60" y="60" text-anchor="middle" dominant-baseline="middle">0</text>
<circle class="b1" cx="160" cy="60" r="16"/>
<text class="tb" x="160" y="60" text-anchor="middle" dominant-baseline="middle">3</text>
<circle class="b1" cx="260" cy="60" r="16"/>
<text class="tb" x="260" y="60" text-anchor="middle" dominant-baseline="middle">2</text>
<circle class="b3" cx="360" cy="60" r="16"/>
<text class="tb" x="360" y="60" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="210" y="104" text-anchor="middle" dominant-baseline="middle">0 到 1 的唯一路径：0→3→2→1，长 3</text>
<text class="tb" x="440" y="34" dominant-baseline="middle">k 在最外层</text>
<text class="tm" x="440" y="58" dominant-baseline="middle">k = 2：d[3][1] = 2</text>
<text class="tm" x="440" y="80" dominant-baseline="middle">k = 3：d[0][1] = d[0][3] + d[3][1] = 3</text>
<text class="tb" x="440" y="120" dominant-baseline="middle">k 在最内层</text>
<text class="t" x="440" y="144" dominant-baseline="middle">算 d[0][1] 时，d[3][1] 还是 ∞</text>
<text class="t" x="440" y="166" dominant-baseline="middle">这一格不会再算第二次，错成 ∞</text>
</svg>
<figcaption>图 3：外层每推进一个 k，整张表就多允许经过一个中转点，后面的 k 才能用上前面的结果</figcaption>
</figure>

放在最内层时，每个 (i, j) 只被计算一次，用到的 `d[i][k]`、`d[k][j]` 可能还没算好。图 3 的错误写法算出 0 到 1 不可达，而正确答案是 3。

正确写法的**不变量**是：第 k 轮结束后，`d[i][j]` 是只允许用 0～k 号点中转的最短距离。证明时需要「第 k 轮用到的 `d[i][k]` 和 `d[k][j]` 已经是只用 0～k−1 中转的最优值」，这就要求**整张表**先完成第 k−1 轮。i 和 j 谁在外面无所谓。

## 六、边权只有 0 和 1

典型题目：网格里走空地不花钱、拆墙花 1，求最少拆几堵。用双端队列代替堆：走 0 边距离不变，放**队首**；走 1 边距离加 1，放**队尾**。队列始终按距离排好序，省掉 log：

```java
static long[] zeroOneBfs(List<List<Edge>> g, int s) {
    long[] dist = new long[g.size()];
    Arrays.fill(dist, INF);
    dist[s] = 0;
    Deque<Integer> dq = new ArrayDeque<>();
    dq.offerFirst(s);
    while (!dq.isEmpty()) {
        int u = dq.pollFirst();
        for (Edge e : g.get(u)) {
            if (dist[u] + e.w >= dist[e.to]) continue;
            dist[e.to] = dist[u] + e.w;
            if (e.w == 0) dq.offerFirst(e.to);
            else dq.offerLast(e.to);
        }
    }
    return dist;
}
```

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 图里有负权仍用 Dijkstra | 结果可能偏大，而且不报错 | 用 Bellman-Ford |
| 不跳过过期的堆元素 | 结果正确，但同一点重复扫描邻居，稠密图上明显变慢 | `if (top[0] > dist[u]) continue` |
| 比较器写成 `(a, b) -> (int) (a[0] - b[0])` | 差值超出 int 时顺序错乱 | `Long.compare` |
| 无向图只加一个方向 | 部分点不可达 | 两个方向都加边 |
| Bellman-Ford 不判断起点是否可达 | INF 加负数变小，把不可达点当成可达 | 先判断 `dist[u] == INF` |
| Floyd 初始化忘记 `d[i][i] = 0`，或重边取了最后一条 | 结果错误 | 对角线置 0，重边取最小 |

## 自测题

> [!QUESTION] Dijkstra 中，一个点出堆（且没过期）后，距离为什么不会再变小？
> 此时它是未确定点里距离最小的。任何其他到它的路径都要先经过另一个未确定点，那个点的距离已经不比它小，再加上非负的边，只会更长或相等。

> [!QUESTION] 10 万个点、50 万条边、边权非负，求一个点到所有点的最短路，用什么？大约多少次操作？
> Dijkstra + 堆。约 (10⁵ + 5×10⁵) × 17 ≈ 1000 万次。Bellman-Ford 最坏是 10⁵ × 5×10⁵ = 5×10¹⁰，不可行。

> [!QUESTION] 怎样在图里找一条「经过的边数最少的最短路」？
> 把比较改成两个关键字：先比距离，再比边数。`dist` 和堆元素都存（距离, 边数），松弛时按这个顺序比较，仍然满足 Dijkstra 的条件。

> [!QUESTION] 求所有点到某一个终点的最短路，要跑 V 次 Dijkstra 吗？
> 不用。把每条边反向，从终点跑一次即可。

> [!QUESTION] Bellman-Ford 返回 `null` 是否说明图里一定有负环？返回结果是否说明一定没有？
> 返回 `null` 说明**从起点能走到**某个负环。返回结果只能说明起点走不到负环，图的其他部分仍可能有。
