import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class LinearSortDemo {

    /** 带标签的记录：只按 key 排序，tag 用来观察稳定性 */
    record Item(int key, String tag) {
        public String toString() { return key + tag; }
    }

    /** 稳定的计数排序，key 取值 0..max */
    static Item[] countingSort(Item[] a, int max) {
        int[] count = new int[max + 1];
        for (Item x : a) count[x.key]++;
        for (int v = 1; v <= max; v++) count[v] += count[v - 1];   // count[v] = 不超过 v 的个数
        Item[] out = new Item[a.length];
        for (int i = a.length - 1; i >= 0; i--) {
            out[--count[a[i].key]] = a[i];
        }
        return out;
    }

    /** 反例：前缀和不变，却从前往后放，相等元素被颠倒 */
    static Item[] countingSortForwardWrong(Item[] a, int max) {
        int[] count = new int[max + 1];
        for (Item x : a) count[x.key]++;
        for (int v = 1; v <= max; v++) count[v] += count[v - 1];
        Item[] out = new Item[a.length];
        for (Item x : a) out[--count[x.key]] = x;
        return out;
    }

    /** 桶排序：值域 [0, max]，按数值区间均分成 n 个桶 */
    static void bucketSort(int[] a, int max) {
        int n = a.length;
        if (n < 2) return;
        List<List<Integer>> buckets = new ArrayList<>();
        for (int i = 0; i < n; i++) buckets.add(new ArrayList<>());
        for (int x : a) buckets.get((int) ((long) x * n / (max + 1L))).add(x);
        int k = 0;
        for (List<Integer> b : buckets) {
            Collections.sort(b);
            for (int x : b) a[k++] = x;
        }
    }

    /** 按十进制的某一位做稳定计数排序，exp = 1, 10, 100 ... */
    static int[] sortByDigit(int[] a, int exp) {
        int[] count = new int[10];
        for (int x : a) count[x / exp % 10]++;
        for (int d = 1; d < 10; d++) count[d] += count[d - 1];
        int[] out = new int[a.length];
        for (int i = a.length - 1; i >= 0; i--) out[--count[a[i] / exp % 10]] = a[i];
        return out;
    }

    /** 反例：内层排序不稳定 */
    static int[] sortByDigitWrong(int[] a, int exp) {
        int[] count = new int[10];
        for (int x : a) count[x / exp % 10]++;
        for (int d = 1; d < 10; d++) count[d] += count[d - 1];
        int[] out = new int[a.length];
        for (int x : a) out[--count[x / exp % 10]] = x;
        return out;
    }

    /** 任意 int（含负数）的 LSD 基数排序：每次处理 8 位，共 4 趟 */
    static int[] radixSort(int[] a) {
        int[] from = a.clone(), to = new int[a.length];
        for (int shift = 0; shift < 32; shift += 8) {
            int[] count = new int[257];
            for (int x : from) count[(((x ^ Integer.MIN_VALUE) >>> shift) & 255) + 1]++;
            for (int d = 0; d < 256; d++) count[d + 1] += count[d];
            for (int x : from) to[count[((x ^ Integer.MIN_VALUE) >>> shift) & 255]++] = x;
            int[] t = from;
            from = to;
            to = t;
        }
        return from;
    }

    /** log2(n!)：n 个元素的比较排序最坏至少要比较这么多次（向上取整） */
    static double log2Factorial(int n) {
        double sum = 0;
        for (int i = 2; i <= n; i++) sum += Math.log(i) / Math.log(2);
        return sum;
    }

    /** 对半拆分的归并排序，最坏比较次数：W(n) = W(n/2) + W(n - n/2) + n - 1 */
    static long mergeWorst(int n) {
        return n <= 1 ? 0 : mergeWorst(n / 2) + mergeWorst(n - n / 2) + n - 1;
    }

    static int cmp;

    /** 图 1 的决策树：插入排序三个数，返回比较次数 */
    static int sort3(int[] v) {
        int a = v[0], b = v[1], c = v[2];
        cmp = 1;
        if (a < b) {
            cmp++;
            if (b < c) return cmp;           // a b c
            cmp++;
            return cmp;                      // a c b 或 c a b
        }
        cmp++;
        if (a < c) return cmp;               // b a c
        cmp++;
        return cmp;                          // b c a 或 c b a
    }

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual: " + actual;
    }

    public static void main(String[] args) {
        // 下界：3 个数要 3 次，8 个数至少 16 次，100 万个数约 1849 万次
        int[][] perms = {{1, 2, 3}, {1, 3, 2}, {2, 1, 3}, {2, 3, 1}, {3, 1, 2}, {3, 2, 1}};
        int worst = 0, total = 0;
        for (int[] p : perms) {
            worst = Math.max(worst, sort3(p));
            total += cmp;
        }
        assert worst == 3 && total == 16;
        assert Math.ceil(log2Factorial(3)) == 3 && Math.ceil(log2Factorial(5)) == 7;
        assert Math.ceil(log2Factorial(8)) == 16 && Math.ceil(log2Factorial(10)) == 22;
        assert Math.ceil(log2Factorial(100)) == 525;
        assert Math.round(log2Factorial(1_000_000) / 10_000) == 1849;

        assert mergeWorst(8) == 17 && mergeWorst(1_000_000) == 18_951_425;

        // 计数排序：前缀和与放置过程
        int[] keys = {2, 5, 3, 0, 2, 3, 0, 3};
        Item[] in = new Item[8];
        for (int i = 0; i < 8; i++) in[i] = new Item(keys[i], "" + (char) ('a' + i));
        int[] count = new int[6];
        for (int k : keys) count[k]++;
        eq(Arrays.toString(count), "[2, 0, 2, 3, 0, 1]");
        for (int v = 1; v < 6; v++) count[v] += count[v - 1];
        eq(Arrays.toString(count), "[2, 2, 4, 7, 7, 8]");
        int[] pos = new int[8];
        for (int i = 7; i >= 0; i--) pos[i] = --count[keys[i]];
        eq(Arrays.toString(pos), "[2, 7, 4, 0, 3, 5, 1, 6]");
        eq(Arrays.toString(count), "[0, 2, 2, 4, 7, 7]");
        eq(Arrays.toString(countingSort(in, 5)), "[0d, 0g, 2a, 2e, 3c, 3f, 3h, 5b]");
        eq(Arrays.toString(countingSortForwardWrong(in, 5)), "[0g, 0d, 2e, 2a, 3h, 3f, 3c, 5b]");

        // 桶排序：8 个数、值域 0..79，正好每桶宽 10
        int[] b = {29, 25, 3, 49, 9, 37, 21, 43};
        bucketSort(b, 79);
        eq(Arrays.toString(b), "[3, 9, 21, 25, 29, 37, 43, 49]");

        // 基数排序逐趟
        int[] r1 = sortByDigit(new int[]{170, 45, 75, 90, 802, 24, 2, 66}, 1);
        eq(Arrays.toString(r1), "[170, 90, 802, 2, 24, 45, 75, 66]");
        int[] r2 = sortByDigit(r1, 10);
        eq(Arrays.toString(r2), "[802, 2, 24, 45, 66, 170, 75, 90]");
        int[] r3 = sortByDigit(r2, 100);
        eq(Arrays.toString(r3), "[2, 24, 45, 66, 75, 90, 170, 802]");

        // 内层不稳定：个位排好的顺序被十位那一趟打乱
        int[] w1 = sortByDigitWrong(new int[]{24, 21}, 1);
        eq(Arrays.toString(w1), "[21, 24]");
        eq(Arrays.toString(sortByDigitWrong(w1, 10)), "[24, 21]");
        eq(Arrays.toString(sortByDigit(sortByDigit(new int[]{24, 21}, 1), 10)), "[21, 24]");

        // 负数直接按位取会错，翻转符号位后正确
        eq(Arrays.toString(radixSort(new int[]{3, -1, 0, -5})), "[-5, -1, 0, 3]");
        assert (-1 >>> 24) == 255 && (3 >>> 24) == 0;
        assert ((-1 ^ Integer.MIN_VALUE) >>> 24) == 127 && ((3 ^ Integer.MIN_VALUE) >>> 24) == 128;

        // 随机对拍
        Random rnd = new Random(42);
        for (int t = 0; t < 3000; t++) {
            int n = rnd.nextInt(20);
            int[] x = rnd.ints(n).toArray();
            int[] want = x.clone();
            Arrays.sort(want);
            assert Arrays.equals(radixSort(x), want);
            int[] y = rnd.ints(n, 0, 1000).toArray();
            int[] wantY = y.clone();
            Arrays.sort(wantY);
            int[] z = y;
            for (int exp = 1; exp <= 100; exp *= 10) z = sortByDigit(z, exp);
            assert Arrays.equals(z, wantY);
            bucketSort(y, 999);
            assert Arrays.equals(y, wantY);
            Item[] items = new Item[n];
            for (int i = 0; i < n; i++) items[i] = new Item(rnd.nextInt(5), "#" + i);
            Item[] stable = items.clone();
            Arrays.sort(stable, (p, q) -> Integer.compare(p.key, q.key));   // 对象数组排序是稳定的
            assert Arrays.equals(countingSort(items, 4), stable);
        }
        int[] big = rnd.ints(1_000_000).toArray(), wantBig = big.clone();
        Arrays.sort(wantBig);
        assert Arrays.equals(radixSort(big), wantBig);
    }
}
