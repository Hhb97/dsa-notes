import java.util.Arrays;
import java.util.Random;

public class DpAdvancedDemo {

    // ---------- 背包 ----------

    /** f[i][j]：只考虑前 i 件，容量 j 时的最大价值 */
    static int[][] knapsackTable(int[] w, int[] v, int cap) {
        int n = w.length;
        int[][] f = new int[n + 1][cap + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 0; j <= cap; j++) {
                f[i][j] = f[i - 1][j];                                   // 不拿第 i 件
                if (j >= w[i - 1]) f[i][j] = Math.max(f[i][j], f[i - 1][j - w[i - 1]] + v[i - 1]);
            }
        }
        return f;
    }

    static int[] knapsack01(int[] w, int[] v, int cap) {
        int[] f = new int[cap + 1];
        for (int i = 0; i < w.length; i++) {
            for (int j = cap; j >= w[i]; j--) {      // 从大到小：f[j - w] 还是上一行的值
                f[j] = Math.max(f[j], f[j - w[i]] + v[i]);
            }
        }
        return f;
    }

    static int[] knapsackUnbounded(int[] w, int[] v, int cap) {
        int[] f = new int[cap + 1];
        for (int i = 0; i < w.length; i++) {
            for (int j = w[i]; j <= cap; j++) {      // 从小到大：f[j - w] 已经可能含有第 i 种
                f[j] = Math.max(f[j], f[j - w[i]] + v[i]);
            }
        }
        return f;
    }

    // ---------- 计数：组合与排列 ----------

    static int[] countCombinations(int[] coins, int amount) {
        int[] f = new int[amount + 1];
        f[0] = 1;
        for (int c : coins) {                        // 外层硬币
            for (int x = c; x <= amount; x++) f[x] += f[x - c];
        }
        return f;
    }

    static int[] countPermutations(int[] coins, int amount) {
        int[] f = new int[amount + 1];
        f[0] = 1;
        for (int x = 1; x <= amount; x++) {          // 外层金额
            for (int c : coins) if (c <= x) f[x] += f[x - c];
        }
        return f;
    }

    // ---------- 分割等和子集 ----------

    static boolean canPartition(int[] a) {
        int sum = Arrays.stream(a).sum();
        if (sum % 2 != 0) return false;
        int half = sum / 2;
        boolean[] f = new boolean[half + 1];
        f[0] = true;                                 // 什么都不选，和为 0
        for (int v : a) {
            for (int j = half; j >= v; j--) f[j] |= f[j - v];
        }
        return f[half];
    }

    /** 错误：正序遍历，同一个数被用了多次 */
    static boolean canPartitionWrong(int[] a) {
        int sum = Arrays.stream(a).sum();
        if (sum % 2 != 0) return false;
        int half = sum / 2;
        boolean[] f = new boolean[half + 1];
        f[0] = true;
        for (int v : a) {
            for (int j = v; j <= half; j++) f[j] |= f[j - v];
        }
        return f[half];
    }

    // ---------- 区间 DP：合并石子 ----------

    static int[][] stoneTable(int[] a) {
        int n = a.length;
        int[] pre = new int[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
        int[][] f = new int[n][n];                   // f[i][i] = 0：一堆不用合并
        for (int len = 2; len <= n; len++) {         // 按区间长度从短到长
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                f[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++) {        // 最后一次合并：[i..k] 与 [k+1..j]
                    f[i][j] = Math.min(f[i][j], f[i][k] + f[k + 1][j] + pre[j + 1] - pre[i]);
                }
            }
        }
        return f;
    }

    /** 错误思路：每次合并和最小的相邻两堆 */
    static int stoneGreedyWrong(int[] a) {
        java.util.List<Integer> s = new java.util.ArrayList<>();
        for (int x : a) s.add(x);
        int cost = 0;
        while (s.size() > 1) {
            int p = 0;
            for (int i = 1; i + 1 < s.size(); i++) if (s.get(i) + s.get(i + 1) < s.get(p) + s.get(p + 1)) p = i;
            int sum = s.get(p) + s.remove(p + 1);
            s.set(p, sum);
            cost += sum;
        }
        return cost;
    }

    static int stoneNaive(int[] a) {
        if (a.length <= 1) return 0;
        int best = Integer.MAX_VALUE;
        for (int i = 0; i + 1 < a.length; i++) {
            int[] b = new int[a.length - 1];
            for (int k = 0; k < b.length; k++) b[k] = k < i ? a[k] : k == i ? a[i] + a[i + 1] : a[k + 1];
            best = Math.min(best, a[i] + a[i + 1] + stoneNaive(b));
        }
        return best;
    }

    // ---------- 状态压缩：TSP ----------

    static final int INF = 1_000_000_000;

    /** f[mask][i]：从 0 出发、恰好走过 mask 里的城市、当前停在 i 的最短路程 */
    static int[][] tspTable(int[][] d) {
        int n = d.length;
        int[][] f = new int[1 << n][n];
        for (int[] row : f) Arrays.fill(row, INF);
        f[1][0] = 0;
        for (int mask = 1; mask < 1 << n; mask++) {
            for (int i = 0; i < n; i++) {
                if (f[mask][i] == INF) continue;     // 不可达的状态
                for (int j = 0; j < n; j++) {
                    if ((mask >> j & 1) == 1) continue;                  // j 已经走过
                    int next = mask | 1 << j;
                    f[next][j] = Math.min(f[next][j], f[mask][i] + d[i][j]);
                }
            }
        }
        return f;
    }

    static int tsp(int[][] d) {
        int n = d.length, best = INF;
        int[][] f = tspTable(d);
        for (int i = 0; i < n; i++) best = Math.min(best, f[(1 << n) - 1][i] + d[i][0]);
        return best;
    }

    static int tspNaive(int[][] d, int at, int mask, int cost) {
        if (mask == (1 << d.length) - 1) return cost + d[at][0];
        int best = INF;
        for (int j = 0; j < d.length; j++) {
            if ((mask >> j & 1) == 0) best = Math.min(best, tspNaive(d, j, mask | 1 << j, cost + d[at][j]));
        }
        return best;
    }

    // ---------- 状态机：含冷冻期的股票 ----------

    /** 不限次数，卖出后第二天不能买。每行为 {hold, sold, rest} */
    static int[][] stockTable(int[] p) {
        int[][] f = new int[p.length][3];
        f[0][0] = -p[0];
        for (int i = 1; i < p.length; i++) {
            f[i][0] = Math.max(f[i - 1][0], f[i - 1][2] - p[i]);   // 继续持有 / 从「可买」买入
            f[i][1] = f[i - 1][0] + p[i];                          // 今天卖出
            f[i][2] = Math.max(f[i - 1][2], f[i - 1][1]);          // 继续空仓 / 冷冻期结束
        }
        return f;
    }

    static int maxProfit(int[] p) {
        if (p.length == 0) return 0;
        int[] last = stockTable(p)[p.length - 1];
        return Math.max(last[1], last[2]);
    }

    static int stockNaive(int[] p, int day, boolean hold) {
        if (day >= p.length) return 0;
        int best = stockNaive(p, day + 1, hold);
        if (hold) best = Math.max(best, p[day] + stockNaive(p, day + 2, false));
        else best = Math.max(best, -p[day] + stockNaive(p, day + 1, true));
        return best;
    }

    public static void main(String[] args) {
        int[] w = {1, 3, 4, 5}, v = {1, 4, 5, 7};
        int[][] t = knapsackTable(w, v, 7);
        assert Arrays.toString(t[1]).equals("[0, 1, 1, 1, 1, 1, 1, 1]");
        assert Arrays.toString(t[2]).equals("[0, 1, 1, 4, 5, 5, 5, 5]");
        assert Arrays.toString(t[3]).equals("[0, 1, 1, 4, 5, 6, 6, 9]");
        assert Arrays.toString(t[4]).equals("[0, 1, 1, 4, 5, 7, 8, 9]");
        assert knapsack01(w, v, 7)[7] == 9;

        // 方向写反：一件重 2、价值 3 的物品被拿了三次
        assert Arrays.toString(knapsack01(new int[]{2}, new int[]{3}, 6)).equals("[0, 0, 3, 3, 3, 3, 3]");
        assert Arrays.toString(knapsackUnbounded(new int[]{2}, new int[]{3}, 6)).equals("[0, 0, 3, 3, 6, 6, 9]");

        // 计数
        assert Arrays.toString(countCombinations(new int[]{1, 2}, 4)).equals("[1, 1, 2, 2, 3]");
        assert Arrays.toString(countPermutations(new int[]{1, 2}, 4)).equals("[1, 1, 2, 3, 5]");
        assert countCombinations(new int[]{1, 2, 5}, 5)[5] == 4 && countPermutations(new int[]{1, 2, 5}, 5)[5] == 9;

        // 等和子集
        assert canPartition(new int[]{1, 5, 11, 5}) && !canPartition(new int[]{1, 2, 3, 5});
        assert !canPartition(new int[]{1, 5}) && canPartitionWrong(new int[]{1, 5});

        // 石子
        int[][] s = stoneTable(new int[]{4, 1, 3, 2});
        assert s[0][1] == 5 && s[1][2] == 4 && s[2][3] == 5;
        assert s[0][2] == 12 && s[1][3] == 10 && s[0][3] == 20;
        int[] tie = {6, 4, 4, 6};
        assert stoneTable(tie)[0][3] == 40 && stoneGreedyWrong(tie) == 42;
        assert stoneTable(new int[]{5})[0][0] == 0;

        // TSP
        int[][] d = {{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}};
        int[][] f = tspTable(d);
        assert f[0b0011][1] == 10 && f[0b0101][2] == 15 && f[0b1001][3] == 20;
        assert f[0b0111][1] == 50 && f[0b0111][2] == 45;
        assert f[0b1011][1] == 45 && f[0b1011][3] == 35;
        assert f[0b1101][2] == 50 && f[0b1101][3] == 45;
        assert f[0b1111][1] == 70 && f[0b1111][2] == 65 && f[0b1111][3] == 75;
        assert tsp(d) == 80;

        // 股票
        int[] p = {1, 2, 3, 0, 2};
        assert Arrays.deepToString(stockTable(p)).equals(
                "[[-1, 0, 0], [-1, 1, 0], [-1, 2, 1], [1, -1, 2], [1, 3, 2]]");
        assert maxProfit(p) == 3 && maxProfit(new int[0]) == 0 && maxProfit(new int[]{5, 4, 3}) == 0;

        Random r = new Random(42);
        for (int c = 0; c < 2000; c++) {
            int n = r.nextInt(7) + 1, cap = r.nextInt(16);
            int[] a = r.ints(n, 1, 9).toArray(), b = r.ints(n, 1, 12).toArray();
            int best = 0;
            boolean half = false;
            int sum = Arrays.stream(a).sum();
            for (int mask = 0; mask < 1 << n; mask++) {
                int ww = 0, vv = 0;
                for (int i = 0; i < n; i++) {
                    if ((mask >> i & 1) == 1) {
                        ww += a[i];
                        vv += b[i];
                    }
                }
                if (ww <= cap) best = Math.max(best, vv);
                if (ww * 2 == sum) half = true;
            }
            assert knapsack01(a, b, cap)[cap] == best && knapsackTable(a, b, cap)[n][cap] == best;
            assert canPartition(a) == half;
            assert knapsackUnbounded(a, b, cap)[cap] == unboundedNaive(a, b, 0, cap);
            assert stoneTable(a)[0][n - 1] == stoneNaive(a);
            int[] distinct = Arrays.stream(a).distinct().limit(3).toArray();
            assert countCombinations(distinct, cap)[cap] == ways(distinct, 0, cap, true);
            assert countPermutations(distinct, cap)[cap] == ways(distinct, 0, cap, false);
            int[] price = r.ints(n + 1, 0, 9).toArray();
            assert maxProfit(price) == stockNaive(price, 0, false);
            if (c < 300) {
                int m = r.nextInt(6) + 1;
                int[][] g = new int[m][m];
                for (int i = 0; i < m; i++) for (int j = 0; j < m; j++) if (i != j) g[i][j] = r.nextInt(50) + 1;
                assert tsp(g) == tspNaive(g, 0, 1, 0);
            }
        }
    }

    static int unboundedNaive(int[] w, int[] v, int i, int cap) {
        if (i == w.length) return 0;
        int best = 0;
        for (int k = 0; k * w[i] <= cap; k++) best = Math.max(best, k * v[i] + unboundedNaive(w, v, i + 1, cap - k * w[i]));
        return best;
    }

    static int ways(int[] coins, int start, int rest, boolean ordered) {
        if (rest == 0) return 1;
        int total = 0;
        for (int i = ordered ? start : 0; i < coins.length; i++) {
            if (coins[i] <= rest) total += ways(coins, i, rest - coins[i], ordered);
        }
        return total;
    }
}
