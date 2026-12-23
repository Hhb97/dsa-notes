import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class ShortestPathDemo {

    static final long INF = Long.MAX_VALUE / 4;     // 除以 4：两个 INF 相加也不会溢出

    record Edge(int from, int to, int w) {}

    static List<List<Edge>> build(int n, int[][] edges) {
        List<List<Edge>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) g.get(e[0]).add(new Edge(e[0], e[1], e[2]));
        return g;
    }

    static List<String> trace = new ArrayList<>();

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
            if (top[0] > dist[u]) {
                trace.add("skip (" + top[0] + "," + u + ")");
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
            trace.add(u + " " + show(dist) + " " + showHeap(heap));
        }
        return dist;
    }

    /** 教科书版：出堆即定型，之后不再更新。用来演示负权边下的错误 */
    static long[] dijkstraSettled(List<List<Edge>> g, int s) {
        int n = g.size();
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[s] = 0;
        boolean[] done = new boolean[n];
        for (int round = 0; round < n; round++) {
            int u = -1;
            for (int v = 0; v < n; v++)
                if (!done[v] && dist[v] < INF && (u == -1 || dist[v] < dist[u])) u = v;
            if (u == -1) break;
            done[u] = true;
            for (Edge e : g.get(u))
                if (!done[e.to]) dist[e.to] = Math.min(dist[e.to], dist[u] + e.w);
        }
        return dist;
    }

    /** 返回 null 表示从 s 能走到负环 */
    static long[] bellmanFord(int n, int[][] edges, int s) {
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[s] = 0;
        for (int round = 1; round <= n; round++) {
            boolean changed = false;
            for (int[] e : edges) {
                if (dist[e[0]] == INF) continue;
                if (dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                    changed = true;
                }
            }
            trace.add(round + " " + show(dist));
            if (!changed) return dist;
        }
        return null;
    }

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

    /** 反例：k 放在最内层 */
    static long[][] floydWrong(int n, int[][] edges) {
        long[][] d = matrix(n, edges);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                for (int k = 0; k < n; k++)
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        return d;
    }

    static long[][] matrix(int n, int[][] edges) {
        long[][] d = new long[n][n];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : edges) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        return d;
    }

    /** 边权只有 0 和 1：0 边放队首，1 边放队尾 */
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

    static List<Integer> path(int[] prev, int s, int t) {
        List<Integer> p = new ArrayList<>();
        for (int v = t; v != -1; v = prev[v]) p.add(v);
        Collections.reverse(p);
        return p.get(0) == s ? p : List.of();
    }

    static String show(long[] d) {
        StringBuilder sb = new StringBuilder();
        for (long x : d) sb.append(sb.length() == 0 ? "" : " ").append(x >= INF / 2 ? "∞" : "" + x);
        return sb.toString();
    }

    static String showHeap(PriorityQueue<long[]> heap) {
        List<long[]> list = new ArrayList<>(heap);
        list.sort((a, b) -> Long.compare(a[0], b[0]));
        StringBuilder sb = new StringBuilder("{");
        for (long[] x : list) sb.append("(").append(x[0]).append(",").append(x[1]).append(")");
        return sb.append("}").toString();
    }

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual:\n" + actual;
    }

    public static void main(String[] args) {
        int[][] edges = {{0, 1, 4}, {0, 2, 1}, {2, 1, 2}, {1, 3, 1}, {2, 3, 5}, {3, 4, 3}, {2, 4, 8}};
        int[] prev = new int[5];
        long[] dist = dijkstra(build(5, edges), 0, prev);
        eq(String.join("\n", trace), String.join("\n",
            "0 0 4 1 ∞ ∞ {(1,2)(4,1)}",
            "2 0 3 1 6 9 {(3,1)(4,1)(6,3)(9,4)}",
            "1 0 3 1 4 9 {(4,1)(4,3)(6,3)(9,4)}",
            "skip (4,1)",
            "3 0 3 1 4 7 {(6,3)(7,4)(9,4)}",
            "skip (6,3)",
            "4 0 3 1 4 7 {(9,4)}",
            "skip (9,4)"));
        eq(Arrays.toString(prev), "[-1, 2, 0, 1, 3]");
        eq(path(prev, 0, 4).toString(), "[0, 2, 1, 3, 4]");

        // 负权边：0→1 = 2，0→2 = 3，2→1 = -2，1→3 = 1
        int[][] neg = {{1, 3, 1}, {2, 1, -2}, {0, 1, 2}, {0, 2, 3}};
        eq(show(dijkstraSettled(build(4, neg), 0)), "0 2 3 3");
        trace.clear();
        eq(show(bellmanFord(4, neg, 0)), "0 1 3 2");
        eq(String.join("\n", trace), "1 0 2 3 ∞\n2 0 1 3 3\n3 0 1 3 2\n4 0 1 3 2");
        // 每条边都加 2 再跑：0→1 直达变成 4，0→2→1 变成 5，选错路
        int[][] shifted = {{1, 3, 3}, {2, 1, 0}, {0, 1, 4}, {0, 2, 5}};
        eq(show(dijkstra(build(4, shifted), 0, prev = new int[4])), "0 4 5 7");
        assert prev[1] == 0;
        // 允许重复入堆的写法在这个小例子上碰巧能改正
        eq(show(dijkstra(build(4, neg), 0, new int[4])), "0 1 3 2");

        // 负环：再加一条 3→2 = 0，环 2→1→3→2 总权 -1
        int[][] cyc = Arrays.copyOf(neg, 5);
        cyc[4] = new int[]{3, 2, 0};
        assert bellmanFord(4, cyc, 0) == null;

        // Floyd：k 的位置
        int[][] chain = {{0, 3, 1}, {3, 2, 1}, {2, 1, 1}};
        int[][] next = new int[4][4];
        assert floyd(4, chain, next)[0][1] == 3;
        assert floydWrong(4, chain)[0][1] >= INF;
        // 正确写法：k = 2 时先得到 3→2→1 = 2，k = 3 时才拼出 0→3→2→1 = 3
        long[][] step = matrix(4, chain);
        StringBuilder log = new StringBuilder();
        for (int k = 0; k < 4; k++)
            for (int i = 0; i < 4; i++)
                for (int j = 0; j < 4; j++)
                    if (step[i][k] + step[k][j] < step[i][j]) {
                        step[i][j] = step[i][k] + step[k][j];
                        log.append("k=" + k + " d[" + i + "][" + j + "]=" + step[i][j] + "; ");
                    }
        eq(log.toString(), "k=2 d[3][1]=2; k=3 d[0][1]=3; k=3 d[0][2]=2; ");
        assert next[0][1] == 3 && next[3][1] == 2 && next[2][1] == 1;

        // 朴素比较：稀疏图堆优化 vs 稠密图数组
        Random r = new Random(42);
        for (int t = 0; t < 4000; t++) {
            int n = 2 + r.nextInt(6);
            int m = r.nextInt(n * 3);
            boolean negative = t % 2 == 0;
            int[][] es = new int[m][];
            int[][] zo = new int[m][];
            for (int i = 0; i < m; i++) {
                int a = r.nextInt(n), b = r.nextInt(n);
                es[i] = new int[]{a, b, negative ? r.nextInt(12) - 2 : r.nextInt(10)};
                zo[i] = new int[]{a, b, r.nextInt(2)};
            }
            trace.clear();
            int[][] nx = new int[n][n];
            long[][] fw = floyd(n, es, nx);
            boolean reachNeg = false;
            for (int k = 0; k < n; k++) if (fw[0][k] != INF && fw[k][k] < 0) reachNeg = true;
            long[] bf = bellmanFord(n, es, 0);
            assert (bf == null) == reachNeg;
            if (bf != null && !anyNegCycle(fw)) {
                assert Arrays.equals(bf, fw[0]);
                checkNext(fw, nx, matrix(n, es));
            }
            if (!negative) {
                int[] pv = new int[n];
                long[] dj = dijkstra(build(n, es), 0, pv);
                assert Arrays.equals(dj, bf) && Arrays.equals(dijkstraSettled(build(n, es), 0), dj);
                for (int v = 1; v < n; v++) {
                    List<Integer> p = path(pv, 0, v);
                    assert p.isEmpty() == (dj[v] == INF);
                    long sum = 0;
                    long[][] mat = matrix(n, es);
                    for (int i = 1; i < p.size(); i++) sum += mat[p.get(i - 1)][p.get(i)];
                    assert p.isEmpty() || sum == dj[v];
                }
            }
            assert Arrays.equals(zeroOneBfs(build(n, zo), 0), dijkstra(build(n, zo), 0, new int[n]));
        }
    }

    /** 沿 next 走一遍，路径权值必须等于 d */
    static void checkNext(long[][] d, int[][] next, long[][] w) {
        int n = d.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (d[i][j] == INF || i == j) continue;
                long sum = 0;
                int u = i, steps = 0;
                while (u != j && steps++ <= n) {
                    sum += w[u][next[u][j]];
                    u = next[u][j];
                }
                assert u == j && sum == d[i][j];
            }
    }

    static boolean anyNegCycle(long[][] d) {
        for (int i = 0; i < d.length; i++) if (d[i][i] < 0) return true;
        return false;
    }
}
