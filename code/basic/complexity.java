import java.util.Arrays;
import java.util.Random;

public class ComplexityDemo {

    /** 折半循环：返回循环体执行次数 */
    static int halving(int n) {
        int count = 0;
        for (int i = n; i > 0; i /= 2) count++;
        return count;
    }

    /** 调和级数：内层步长为 i */
    static long harmonic(int n) {
        long count = 0;
        for (int i = 1; i <= n; i++)
            for (int j = i; j <= n; j += i) count++;
        return count;
    }

    /** 外层翻倍、内层跑 i 次：看着像 n log n，其实是 O(n) */
    static long geometric(int n) {
        long count = 0;
        for (int i = 1; i <= n; i *= 2)
            for (int j = 0; j < i; j++) count++;
        return count;
    }

    /** 三角形循环：i < j 的数对个数 */
    static long triangle(int n) {
        long count = 0;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) count++;
        return count;
    }

    static int leftMoves;   // 记录 left 一共右移了多少次

    /** 正整数数组中，和不超过 limit 的最长子数组长度 */
    static int longestWithin(int[] a, int limit) {
        int left = 0, sum = 0, best = 0;
        leftMoves = 0;
        for (int right = 0; right < a.length; right++) {
            sum += a[right];
            while (sum > limit) {
                sum -= a[left++];
                leftMoves++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    /** T(n) = a·T(n/b) + f(n)，T(1) = 1；f 取 n^d */
    static long recurrence(long n, int a, int b, int d) {
        if (n == 1) return 1;
        return a * recurrence(n / b, a, b, d) + pow(n, d);
    }

    static long pow(long x, int d) {
        long r = 1;
        while (d-- > 0) r *= x;
        return r;
    }

    /** 从容量 1 开始翻倍，追加 n 个元素，返回搬移元素的总次数 */
    static long copiesByDoubling(int n) {
        long copies = 0;
        int size = 0, capacity = 1;
        for (int i = 0; i < n; i++) {
            if (size == capacity) {
                copies += size;      // 扩容要把已有元素全部搬过去
                capacity *= 2;
            }
            size++;
        }
        return copies;
    }

    /** 每次只加固定的 step 个位置 */
    static long copiesByFixedStep(int n, int step) {
        long copies = 0;
        int size = 0, capacity = step;
        for (int i = 0; i < n; i++) {
            if (size == capacity) {
                copies += size;
                capacity += step;
            }
            size++;
        }
        return copies;
    }

    /** 容量 1.5 倍增长（初始 10），与 ArrayList 的增长系数一致 */
    static long copiesByHalfMore(int n) {
        long copies = 0;
        int size = 0, capacity = 10;
        for (int i = 0; i < n; i++) {
            if (size == capacity) {
                copies += size;
                capacity += capacity >> 1;
            }
            size++;
        }
        return copies;
    }

    /** 装满 n 个元素后，反复「加一个、删一个」rounds 轮；元素数降到 capacity / shrinkAt 时容量减半 */
    static long thrashCopies(int n, int rounds, int shrinkAt) {
        long copies = 0;
        int size = n, capacity = n;
        for (int i = 0; i < rounds; i++) {
            if (size == capacity) {
                copies += size;
                capacity *= 2;
            }
            size++;
            size--;
            if (size == capacity / shrinkAt) {
                copies += size;
                capacity /= 2;
            }
        }
        return copies;
    }

    static long compares;

    /** 总拿第一个元素当基准的快排，只为数比较次数 */
    static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = a[lo], p = lo;
        for (int i = lo + 1; i <= hi; i++) {
            compares++;
            if (a[i] < pivot) swap(a, ++p, i);
        }
        swap(a, lo, p);
        quickSort(a, lo, p - 1);
        quickSort(a, p + 1, hi);
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    static int sumLoop(int[] a) {
        int sum = 0;
        for (int x : a) sum += x;
        return sum;
    }

    static int depth, maxDepth;

    static int sumRecursive(int[] a, int i) {
        maxDepth = Math.max(maxDepth, ++depth);
        int r = i == a.length ? 0 : a[i] + sumRecursive(a, i + 1);
        depth--;
        return r;
    }

    static int sumHalf(int[] a, int lo, int hi) {
        maxDepth = Math.max(maxDepth, ++depth);
        int mid = (lo + hi) >>> 1;
        int r = lo == hi ? a[lo] : sumHalf(a, lo, mid) + sumHalf(a, mid + 1, hi);
        depth--;
        return r;
    }

    public static void main(String[] args) {
        assert halving(1) == 1 && halving(1000) == 10 && halving(1_000_000) == 20;
        assert halving(1_000_000_000) == 30 && halving(0) == 0;
        assert harmonic(12) == 35 && harmonic(16) == 50 && harmonic(1000) == 7069 && harmonic(1_000_000) == 13_970_034L;
        assert geometric(16) == 31 && geometric(1000) == 1023 && geometric(1 << 20) == (1 << 21) - 1;
        assert triangle(16) == 120 && triangle(1000) == 499_500;

        // 窗口：每个下标最多进一次、出一次
        int[] w = {2, 1, 3, 4, 1, 1, 5, 2};
        assert longestWithin(w, 7) == 3 && leftMoves == 6;
        Random r = new Random(42);
        for (int t = 0; t < 2000; t++) {
            int[] b = r.ints(r.nextInt(30), 1, 20).toArray();
            int limit = r.nextInt(40), brute = 0;
            for (int i = 0; i < b.length; i++)
                for (int j = i, s = 0; j < b.length; j++) {
                    s += b[j];
                    if (s <= limit) brute = Math.max(brute, j - i + 1);
                }
            assert longestWithin(b, limit) == brute && leftMoves <= b.length;
        }
        assert longestWithin(new int[0], 5) == 0;

        // Master 定理的几个案例，n = 1024
        assert recurrence(8, 2, 2, 1) == 32;             // 8 × (log2(8) + 1)
        assert recurrence(1024, 2, 2, 1) == 11_264;      // 归并：1024 × 11
        assert recurrence(1024, 1, 2, 0) == 11;          // 二分
        assert recurrence(1024, 2, 2, 0) == 2047;        // 遍历二叉树
        assert recurrence(1024, 1, 2, 1) == 2047;        // 快速选择（每次恰好减半）
        assert recurrence(1024, 3, 2, 1) == 175_099;     // Karatsuba
        assert recurrence(1024, 4, 2, 1) == 2_096_128;   // 拆成 4 个一半
        assert recurrence(1024, 2, 2, 2) == 2_096_128;

        // 均摊
        assert copiesByDoubling(9) == 15 && copiesByDoubling(8) == 7 && copiesByDoubling(1) == 0;
        assert copiesByDoubling(1_000_000) == 1_048_575;
        assert copiesByFixedStep(1_000_000, 1000) == 499_500_000L;
        assert copiesByFixedStep(1000, 10) == 49_500 && copiesByDoubling(1000) == 1023;
        assert copiesByHalfMore(1_000_000) == 2_430_972;
        for (int n = 1; n < 3000; n++) assert copiesByDoubling(n) < 2L * n;
        assert thrashCopies(1024, 1000, 2) == 2_048_000 && thrashCopies(1024, 1000, 4) == 1024;

        // 快排：最坏与随机
        int n = 1000;
        int[] sorted = new int[n];
        Arrays.setAll(sorted, i -> i);
        quickSort(sorted, 0, n - 1);
        assert compares == 499_500;
        long total = 0, max = 0;
        for (int t = 0; t < 1000; t++) {
            int[] b = new int[n];
            Arrays.setAll(b, i -> i);
            for (int i = n - 1; i > 0; i--) swap(b, i, r.nextInt(i + 1));
            compares = 0;
            quickSort(b, 0, n - 1);
            assert b[0] == 0 && b[n - 1] == n - 1;
            total += compares;
            max = Math.max(max, compares);
        }
        assert total / 1000 == 10_999;       // 理论值 2(n+1)H(n) − 4n ≈ 10 986
        assert max < 25_000;

        // 空间：调用栈深度
        int[] a = new int[1024];
        Arrays.fill(a, 1);
        assert sumLoop(a) == 1024;
        assert sumRecursive(a, 0) == 1024 && maxDepth == 1025;
        maxDepth = 0;
        assert sumHalf(a, 0, a.length - 1) == 1024 && maxDepth == 11;
    }
}
