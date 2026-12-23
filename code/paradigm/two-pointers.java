import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TwoPointersDemo {

    /** 升序数组里找和为 target 的两个下标，没有返回 {-1, -1} */
    static int[] pairSum(int[] a, int target) {
        int i = 0, j = a.length - 1;
        while (i < j) {
            int sum = a[i] + a[j];
            if (sum == target) return new int[]{i, j};
            if (sum < target) i++;
            else j--;
        }
        return new int[]{-1, -1};
    }

    /** 两条竖线与 x 轴能围住的最大水量 */
    static int maxArea(int[] h) {
        int i = 0, j = h.length - 1, best = 0;
        while (i < j) {
            best = Math.max(best, Math.min(h[i], h[j]) * (j - i));
            if (h[i] <= h[j]) i++;
            else j--;
        }
        return best;
    }

    /** 升序数组原地去重，返回保留的长度 */
    static int dedup(int[] a) {
        int slow = 0;
        for (int fast = 0; fast < a.length; fast++) {
            if (slow == 0 || a[fast] != a[slow - 1]) a[slow++] = a[fast];
        }
        return slow;
    }

    /** 不含重复字符的最长子串长度 */
    static int longestDistinct(String s) {
        int[] count = new int[128];
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            char in = s.charAt(right);
            count[in]++;                                   // 进窗口
            while (count[in] > 1) count[s.charAt(left++)]--;   // 不合法就收缩，直到合法
            best = Math.max(best, right - left + 1);       // 此刻一定合法，记录
        }
        return best;
    }

    /** 和 >= target 的最短子数组长度，元素必须为正；不存在返回 0 */
    static int shortestAtLeast(int[] a, int target) {
        int left = 0, sum = 0, best = Integer.MAX_VALUE;
        for (int right = 0; right < a.length; right++) {
            sum += a[right];                               // 进窗口
            while (sum >= target) {                        // 合法就记录，再试着更短
                best = Math.min(best, right - left + 1);
                sum -= a[left++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    /** 和为 k 的子数组个数，元素可正可负 */
    static int countSum(int[] a, int k) {
        Map<Integer, Integer> seen = new HashMap<>();
        seen.put(0, 1);                                    // 空前缀
        int prefix = 0, answer = 0;
        for (int x : a) {
            prefix += x;
            answer += seen.getOrDefault(prefix - k, 0);    // 先查
            seen.merge(prefix, 1, Integer::sum);           // 再放
        }
        return answer;
    }

    /** 反例：先放后查，k = 0 时把空子数组也算进去 */
    static int countSumWrong(int[] a, int k) {
        Map<Integer, Integer> seen = new HashMap<>();
        seen.put(0, 1);
        int prefix = 0, answer = 0;
        for (int x : a) {
            prefix += x;
            seen.merge(prefix, 1, Integer::sum);
            answer += seen.getOrDefault(prefix - k, 0);
        }
        return answer;
    }

    /** 反例：忘了放空前缀，漏掉所有从下标 0 开始的子数组 */
    static int countSumNoEmpty(int[] a, int k) {
        Map<Integer, Integer> seen = new HashMap<>();
        int prefix = 0, answer = 0;
        for (int x : a) {
            prefix += x;
            answer += seen.getOrDefault(prefix - k, 0);
            seen.merge(prefix, 1, Integer::sum);
        }
        return answer;
    }

    static long[] prefixOf(int[] a) {
        long[] p = new long[a.length + 1];
        for (int i = 0; i < a.length; i++) p[i + 1] = p[i] + a[i];
        return p;
    }

    /** 多次区间加，最后一次性还原；updates 每行为 {l, r, v}，闭区间 */
    static int[] applyAll(int n, int[][] updates) {
        int[] d = new int[n + 1];                          // 多一格，r + 1 不会越界
        for (int[] u : updates) {
            d[u[0]] += u[2];
            d[u[1] + 1] -= u[2];
        }
        int[] a = new int[n];
        int running = 0;
        for (int i = 0; i < n; i++) {
            running += d[i];
            a[i] = running;
        }
        return a;
    }

    /** p[i][j] = 左上角 i 行 j 列的元素和 */
    static int[][] prefix2D(int[][] m) {
        int rows = m.length, cols = m[0].length;
        int[][] p = new int[rows + 1][cols + 1];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                p[i + 1][j + 1] = p[i][j + 1] + p[i + 1][j] - p[i][j] + m[i][j];
        return p;
    }

    /** 子矩阵 [r1..r2] × [c1..c2] 的和 */
    static int region(int[][] p, int r1, int c1, int r2, int c2) {
        return p[r2 + 1][c2 + 1] - p[r1][c2 + 1] - p[r2 + 1][c1] + p[r1][c1];
    }

    static int atMost(int[] a, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        int left = 0, answer = 0;
        for (int right = 0; right < a.length; right++) {
            count.merge(a[right], 1, Integer::sum);
            while (count.size() > k) {
                int out = a[left++];
                if (count.merge(out, -1, Integer::sum) == 0) count.remove(out);
            }
            answer += right - left + 1;                    // 以 right 结尾的合法子数组个数
        }
        return answer;
    }

    static int exactly(int[] a, int k) {
        return atMost(a, k) - atMost(a, k - 1);
    }

    static int bruteShortest(int[] a, int target) {
        int best = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i, s = 0; j < a.length; j++) {
                s += a[j];
                if (s >= target && (best == 0 || j - i + 1 < best)) best = j - i + 1;
            }
        return best;
    }

    static int bruteCount(int[] a, int k) {
        int c = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i, s = 0; j < a.length; j++) {
                s += a[j];
                if (s == k) c++;
            }
        return c;
    }

    public static void main(String[] args) {
        assert Arrays.equals(pairSum(new int[]{1, 3, 4, 6, 8, 11}, 10), new int[]{2, 3});
        assert Arrays.equals(pairSum(new int[]{1, 3, 4, 6, 8, 11}, 100), new int[]{-1, -1});
        assert pairSum(new int[0], 1)[0] == -1 && pairSum(new int[]{5}, 10)[0] == -1;
        assert maxArea(new int[]{3, 1, 6, 4, 5, 2}) == 12 && maxArea(new int[]{4}) == 0;

        int[] dup = {1, 1, 2, 2, 2, 3, 5, 5};
        assert dedup(dup) == 4 && Arrays.equals(Arrays.copyOf(dup, 4), new int[]{1, 2, 3, 5});
        assert dedup(new int[0]) == 0 && dedup(new int[]{7, 7, 7}) == 1;

        assert longestDistinct("abcbdea") == 5 && longestDistinct("") == 0 && longestDistinct("aaaa") == 1;

        assert shortestAtLeast(new int[]{2, 1, 5, 2, 3, 2}, 7) == 2;
        assert shortestAtLeast(new int[]{1, 1}, 9) == 0;
        // 有负数时滑动窗口给出错误答案
        int[] neg = {4, -3, 5};
        assert shortestAtLeast(neg, 5) == 3 && bruteShortest(neg, 5) == 1;

        int[] a = {1, 2, -1, 3, -2, 4};
        assert Arrays.equals(prefixOf(a), new long[]{0, 1, 3, 2, 5, 3, 7});
        assert countSum(a, 3) == 3 && countSum(new int[0], 0) == 0;
        assert countSumWrong(new int[]{1, 2}, 0) == 2 && countSum(new int[]{1, 2}, 0) == 0;
        assert countSumNoEmpty(a, 3) == 1;
        assert countSum(new int[]{0, 0, 0}, 0) == 6;

        int[][] ups = {{1, 4, 3}, {3, 6, 2}, {0, 2, -1}};
        assert Arrays.equals(applyAll(8, ups), new int[]{-1, 2, 2, 5, 5, 2, 2, 0});

        int[][] m = {{3, 1, 4, 2}, {1, 5, 0, 6}, {2, 7, 3, 1}};
        int[][] p = prefix2D(m);
        assert Arrays.deepEquals(p, new int[][]{{0, 0, 0, 0, 0}, {0, 3, 4, 8, 10}, {0, 4, 10, 14, 22}, {0, 6, 19, 26, 35}});
        assert region(p, 1, 1, 2, 2) == 15 && region(p, 0, 0, 2, 3) == 35 && region(p, 2, 3, 2, 3) == 1;

        assert atMost(new int[]{1, 2, 1, 3}, 2) == 8 && atMost(new int[]{1, 2, 1, 3}, 1) == 4;
        assert exactly(new int[]{1, 2, 1, 3}, 2) == 4;

        Random r = new Random(42);
        for (int t = 0; t < 20_000; t++) {
            int n = r.nextInt(12);
            int[] pos = r.ints(n, 1, 10).toArray(), any = r.ints(n, -5, 6).toArray();
            int k = 1 + r.nextInt(20);
            assert shortestAtLeast(pos, k) == bruteShortest(pos, k);
            assert countSum(any, k - 8) == bruteCount(any, k - 8);

            int[] s = pos.clone();
            Arrays.sort(s);
            boolean exists = false;
            int area = 0;
            for (int i = 0; i < n; i++)
                for (int j = i + 1; j < n; j++) {
                    exists |= s[i] + s[j] == k;
                    area = Math.max(area, Math.min(pos[i], pos[j]) * (j - i));
                }
            int[] got = pairSum(s, k);
            assert exists ? s[got[0]] + s[got[1]] == k : got[0] == -1;
            assert maxArea(pos) == area;
            int[] unique = Arrays.stream(s).distinct().toArray();
            int len = dedup(s);
            assert Arrays.equals(Arrays.copyOf(s, len), unique);

            int kinds = 1 + r.nextInt(4), count = 0;
            int[] few = r.ints(n, 0, 5).toArray();
            for (int i = 0; i < n; i++)
                for (int j = i; j < n; j++)
                    if (Arrays.stream(few, i, j + 1).distinct().count() == kinds) count++;
            assert exactly(few, kinds) == count;

            StringBuilder sb = new StringBuilder();
            for (int x : few) sb.append((char) ('a' + x));
            int bestLen = 0;
            for (int i = 0; i < n; i++)
                for (int j = i; j < n; j++)
                    if (sb.substring(i, j + 1).chars().distinct().count() == j - i + 1) bestLen = Math.max(bestLen, j - i + 1);
            assert longestDistinct(sb.toString()) == bestLen;
        }
        for (int t = 0; t < 300; t++) {
            int rows = 1 + r.nextInt(5), cols = 1 + r.nextInt(5);
            int[][] g = new int[rows][];
            for (int i = 0; i < rows; i++) g[i] = r.ints(cols, -9, 10).toArray();
            int[][] q = prefix2D(g);
            int r1 = r.nextInt(rows), r2 = r1 + r.nextInt(rows - r1), c1 = r.nextInt(cols), c2 = c1 + r.nextInt(cols - c1);
            int s = 0;
            for (int i = r1; i <= r2; i++) for (int j = c1; j <= c2; j++) s += g[i][j];
            assert region(q, r1, c1, r2, c2) == s;

            int n = 1 + r.nextInt(10);
            int[][] u = new int[r.nextInt(6)][];
            int[] naive = new int[n];
            for (int i = 0; i < u.length; i++) {
                int l = r.nextInt(n), e = l + r.nextInt(n - l), v = r.nextInt(9) - 4;
                u[i] = new int[]{l, e, v};
                for (int j = l; j <= e; j++) naive[j] += v;
            }
            assert Arrays.equals(applyAll(n, u), naive);
        }
    }
}
