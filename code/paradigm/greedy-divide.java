import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class GreedyDivideDemo {

    // ---------- 硬币：贪心反例 ----------

    /** 每次拿不超过剩余金额的最大面值；凑不出返回 -1 */
    static int coinGreedy(int[] asc, int amount) {
        int count = 0;
        for (int i = asc.length - 1; i >= 0; i--) {
            count += amount / asc[i];
            amount %= asc[i];
        }
        return amount == 0 ? count : -1;
    }

    static int coinDp(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for (int x = 1; x <= amount; x++) {
            for (int c : coins) {
                if (c <= x) dp[x] = Math.min(dp[x], dp[x - c] + 1);
            }
        }
        return dp[amount] > amount ? -1 : dp[amount];
    }

    // ---------- 区间 ----------

    /** 最多选几个互不重叠的区间；端点相接不算重叠 */
    static int maxNonOverlap(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[1]));   // 按右端点升序
        int count = 0, end = Integer.MIN_VALUE;
        for (int[] x : a) {
            if (x[0] >= end) {
                count++;
                end = x[1];
            }
        }
        return count;
    }

    /** 错误示范：换成别的排序规则，再做同样的「不冲突就选」 */
    static int pickByWrong(int[][] iv, Comparator<int[]> order) {
        int[][] a = iv.clone();
        Arrays.sort(a, order);
        List<int[]> chosen = new ArrayList<>();
        for (int[] x : a) {
            if (chosen.stream().allMatch(y -> x[1] <= y[0] || y[1] <= x[0])) chosen.add(x);
        }
        return chosen.size();
    }

    /** 合并重叠区间；端点相接也合并 */
    static int[][] merge(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[0]));   // 按左端点升序
        List<int[]> out = new ArrayList<>();
        for (int[] x : a) {
            int[] last = out.isEmpty() ? null : out.get(out.size() - 1);
            if (last == null || last[1] < x[0]) out.add(x.clone());
            else last[1] = Math.max(last[1], x[1]);           // 不能直接写成 x[1]
        }
        return out.toArray(new int[0][]);
    }

    /** 最少几支箭射爆所有气球；区间是闭的，射在端点也算 */
    static int minArrows(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[1]));
        int arrows = 0;
        long pos = Long.MIN_VALUE;
        for (int[] x : a) {
            if (x[0] > pos) {
                arrows++;
                pos = x[1];
            }
        }
        return arrows;
    }

    /** 最少会议室：堆里是各会议室的结束时间 */
    static int minRooms(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] x : a) {
            if (!ends.isEmpty() && ends.peek() <= x[0]) ends.poll();   // 最早空出来的那间可以复用
            ends.add(x[1]);
        }
        return ends.size();
    }

    // ---------- 跳跃游戏 ----------

    static boolean canJump(int[] a) {
        int far = 0;
        for (int i = 0; i < a.length; i++) {
            if (i > far) return false;            // 走不到 i
            far = Math.max(far, i + a[i]);
        }
        return true;
    }

    /** 到达最后一个下标的最少步数，假设一定能到 */
    static int minJumps(int[] a) {
        int steps = 0, end = 0, far = 0;
        for (int i = 0; i < a.length - 1; i++) {
            far = Math.max(far, i + a[i]);
            if (i == end) {                       // 当前这一步能覆盖的范围用完了
                steps++;
                end = far;
            }
        }
        return steps;
    }

    // ---------- 分治 ----------

    static int mults;

    static long powMod(long x, long n, long mod) {
        long result = 1 % mod;
        x %= mod;
        while (n > 0) {
            if ((n & 1) == 1) {
                result = result * x % mod;
                mults++;
            }
            x = x * x % mod;
            mults++;
            n >>= 1;
        }
        return result;
    }

    static double pow(double x, int n) {
        long m = Math.abs((long) n);              // 先转 long：-2^31 取反会溢出
        double result = 1;
        while (m > 0) {
            if ((m & 1) == 1) result *= x;
            x *= x;
            m >>= 1;
        }
        return n >= 0 ? result : 1 / result;
    }

    /** 分治：区间 [lo, hi] 的最大子数组和（至少取一个元素） */
    static int maxSubDivide(int[] a, int lo, int hi) {
        if (lo == hi) return a[lo];
        int mid = lo + (hi - lo) / 2;
        int left = maxSubDivide(a, lo, mid);
        int right = maxSubDivide(a, mid + 1, hi);
        return Math.max(crossing(a, lo, mid, hi), Math.max(left, right));
    }

    /** 必须同时包含 a[mid] 和 a[mid + 1] 的最大和 */
    static int crossing(int[] a, int lo, int mid, int hi) {
        int sum = 0, bestL = Integer.MIN_VALUE, bestR = Integer.MIN_VALUE;
        for (int i = mid; i >= lo; i--) bestL = Math.max(bestL, sum += a[i]);
        sum = 0;
        for (int i = mid + 1; i <= hi; i++) bestR = Math.max(bestR, sum += a[i]);
        return bestL + bestR;
    }

    static int kadane(int[] a) {
        int cur = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = Math.max(cur + a[i], a[i]);     // 以 i 结尾：接上前面，或从 i 重新开始
            best = Math.max(best, cur);
        }
        return best;
    }

    /** 错误：best 初值取 0，全负数时返回 0 */
    static int kadaneWrong(int[] a) {
        int cur = 0, best = 0;
        for (int v : a) {
            cur = Math.max(cur + v, 0);
            best = Math.max(best, cur);
        }
        return best;
    }

    public static void main(String[] args) {
        // 硬币
        int[] c = {1, 3, 4};
        assert coinGreedy(c, 6) == 3 && coinDp(c, 6) == 2;
        for (int x = 0; x < 6; x++) assert coinGreedy(c, x) == coinDp(c, x);   // 6 是最小反例
        int[] rmb = {1, 5, 10, 20, 50, 100};
        for (int x = 0; x <= 1000; x++) assert coinGreedy(rmb, x) == coinDp(rmb, x);
        assert coinGreedy(new int[]{3, 4}, 6) == -1 && coinDp(new int[]{3, 4}, 6) == 2;

        // 区间调度
        int[][] iv = {{1, 4}, {3, 5}, {0, 6}, {5, 7}, {3, 9}, {6, 10}, {8, 11}};
        assert maxNonOverlap(iv) == 3;
        assert minRooms(iv) == 4;
        int[][] early = {{0, 10}, {1, 2}, {3, 4}};
        assert pickByWrong(early, Comparator.comparingInt(x -> x[0])) == 1 && maxNonOverlap(early) == 2;
        int[][] shortest = {{1, 5}, {4, 7}, {6, 10}};
        assert pickByWrong(shortest, Comparator.comparingInt(x -> x[1] - x[0])) == 1 && maxNonOverlap(shortest) == 2;

        assert Arrays.deepToString(merge(new int[][]{{8, 10}, {1, 6}, {2, 4}, {15, 18}, {10, 12}}))
                .equals("[[1, 6], [8, 12], [15, 18]]");
        assert merge(new int[0][]).length == 0;
        int[][] touch = {{1, 2}, {2, 3}, {3, 4}};
        assert minArrows(touch) == 2 && maxNonOverlap(touch) == 3 && minRooms(touch) == 1;
        assert minArrows(new int[][]{{Integer.MIN_VALUE, Integer.MIN_VALUE}, {5, 5}}) == 2;

        // 比较器用减法会溢出
        Comparator<int[]> sub = (x, y) -> x[1] - y[1];
        assert sub.compare(new int[]{0, -2_000_000_000}, new int[]{0, 2_000_000_000}) > 0;

        // 跳跃
        assert canJump(new int[]{2, 3, 1, 1, 4}) && !canJump(new int[]{3, 2, 1, 0, 4});
        assert minJumps(new int[]{2, 3, 1, 1, 4}) == 2 && minJumps(new int[]{0}) == 0;
        // 「每次跳最远」不是贪心依据：从 0 跳 3 格到值为 1 的位置
        assert minJumps(new int[]{3, 4, 1, 1, 1, 9}) == 2;

        // 快速幂
        mults = 0;
        assert powMod(3, 13, 1_000_000_007) == 1_594_323 && mults == 7;
        mults = 0;
        powMod(3, 1_000_000_000, 1_000_000_007);
        assert mults == 43 : mults;
        assert pow(2, Integer.MIN_VALUE) == 0.0 && pow(1, Integer.MIN_VALUE) == 1.0 && pow(2, -2) == 0.25;
        assert Math.abs(Integer.MIN_VALUE) == Integer.MIN_VALUE;

        // 最大子数组
        int[] a = {-2, 1, -3, 4, -1, 2, 1, -5};
        assert maxSubDivide(a, 0, 3) == 4 && maxSubDivide(a, 4, 7) == 3 && crossing(a, 0, 3, 7) == 6;
        assert maxSubDivide(a, 0, 7) == 6 && kadane(a) == 6;
        assert maxSubDivide(a, 0, 1) == 1 && maxSubDivide(a, 2, 3) == 4 && crossing(a, 0, 1, 3) == 2;
        assert maxSubDivide(a, 4, 5) == 2 && maxSubDivide(a, 6, 7) == 1 && crossing(a, 4, 5, 7) == 3;
        assert crossing(a, 0, 0, 1) == -1 && crossing(a, 2, 2, 3) == 1;
        assert crossing(a, 4, 4, 5) == 1 && crossing(a, 6, 6, 7) == -4;
        assert kadane(new int[]{-3, -1, -2}) == -1 && kadaneWrong(new int[]{-3, -1, -2}) == 0;

        // 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 5000; t++) {
            int n = r.nextInt(8) + 1;
            int[][] v = new int[n][];
            for (int i = 0; i < n; i++) {
                int s = r.nextInt(12);
                v[i] = new int[]{s, s + 1 + r.nextInt(6)};
            }
            int best = 0;
            for (int mask = 0; mask < 1 << n; mask++) {
                boolean ok = true;
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        if ((mask >> i & mask >> j & 1) == 1 && v[i][0] < v[j][1] && v[j][0] < v[i][1]) ok = false;
                    }
                }
                if (ok) best = Math.max(best, Integer.bitCount(mask));
            }
            assert maxNonOverlap(v) == best;

            int peak = 0;                                  // 会议室数 = 同一时刻的最大重叠数
            boolean[] covered = new boolean[20];
            for (int x = 0; x < 20; x++) {
                int k = 0;
                for (int[] y : v) if (y[0] <= x && x < y[1]) k++;
                peak = Math.max(peak, k);
                covered[x] = k > 0;
            }
            assert minRooms(v) == peak;
            boolean[] merged = new boolean[20];
            int[][] m = merge(v);
            for (int i = 0; i < m.length; i++) {
                assert i == 0 || m[i - 1][1] < m[i][0];
                for (int x = m[i][0]; x < m[i][1]; x++) merged[x] = true;
            }
            assert Arrays.equals(covered, merged);
            // 箭：枚举射击点集合
            int need = n;
            for (int mask = 0; mask < 1 << n; mask++) {    // 只需考虑射在某个右端点
                boolean all = true;
                for (int[] y : v) {
                    boolean hit = false;
                    for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1 && y[0] <= v[i][1] && v[i][1] <= y[1]) hit = true;
                    all &= hit;
                }
                if (all) need = Math.min(need, Integer.bitCount(mask));
            }
            assert minArrows(v) == need;

            int[] b = r.ints(n, 0, 4).toArray();
            int[] dist = new int[n];
            Arrays.fill(dist, 99);
            dist[0] = 0;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j <= Math.min(n - 1, i + b[i]); j++) dist[j] = Math.min(dist[j], dist[i] + 1);
            }
            assert canJump(b) == (dist[n - 1] < 99);
            if (canJump(b)) assert minJumps(b) == dist[n - 1];

            int[] d = r.ints(n, -9, 10).toArray();
            int naive = Integer.MIN_VALUE;
            for (int i = 0; i < n; i++) {
                for (int j = i, sum = 0; j < n; j++) naive = Math.max(naive, sum += d[j]);
            }
            assert kadane(d) == naive && maxSubDivide(d, 0, n - 1) == naive;
            int e = r.nextInt(40);
            assert Math.abs(pow(1.5, e) / Math.pow(1.5, e) - 1) < 1e-12;
        }
    }
}
