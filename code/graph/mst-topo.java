import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Random;

public class MstTopoDemo {

    // ---------- 最小生成树 ----------

    static class UnionFind {
        final int[] parent;

        UnionFind(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }

        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            parent[ra] = rb;
            return true;
        }
    }

    static List<String> trace = new ArrayList<>();

    /** 边是 {u, v, w}；图不连通时返回 -1 */
    static long kruskal(int n, int[][] edges) {
        int[][] sorted = edges.clone();
        Arrays.sort(sorted, (a, b) -> Integer.compare(a[2], b[2]));
        UnionFind uf = new UnionFind(n);
        long total = 0;
        int picked = 0;
        for (int[] e : sorted) {
            if (picked == n - 1) break;
            boolean ok = uf.union(e[0], e[1]);
            trace.add(e[0] + "-" + e[1] + ":" + e[2] + (ok ? " ok" : " no"));
            if (!ok) continue;
            total += e[2];
            picked++;
        }
        return picked == n - 1 ? total : -1;
    }

    static long prim(int n, int[][] edges) {
        List<List<int[]>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) {
            g.get(e[0]).add(new int[]{e[0], e[1], e[2]});
            g.get(e[1]).add(new int[]{e[1], e[0], e[2]});
        }
        boolean[] in = new boolean[n];
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Integer.compare(a[2], b[2]));
        in[0] = true;
        heap.addAll(g.get(0));
        long total = 0;
        int count = 1;
        while (!heap.isEmpty() && count < n) {
            int[] e = heap.poll();
            if (in[e[1]]) {
                trace.add("skip " + e[0] + "-" + e[1] + ":" + e[2]);
                continue;
            }
            in[e[1]] = true;
            count++;
            total += e[2];
            for (int[] next : g.get(e[1])) if (!in[next[1]]) heap.offer(next);
            trace.add(e[0] + "-" + e[1] + ":" + e[2] + " heap " + weights(heap));
        }
        return count == n ? total : -1;
    }

    static String weights(PriorityQueue<int[]> heap) {
        return Arrays.toString(heap.stream().mapToInt(e -> e[2]).sorted().toArray());
    }

    // ---------- 拓扑排序 ----------

    static List<List<Integer>> build(int n, int[][] edges) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) g.get(e[0]).add(e[1]);
        return g;
    }

    /** 返回的列表长度小于 n，说明有环 */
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
            trace.add(u + " " + Arrays.toString(indeg) + " " + q);
        }
        return order;
    }

    /** 返回 null 表示有环 */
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

    /** 返回 {earliest, latest}：每个任务的最早开始、最晚开始时间；有环时抛异常 */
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

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual:\n" + actual;
    }

    static boolean validOrder(List<Integer> order, int n, int[][] edges) {
        if (order.size() != n) return false;
        int[] pos = new int[n];
        Arrays.fill(pos, -1);
        for (int i = 0; i < n; i++) pos[order.get(i)] = i;
        for (int p : pos) if (p == -1) return false;
        for (int[] e : edges) if (pos[e[0]] >= pos[e[1]]) return false;
        return true;
    }

    /** 枚举所有 n-1 条边的子集，求最小生成树权值 */
    static long bruteMst(int n, int[][] edges) {
        long best = Long.MAX_VALUE;
        for (int mask = 0; mask < 1 << edges.length; mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            UnionFind uf = new UnionFind(n);
            long sum = 0;
            boolean tree = true;
            for (int i = 0; i < edges.length && tree; i++) {
                if ((mask >> i & 1) == 0) continue;
                tree = uf.union(edges[i][0], edges[i][1]);
                sum += edges[i][2];
            }
            if (tree) best = Math.min(best, sum);
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }

    static int shortest(int n, int[][] edges, int s, int t) {
        int[] d = new int[n];
        Arrays.fill(d, 1_000_000);
        d[s] = 0;
        for (int round = 0; round < n; round++)
            for (int[] e : edges) {
                d[e[1]] = Math.min(d[e[1]], d[e[0]] + e[2]);
                d[e[0]] = Math.min(d[e[0]], d[e[1]] + e[2]);
            }
        return d[t];
    }

    public static void main(String[] args) {
        int[][] edges = {{1, 2, 1}, {1, 3, 2}, {0, 2, 3}, {2, 3, 4}, {0, 1, 5}, {4, 5, 6}, {3, 4, 7}, {3, 5, 8}};
        assert kruskal(6, edges) == 19;
        eq(String.join("\n", trace), String.join("\n",
            "1-2:1 ok", "1-3:2 ok", "0-2:3 ok", "2-3:4 no", "0-1:5 no", "4-5:6 ok", "3-4:7 ok"));
        trace.clear();
        assert prim(6, edges) == 19;
        eq(String.join("\n", trace), String.join("\n",
            "0-2:3 heap [1, 4, 5]", "2-1:1 heap [2, 4, 5]", "1-3:2 heap [4, 5, 7, 8]",
            "skip 2-3:4", "skip 0-1:5", "3-4:7 heap [6, 8]", "4-5:6 heap [8]"));
        assert bruteMst(6, edges) == 19;

        // 最小生成树不等于最短路树：0 到 5 在树上走要 19，原图最短路是 14
        int[][] tree = {{1, 2, 1}, {1, 3, 2}, {0, 2, 3}, {4, 5, 6}, {3, 4, 7}};
        assert shortest(6, tree, 0, 5) == 19 && shortest(6, edges, 0, 5) == 14;

        // 拓扑排序
        int[][] deps = {{5, 2}, {5, 0}, {4, 0}, {4, 1}, {2, 3}, {3, 1}};
        List<List<Integer>> g = build(6, deps);
        trace.clear();
        eq(kahn(g).toString(), "[4, 5, 2, 0, 3, 1]");
        eq(String.join("\n", trace), String.join("\n",
            "4 [1, 1, 1, 1, 0, 0] [5]",
            "5 [0, 1, 0, 1, 0, 0] [2, 0]",
            "2 [0, 1, 0, 0, 0, 0] [0, 3]",
            "0 [0, 1, 0, 0, 0, 0] [3]",
            "3 [0, 0, 0, 0, 0, 0] [1]",
            "1 [0, 0, 0, 0, 0, 0] []"));
        eq(topoDfs(g).toString(), "[5, 4, 2, 3, 1, 0]");

        // 加一条 1→2 成环：2→3→1→2
        int[][] cyc = Arrays.copyOf(deps, 7);
        cyc[6] = new int[]{1, 2};
        List<List<Integer>> bad = build(6, cyc);
        eq(kahn(bad).toString(), "[4, 5, 0]");
        assert topoDfs(bad) == null;

        // 关键路径
        int[] cost = {5, 1, 4, 2, 2, 3};
        int[][] sch = schedule(g, cost);
        eq(Arrays.toString(sch[0]), "[3, 9, 3, 7, 0, 0]");
        eq(Arrays.toString(sch[1]), "[5, 9, 3, 7, 3, 0]");

        Random r = new Random(42);
        for (int t = 0; t < 1500; t++) {
            int n = 2 + r.nextInt(5), m = r.nextInt(10);
            int[][] es = new int[m][];
            int[][] ds = new int[m][];
            for (int i = 0; i < m; i++) {
                es[i] = new int[]{r.nextInt(n), r.nextInt(n), r.nextInt(20) - 5};
                int a = r.nextInt(n), b = r.nextInt(n - 1);
                ds[i] = new int[]{a, b >= a ? b + 1 : b};
            }
            long want = bruteMst(n, es);
            assert kruskal(n, es) == want && prim(n, es) == want;
            List<List<Integer>> d = build(n, ds);
            List<Integer> k = kahn(d), f = topoDfs(d);
            assert (k.size() == n) == (f != null);
            if (f == null) continue;
            assert validOrder(k, n, ds) && validOrder(f, n, ds);
            int[] c = r.ints(n, 1, 9).toArray();
            int[] naive = new int[n];              // 反复松弛求最早开始时间
            for (int round = 0; round < n; round++)
                for (int[] e : ds) naive[e[1]] = Math.max(naive[e[1]], naive[e[0]] + c[e[0]]);
            int[][] s = schedule(d, c);
            assert Arrays.equals(s[0], naive);
            for (int i = 0; i < n; i++) assert s[0][i] <= s[1][i];
        }
    }
}
