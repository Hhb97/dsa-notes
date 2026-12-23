import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class DpBasicsDemo {

    static long calls;

    // ---------- 爬楼梯 ----------

    static long climbNaive(int n) {
        calls++;
        if (n <= 1) return 1;
        return climbNaive(n - 1) + climbNaive(n - 2);
    }

    static long climbMemo(int n, long[] memo) {
        calls++;
        if (n <= 1) return 1;
        if (memo[n] != 0) return memo[n];
        return memo[n] = climbMemo(n - 1, memo) + climbMemo(n - 2, memo);
    }

    static long climb(int n) {
        long prev = 1, cur = 1;                 // f(0), f(1)
        for (int i = 2; i <= n; i++) {
            long next = prev + cur;
            prev = cur;
            cur = next;
        }
        return cur;
    }

    // ---------- 打家劫舍 ----------

    static int rob(int[] a) {
        int skip = 0, best = 0;                 // f(i-2), f(i-1)
        for (int v : a) {
            int now = Math.max(best, skip + v); // 不偷 / 偷
            skip = best;
            best = now;
        }
        return best;
    }

    // ---------- 零钱兑换 ----------

    static int[] coinTable(int[] coins, int amount) {
        int inf = amount + 1;                   // 最多用 amount 枚，inf 不可能是真答案
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, inf);
        dp[0] = 0;
        for (int x = 1; x <= amount; x++) {
            for (int c : coins) {
                if (c <= x) dp[x] = Math.min(dp[x], dp[x - c] + 1);
            }
        }
        return dp;
    }

    static int coinChange(int[] coins, int amount) {
        int best = coinTable(coins, amount)[amount];
        return best > amount ? -1 : best;
    }

    /** 错误：用 MAX_VALUE 表示凑不出，+1 后溢出成负数 */
    static int coinChangeWrong(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int x = 1; x <= amount; x++) {
            for (int c : coins) {
                if (c <= x) dp[x] = Math.min(dp[x], dp[x - c] + 1);
            }
        }
        return dp[amount];
    }

    /** 还原用了哪些硬币 */
    static List<Integer> coinPlan(int[] coins, int amount) {
        int[] dp = coinTable(coins, amount);
        List<Integer> plan = new ArrayList<>();
        if (dp[amount] > amount) return plan;
        for (int x = amount; x > 0; ) {
            for (int c : coins) {
                if (c <= x && dp[x - c] + 1 == dp[x]) {   // 这一步就是从 x - c 来的
                    plan.add(c);
                    x -= c;
                    break;
                }
            }
        }
        return plan;
    }

    // ---------- 最长递增子序列 ----------

    static int[] lisTable(int[] a) {
        int[] f = new int[a.length];            // f[i]：以 a[i] 结尾的 LIS 长度
        for (int i = 0; i < a.length; i++) {
            f[i] = 1;
            for (int j = 0; j < i; j++) {
                if (a[j] < a[i]) f[i] = Math.max(f[i], f[j] + 1);
            }
        }
        return f;
    }

    static int lis(int[] a) {
        int[] tails = new int[a.length];        // tails[k]：长度 k+1 的递增子序列，末尾最小是多少
        int size = 0;
        for (int v : a) {
            int lo = 0, hi = size;
            while (lo < hi) {                   // 第一个 >= v 的位置
                int mid = lo + (hi - lo) / 2;
                if (tails[mid] >= v) hi = mid;
                else lo = mid + 1;
            }
            tails[lo] = v;
            if (lo == size) size++;
        }
        return size;
    }

    /** O(n log n) 并还原一条 LIS */
    static int[] lisPath(int[] a) {
        int n = a.length, size = 0;
        int[] tailIdx = new int[n], prev = new int[n];
        for (int i = 0; i < n; i++) {
            int lo = 0, hi = size;
            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                if (a[tailIdx[mid]] >= a[i]) hi = mid;
                else lo = mid + 1;
            }
            prev[i] = lo == 0 ? -1 : tailIdx[lo - 1];     // i 接在谁后面，当场记下来
            tailIdx[lo] = i;
            if (lo == size) size++;
        }
        int[] path = new int[size];
        for (int k = size - 1, i = size == 0 ? -1 : tailIdx[size - 1]; k >= 0; k--, i = prev[i]) path[k] = a[i];
        return path;
    }

    // ---------- LCS ----------

    static int[][] lcsTable(String s, String t) {
        int m = s.length(), n = t.length();
        int[][] f = new int[m + 1][n + 1];      // 第 0 行、第 0 列对应空串，默认 0
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) f[i][j] = f[i - 1][j - 1] + 1;
                else f[i][j] = Math.max(f[i - 1][j], f[i][j - 1]);
            }
        }
        return f;
    }

    static String lcs(String s, String t) {
        int[][] f = lcsTable(s, t);
        StringBuilder sb = new StringBuilder();
        int i = s.length(), j = t.length();
        while (i > 0 && j > 0) {
            if (s.charAt(i - 1) == t.charAt(j - 1)) {     // 斜着走，收下这个字符
                sb.append(s.charAt(i - 1));
                i--;
                j--;
            } else if (f[i - 1][j] >= f[i][j - 1]) i--;
            else j--;
        }
        return sb.reverse().toString();
    }

    // ---------- 编辑距离 ----------

    static int[][] editTable(String s, String t) {
        int m = s.length(), n = t.length();
        int[][] f = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) f[i][0] = i;         // 删光 s 的前 i 个
        for (int j = 0; j <= n; j++) f[0][j] = j;         // 插入 t 的前 j 个
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) f[i][j] = f[i - 1][j - 1];
                else f[i][j] = 1 + Math.min(f[i - 1][j - 1], Math.min(f[i - 1][j], f[i][j - 1]));
            }
        }
        return f;
    }

    /** 一维滚动：corner 保存左上角 */
    static int editDistance(String s, String t) {
        int n = t.length();
        int[] f = new int[n + 1];
        for (int j = 0; j <= n; j++) f[j] = j;
        for (int i = 1; i <= s.length(); i++) {
            int corner = f[0];                            // f[i-1][0]
            f[0] = i;
            for (int j = 1; j <= n; j++) {
                int up = f[j];                            // 覆盖之前是 f[i-1][j]
                if (s.charAt(i - 1) == t.charAt(j - 1)) f[j] = corner;
                else f[j] = 1 + Math.min(corner, Math.min(up, f[j - 1]));
                corner = up;                              // 对下一列来说，它就是左上角
            }
        }
        return f[n];
    }

    /** 错误：没保存左上角，把已经更新过的 f[j-1] 当成 f[i-1][j-1] */
    static int editDistanceWrong(String s, String t) {
        int n = t.length();
        int[] f = new int[n + 1];
        for (int j = 0; j <= n; j++) f[j] = j;
        for (int i = 1; i <= s.length(); i++) {
            f[0] = i;
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) f[j] = f[j - 1];
                else f[j] = 1 + Math.min(f[j - 1], f[j]);
            }
        }
        return f[n];
    }

    static List<String> editPlan(String s, String t) {
        int[][] f = editTable(s, t);
        List<String> ops = new ArrayList<>();
        int i = s.length(), j = t.length();
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && s.charAt(i - 1) == t.charAt(j - 1)) {
                i--;
                j--;
            } else if (i > 0 && j > 0 && f[i][j] == f[i - 1][j - 1] + 1) {
                ops.add("第 " + i + " 位 " + s.charAt(i - 1) + " 改成 " + t.charAt(j - 1));
                i--;
                j--;
            } else if (i > 0 && f[i][j] == f[i - 1][j] + 1) {
                ops.add("删掉第 " + i + " 位 " + s.charAt(i - 1));
                i--;
            } else {
                ops.add("在第 " + i + " 位后插入 " + t.charAt(j - 1));
                j--;
            }
        }
        java.util.Collections.reverse(ops);
        return ops;
    }

    static int editNaive(String s, String t) {
        if (s.isEmpty() || t.isEmpty()) return s.length() + t.length();
        String a = s.substring(1), b = t.substring(1);
        if (s.charAt(0) == t.charAt(0)) return editNaive(a, b);
        return 1 + Math.min(editNaive(a, b), Math.min(editNaive(a, t), editNaive(s, b)));
    }

    static boolean isSubsequence(String x, String s) {
        int i = 0;
        for (char c : s.toCharArray()) if (i < x.length() && x.charAt(i) == c) i++;
        return i == x.length();
    }

    public static void main(String[] args) {
        // 爬楼梯：调用次数
        calls = 0;
        assert climbNaive(5) == 8 && calls == 15;
        calls = 0;
        assert climbNaive(30) == 1_346_269 && calls == 2_692_537;
        calls = 0;
        assert climbMemo(30, new long[31]) == 1_346_269 && calls == 59;
        assert climb(30) == 1_346_269 && climb(0) == 1 && climb(1) == 1;
        assert climb(45) == 1_836_311_903L && climb(46) > Integer.MAX_VALUE;

        // 打家劫舍
        assert rob(new int[]{2, 7, 9, 3, 1}) == 12 && rob(new int[0]) == 0 && rob(new int[]{5}) == 5;
        assert rob(new int[]{2, 1, 1, 2}) == 4;      // 不是「奇数位或偶数位之和」

        // 零钱
        assert Arrays.equals(coinTable(new int[]{1, 3, 4}, 6), new int[]{0, 1, 2, 1, 1, 2, 2});
        assert coinPlan(new int[]{1, 3, 4}, 6).equals(List.of(3, 3));
        assert coinChange(new int[]{2}, 3) == -1 && coinChange(new int[]{2}, 0) == 0;
        assert Arrays.equals(coinTable(new int[]{2}, 3), new int[]{0, 4, 1, 4});
        assert coinChangeWrong(new int[]{2}, 3) == Integer.MIN_VALUE;

        // LIS
        int[] a = {10, 9, 2, 5, 3, 7, 101, 18};
        assert Arrays.equals(lisTable(a), new int[]{1, 1, 1, 2, 2, 3, 4, 4});
        assert lis(a) == 4 && Arrays.equals(lisPath(a), new int[]{2, 3, 7, 18});
        int[] b = {3, 5, 6, 2};
        assert lis(b) == 3 && Arrays.equals(lisPath(b), new int[]{3, 5, 6});   // tails 是 [2, 5, 6]
        assert lis(new int[]{7, 7, 7}) == 1 && lis(new int[0]) == 0 && lisPath(new int[0]).length == 0;

        // LCS、编辑距离
        int[][] f = lcsTable("ABCBDAB", "BDCABA");
        assert f[7][6] == 4 && lcs("ABCBDAB", "BDCABA").equals("BCBA");
        assert Arrays.toString(f[7]).equals("[0, 1, 2, 2, 3, 4, 4]");
        int[][] e = editTable("horse", "ros");
        assert Arrays.deepToString(e).equals(
                "[[0, 1, 2, 3], [1, 1, 2, 3], [2, 2, 1, 2], [3, 2, 2, 2], [4, 3, 3, 2], [5, 4, 4, 3]]");
        assert editPlan("horse", "ros").equals(List.of("第 1 位 h 改成 r", "删掉第 3 位 r", "删掉第 5 位 e"))
                : editPlan("horse", "ros");
        assert editDistance("horse", "ros") == 3 && editDistance("", "abc") == 3;
        assert editDistance("ab", "a") == 1;
        assert editDistanceWrong("aa", "a") == 2 && editDistance("aa", "a") == 1 : editDistanceWrong("aa", "a");

        Random r = new Random(42);
        for (int t = 0; t < 3000; t++) {
            int n = r.nextInt(10);
            int[] v = r.ints(n, 0, 12).toArray();
            int bestRob = 0, bestLis = 0;
            for (int mask = 0; mask < 1 << n; mask++) {
                int sum = 0, len = 0, last = -1;
                boolean inc = true;
                for (int i = 0; i < n; i++) {
                    if ((mask >> i & 1) == 0) continue;
                    sum += v[i];
                    len++;
                    if (v[i] <= last) inc = false;
                    last = v[i];
                }
                if ((mask & mask << 1) == 0) bestRob = Math.max(bestRob, sum);
                if (inc) bestLis = Math.max(bestLis, len);
            }
            assert rob(v) == bestRob && lis(v) == bestLis;
            assert Arrays.stream(lisTable(v)).max().orElse(0) == bestLis;
            int[] p = lisPath(v);
            assert p.length == bestLis;
            for (int i = 1; i < p.length; i++) assert p[i - 1] < p[i];

            String s = word(r), u = word(r);
            int longest = 0;
            for (int mask = 0; mask < 1 << s.length(); mask++) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < s.length(); i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
                if (isSubsequence(sb.toString(), u)) longest = Math.max(longest, sb.length());
            }
            String x = lcs(s, u);
            assert x.length() == longest && isSubsequence(x, s) && isSubsequence(x, u);
            int d = editNaive(s, u);
            assert editDistance(s, u) == d && editTable(s, u)[s.length()][u.length()] == d;
            assert editPlan(s, u).size() == d;

            int[] coins = r.ints(3, 1, 8).toArray();
            int amount = r.nextInt(25);
            int best = Integer.MAX_VALUE;
            for (int i = 0; i * coins[0] <= amount; i++) {
                for (int j = 0; i * coins[0] + j * coins[1] <= amount; j++) {
                    int rest = amount - i * coins[0] - j * coins[1];
                    if (rest % coins[2] == 0) best = Math.min(best, i + j + rest / coins[2]);
                }
            }
            assert coinChange(coins, amount) == (best == Integer.MAX_VALUE ? -1 : best);
            assert coinPlan(coins, amount).stream().mapToInt(i -> i).sum() == (best == Integer.MAX_VALUE ? 0 : amount);
        }
    }

    static String word(Random r) {
        StringBuilder sb = new StringBuilder();
        for (int i = r.nextInt(7); i > 0; i--) sb.append((char) ('a' + r.nextInt(3)));
        return sb.toString();
    }
}
