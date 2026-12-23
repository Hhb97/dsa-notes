import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class TraversalDemo {

    static List<List<Integer>> build(int n, int[][] edges, boolean directed) {
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) {
            g.get(e[0]).add(e[1]);
            if (!directed) g.get(e[1]).add(e[0]);
        }
        return g;
    }

    static void dfs(List<List<Integer>> g, int u, boolean[] seen, List<Integer> order) {
        seen[u] = true;
        order.add(u);
        for (int v : g.get(u)) {
            if (!seen[v]) dfs(g, v, seen, order);
        }
    }

    static List<String> trace = new ArrayList<>();

    /** 返回起点到每个点的最少边数，不可达为 -1 */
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

    static List<Integer> path(int[] prev, int t) {
        Deque<Integer> p = new ArrayDeque<>();
        for (int v = t; v != -1; v = prev[v]) p.addFirst(v);
        return new ArrayList<>(p);
    }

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

    /** 有向图判环：0 白（未访问）、1 灰（在当前递归路径上）、2 黑（已处理完） */
    static boolean hasCycleDirected(List<List<Integer>> g) {
        int[] color = new int[g.size()];
        for (int i = 0; i < g.size(); i++) {
            if (color[i] == 0 && visit(g, i, color)) return true;
        }
        return false;
    }

    static boolean visit(List<List<Integer>> g, int u, int[] color) {
        color[u] = 1;
        for (int v : g.get(u)) {
            if (color[v] == 1) return true;
            if (color[v] == 0 && visit(g, v, color)) return true;
        }
        color[u] = 2;
        return false;
    }

    /** 反例：只有「访问过 / 没访问过」两种状态，会把菱形误判成环 */
    static boolean hasCycleTwoStateWrong(List<List<Integer>> g, int u, boolean[] seen) {
        seen[u] = true;
        for (int v : g.get(u)) {
            if (seen[v] || hasCycleTwoStateWrong(g, v, seen)) return true;
        }
        return false;
    }

    /** 无向图判环（没有重边）：遇到已访问且不是父节点的邻居 */
    static boolean hasCycleUndirected(List<List<Integer>> g, int u, int parent, boolean[] seen) {
        seen[u] = true;
        for (int v : g.get(u)) {
            if (v == parent) continue;
            if (seen[v] || hasCycleUndirected(g, v, u, seen)) return true;
        }
        return false;
    }

    static final int[][] DIRS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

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

    /** n×n 空网格从左上角 BFS，返回总入队次数；mode: 0 入队时标记，1 出队时标记且跳过重复，2 出队时标记但不跳过 */
    static long enqueues(int n, int mode) {
        boolean[][] seen = new boolean[n][n];
        Queue<int[]> q = new ArrayDeque<>();
        q.offer(new int[]{0, 0});
        if (mode == 0) seen[0][0] = true;
        long pushes = 1;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            if (mode == 1 && seen[c[0]][c[1]]) continue;
            if (mode != 0) seen[c[0]][c[1]] = true;
            for (int[] d : DIRS) {
                int x = c[0] + d[0], y = c[1] + d[1];
                if (x < 0 || x >= n || y < 0 || y >= n || seen[x][y]) continue;
                if (mode == 0) seen[x][y] = true;
                q.offer(new int[]{x, y});
                pushes++;
            }
        }
        return pushes;
    }

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual: " + actual;
    }

    public static void main(String[] args) {
        int[][] edges = {{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 4}, {3, 5}, {4, 5}, {6, 7}};
        List<List<Integer>> g = build(8, edges, false);
        eq(g.toString(), "[[1, 2], [0, 3, 4], [0, 4], [1, 5], [1, 2, 5], [3, 4], [7], [6]]");

        List<Integer> order = new ArrayList<>();
        dfs(g, 0, new boolean[8], order);
        eq(order.toString(), "[0, 1, 3, 5, 4, 2]");

        int[] prev = new int[8];
        int[] dist = bfs(g, 0, prev);
        eq(String.join(" | ", trace), "0 [1, 2] | 1 [2, 3, 4] | 2 [3, 4] | 3 [4, 5] | 4 [5] | 5 []");
        eq(Arrays.toString(dist), "[0, 1, 1, 2, 2, 3, -1, -1]");
        eq(path(prev, 5).toString(), "[0, 1, 3, 5]");
        assert components(g) == 2;

        // 判环
        int[][] diamond = {{0, 1}, {0, 2}, {1, 3}, {2, 3}};
        List<List<Integer>> dag = build(4, diamond, true);
        assert !hasCycleDirected(dag);
        assert hasCycleTwoStateWrong(dag, 0, new boolean[4]);
        assert hasCycleUndirected(build(4, diamond, false), 0, -1, new boolean[4]);
        assert hasCycleDirected(build(4, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 1}}, true));
        assert !hasCycleUndirected(build(3, new int[][]{{0, 1}, {1, 2}}, false), 0, -1, new boolean[3]);

        // 岛屿
        String[] rows = {"11000", "11010", "00100", "00011"};
        char[][] grid = new char[4][];
        for (int i = 0; i < 4; i++) grid[i] = rows[i].toCharArray();
        assert countIslands(grid) == 4;
        assert countIslands(new char[][]{{'0'}}) == 0;

        // 标记时机：10×10 网格
        assert enqueues(10, 0) == 100 && enqueues(10, 1) == 181 && enqueues(10, 2) == 184_755;
        assert enqueues(3, 0) == 9 && enqueues(3, 1) == 13 && enqueues(3, 2) == 19;

        // 存储开销：V = 10 万、E = 50 万的无向图
        long v = 100_000, e = 500_000;
        assert v * v == 10_000_000_000L;                 // boolean 矩阵：约 10 GB
        assert v * 4 + 2 * e * 4 * 2 == 8_400_000;       // 链式前向星 head + next + to：8.4 MB

        // 随机对拍：BFS 距离 vs 反复松弛；连通分量 vs 并查集；判环 vs 边数公式 / 删点法
        Random r = new Random(42);
        for (int t = 0; t < 3000; t++) {
            int n = 1 + r.nextInt(8);
            List<int[]> es = new ArrayList<>(), ds = new ArrayList<>();
            for (int a = 0; a < n; a++)
                for (int b = 0; b < n; b++) {
                    if (a < b && r.nextInt(4) == 0) es.add(new int[]{a, b});
                    if (a != b && r.nextInt(6) == 0) ds.add(new int[]{a, b});
                }
            int[][] ue = es.toArray(new int[0][]);
            List<List<Integer>> ug = build(n, ue, false);
            int[] want = new int[n];
            Arrays.fill(want, 99);
            want[0] = 0;
            int[] uf = new int[n];
            for (int i = 0; i < n; i++) uf[i] = i;
            for (int k = 0; k < n; k++)
                for (int[] x : ue) {
                    want[x[1]] = Math.min(want[x[1]], want[x[0]] + 1);
                    want[x[0]] = Math.min(want[x[0]], want[x[1]] + 1);
                    int m = Math.min(uf[x[0]], uf[x[1]]);
                    uf[x[0]] = uf[x[1]] = m;
                }
            for (int i = 0; i < n; i++) if (want[i] >= 99) want[i] = -1;
            assert Arrays.equals(bfs(ug, 0, new int[n]), want);
            int comp = (int) Arrays.stream(uf).distinct().count();
            assert components(ug) == comp;
            boolean cyc = false;
            boolean[] seen = new boolean[n];
            for (int i = 0; i < n; i++) if (!seen[i] && hasCycleUndirected(ug, i, -1, seen)) { cyc = true; break; }
            assert cyc == (ue.length > n - comp);

            int[][] de = ds.toArray(new int[0][]);
            boolean[] gone = new boolean[n];
            for (int k = 0; k < n; k++)
                for (int u = 0; u < n; u++) {
                    boolean hasIn = false;
                    for (int[] x : de) if (x[1] == u && !gone[x[0]]) hasIn = true;
                    if (!hasIn) gone[u] = true;
                }
            boolean left = false;
            for (boolean x : gone) left |= !x;
            assert hasCycleDirected(build(n, de, true)) == left;
        }
    }
}
