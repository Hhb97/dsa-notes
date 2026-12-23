import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class BacktrackingDemo {

    static long nodes;   // 递归函数被调用的次数，也就是决策树的节点数

    // ---------- 子集 ----------

    static List<List<Integer>> subsets(int[] a) {
        List<List<Integer>> out = new ArrayList<>();
        subsets(a, 0, new ArrayList<>(), out);
        return out;
    }

    static void subsets(int[] a, int start, List<Integer> path, List<List<Integer>> out) {
        nodes++;
        out.add(new ArrayList<>(path));            // 每个节点都是一个答案，存副本
        for (int i = start; i < a.length; i++) {
            path.add(a[i]);                        // 选择
            subsets(a, i + 1, path, out);          // 探索
            path.remove(path.size() - 1);          // 撤销
        }
    }

    /** 错误：直接存 path 的引用 */
    static void subsetsNoCopyWrong(int[] a, int start, List<Integer> path, List<List<Integer>> out) {
        out.add(path);
        for (int i = start; i < a.length; i++) {
            path.add(a[i]);
            subsetsNoCopyWrong(a, i + 1, path, out);
            path.remove(path.size() - 1);
        }
    }

    // ---------- 组合 ----------

    static void combine(int n, int k, int start, boolean prune, List<Integer> path, List<List<Integer>> out) {
        nodes++;
        if (path.size() == k) {
            out.add(new ArrayList<>(path));
            return;
        }
        int need = k - path.size();
        int last = prune ? n - need + 1 : n;       // 从 last 之后开始选，剩下的数不够凑 need 个
        for (int i = start; i <= last; i++) {
            path.add(i);
            combine(n, k, i + 1, prune, path, out);
            path.remove(path.size() - 1);
        }
    }

    /** a 已升序、可含重复，每个元素最多用一次，和为 target 的不同组合 */
    static void combinationSum(int[] a, int start, int remain, boolean prune,
                               List<Integer> path, List<List<Integer>> out) {
        nodes++;
        if (remain == 0) {
            out.add(new ArrayList<>(path));
            return;
        }
        if (remain < 0) return;
        for (int i = start; i < a.length; i++) {
            if (prune && a[i] > remain) break;             // 已排序，后面只会更大
            if (i > start && a[i] == a[i - 1]) continue;   // 同一层不重复选相同的值
            path.add(a[i]);
            combinationSum(a, i + 1, remain - a[i], prune, path, out);
            path.remove(path.size() - 1);
        }
    }

    /** a 已升序。strict 为 false 时用错误条件 i > 0 */
    static void subsetsDup(int[] a, int start, boolean strict, List<Integer> path, List<List<Integer>> out) {
        out.add(new ArrayList<>(path));
        for (int i = start; i < a.length; i++) {
            if (i > (strict ? start : 0) && a[i] == a[i - 1]) continue;
            path.add(a[i]);
            subsetsDup(a, i + 1, strict, path, out);
            path.remove(path.size() - 1);
        }
    }

    // ---------- 排列 ----------

    static void permute(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> out) {
        nodes++;
        if (path.size() == a.length) {
            out.add(new ArrayList<>(path));
            return;
        }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;
            used[i] = true;
            path.add(a[i]);
            permute(a, used, path, out);
            path.remove(path.size() - 1);
            used[i] = false;
        }
    }

    /** 条件换成 used[i - 1]：结果相同，但死路更多 */
    static void permuteAlt(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> out) {
        nodes++;
        if (path.size() == a.length) {
            out.add(new ArrayList<>(path));
            return;
        }
        for (int i = 0; i < a.length; i++) {
            if (used[i] || (i > 0 && a[i] == a[i - 1] && used[i - 1])) continue;
            used[i] = true;
            path.add(a[i]);
            permuteAlt(a, used, path, out);
            path.remove(path.size() - 1);
            used[i] = false;
        }
    }

    // ---------- N 皇后 ----------

    static int queens(int n) {
        return place(n, 0, new int[n], new boolean[n], new boolean[2 * n], new boolean[2 * n]);
    }

    static int place(int n, int row, int[] col, boolean[] c, boolean[] d1, boolean[] d2) {
        nodes++;
        if (row == n) return 1;
        int count = 0;
        for (int x = 0; x < n; x++) {
            int p = row + x, q = row - x + n;                // 两条对角线的编号
            if (c[x] || d1[p] || d2[q]) continue;            // 冲突就不进入这棵子树
            c[x] = d1[p] = d2[q] = true;
            col[row] = x;
            count += place(n, row + 1, col, c, d1, d2);
            c[x] = d1[p] = d2[q] = false;
        }
        return count;
    }

    /** 不剪枝：每行任选一列，摆满后才检查 */
    static int queensBrute(int n, int row, int[] col) {
        nodes++;
        if (row == n) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (col[i] == col[j] || Math.abs(col[i] - col[j]) == j - i) return 0;
                }
            }
            return 1;
        }
        int count = 0;
        for (int x = 0; x < n; x++) {
            col[row] = x;
            count += queensBrute(n, row + 1, col);
        }
        return count;
    }

    /** 位运算版：free 的每个 1 是一个可放的列 */
    static int queensBits(int full, int c, int d1, int d2) {
        if (c == full) return 1;
        int count = 0;
        for (int free = full & ~(c | d1 | d2); free != 0; free &= free - 1) {
            int bit = free & -free;                          // 取最低位的 1
            count += queensBits(full, c | bit, (d1 | bit) << 1, (d2 | bit) >> 1);
        }
        return count;
    }

    static long measured(Runnable r) {
        nodes = 0;
        r.run();
        return nodes;
    }

    public static void main(String[] args) {
        // 子集
        nodes = 0;
        List<List<Integer>> s = subsets(new int[]{1, 2, 3});
        assert s.toString().equals("[[], [1], [1, 2], [1, 2, 3], [1, 3], [2], [2, 3], [3]]") : s;
        assert nodes == 8;
        assert subsets(new int[0]).toString().equals("[[]]");

        // 忘记拷贝：8 个引用指向同一个已清空的列表
        List<List<Integer>> bad = new ArrayList<>();
        subsetsNoCopyWrong(new int[]{1, 2, 3}, 0, new ArrayList<>(), bad);
        assert bad.toString().equals("[[], [], [], [], [], [], [], []]");
        assert bad.get(0) == bad.get(7);

        // 组合与剪枝
        List<List<Integer>> c1 = new ArrayList<>(), c2 = new ArrayList<>();
        assert measured(() -> combine(4, 2, 1, false, new ArrayList<>(), c1)) == 11;
        assert measured(() -> combine(4, 2, 1, true, new ArrayList<>(), c2)) == 10;
        assert c1.equals(c2) && c1.toString().equals("[[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]]");
        List<List<Integer>> c3 = new ArrayList<>(), c4 = new ArrayList<>();
        assert measured(() -> combine(20, 16, 1, false, new ArrayList<>(), c3)) == 1_047_225;
        assert measured(() -> combine(20, 16, 1, true, new ArrayList<>(), c4)) == 20_349;
        assert c3.equals(c4) && c3.size() == 4845;

        int[] cand = {1, 1, 2, 5, 6, 7, 10};
        List<List<Integer>> cs1 = new ArrayList<>(), cs2 = new ArrayList<>();
        long full = measured(() -> combinationSum(cand, 0, 8, false, new ArrayList<>(), cs1));
        long cut = measured(() -> combinationSum(cand, 0, 8, true, new ArrayList<>(), cs2));
        assert cs1.equals(cs2) && cs2.toString().equals("[[1, 1, 6], [1, 2, 5], [1, 7], [2, 6]]") : cs2;
        assert full == 47 && cut == 17 : full + " " + cut;

        // 去重
        List<List<Integer>> ok = new ArrayList<>(), wrong = new ArrayList<>();
        subsetsDup(new int[]{1, 1, 2}, 0, true, new ArrayList<>(), ok);
        subsetsDup(new int[]{1, 1, 2}, 0, false, new ArrayList<>(), wrong);
        assert ok.toString().equals("[[], [1], [1, 1], [1, 1, 2], [1, 2], [2]]");
        assert wrong.toString().equals("[[], [1], [1, 2], [2]]");        // 漏掉 [1,1] 和 [1,1,2]

        List<List<Integer>> p = new ArrayList<>(), p2 = new ArrayList<>();
        assert measured(() -> permute(new int[]{1, 1, 2}, new boolean[3], new ArrayList<>(), p)) == 9;
        assert p.toString().equals("[[1, 1, 2], [1, 2, 1], [2, 1, 1]]");
        assert measured(() -> permuteAlt(new int[]{1, 1, 2}, new boolean[3], new ArrayList<>(), p2)) == 12;
        assert new HashSet<>(p).equals(new HashSet<>(p2)) && p2.size() == 3;
        assert measured(() -> permute(new int[]{1, 2, 3}, new boolean[3], new ArrayList<>(), new ArrayList<>())) == 16;
        int[] ones = new int[8];
        assert measured(() -> permute(ones, new boolean[8], new ArrayList<>(), new ArrayList<>())) == 9;
        assert measured(() -> permuteAlt(ones, new boolean[8], new ArrayList<>(), new ArrayList<>())) == 2781;

        // N 皇后
        int[] expect = {1, 1, 0, 0, 2, 10, 4, 40, 92};
        for (int n = 1; n <= 8; n++) {
            assert queens(n) == expect[n] && queensBits((1 << n) - 1, 0, 0, 0) == expect[n];
            if (n <= 6) assert queensBrute(n, 0, new int[n]) == expect[n];
        }
        assert measured(() -> queens(4)) == 17;
        assert measured(() -> queens(8)) == 2057;
        nodes = 0;
        assert queensBrute(8, 0, new int[8]) == 92 && nodes == 19_173_961;
        assert queensBits((1 << 10) - 1, 0, 0, 0) == 724;

        // 对拍：用位枚举 + 集合去重当朴素实现
        Random r = new Random(42);
        for (int t = 0; t < 2000; t++) {
            int[] a = r.ints(r.nextInt(8), 1, 5).sorted().toArray();
            int target = r.nextInt(12) + 1;
            Set<List<Integer>> all = new HashSet<>(), hit = new HashSet<>();
            for (int mask = 0; mask < 1 << a.length; mask++) {
                List<Integer> one = new ArrayList<>();
                int sum = 0;
                for (int i = 0; i < a.length; i++) {
                    if ((mask >> i & 1) == 1) {
                        one.add(a[i]);
                        sum += a[i];
                    }
                }
                all.add(one);
                if (sum == target) hit.add(one);
            }
            List<List<Integer>> x = new ArrayList<>(), y = new ArrayList<>();
            subsetsDup(a, 0, true, new ArrayList<>(), x);
            combinationSum(a, 0, target, true, new ArrayList<>(), y);
            assert x.size() == all.size() && all.equals(new HashSet<>(x)) : Arrays.toString(a);
            assert y.size() == hit.size() && hit.equals(new HashSet<>(y)) : Arrays.toString(a);
            if (a.length <= 6) {
                List<List<Integer>> u = new ArrayList<>(), v = new ArrayList<>();
                permute(a, new boolean[a.length], new ArrayList<>(), u);
                permuteAlt(a, new boolean[a.length], new ArrayList<>(), v);
                long cnt = 1;                      // 多重集排列数 n! / ∏ 重复次数!
                for (int i = 0, run = 0; i < a.length; i++) {
                    run = i > 0 && a[i] == a[i - 1] ? run + 1 : 1;
                    cnt = cnt * (i + 1) / run;
                }
                assert u.size() == cnt && new HashSet<>(u).size() == cnt;
                assert new HashSet<>(u).equals(new HashSet<>(v)) && v.size() == cnt;
            }
        }
    }
}
