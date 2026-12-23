import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MergeQuickDemo {

    static List<String> trace = new ArrayList<>();
    static boolean tracing = true;           // 大数据量测试时关掉
    static long comparisons;
    static final Random RND = new Random(42);

    // ---------- 归并排序 ----------

    /** 排序并返回逆序对数量 */
    static long mergeSort(int[] a) {
        return mergeSort(a, new int[a.length], 0, a.length);
    }

    static long mergeSort(int[] a, int[] tmp, int lo, int hi) {   // 区间 [lo, hi)
        if (hi - lo <= 1) return 0;
        int mid = lo + (hi - lo) / 2;
        long inv = mergeSort(a, tmp, lo, mid) + mergeSort(a, tmp, mid, hi);
        return inv + merge(a, tmp, lo, mid, hi);
    }

    static long merge(int[] a, int[] tmp, int lo, int mid, int hi) {
        int i = lo, j = mid, k = lo;
        long inv = 0;
        while (i < mid && j < hi) {
            if (a[i] <= a[j]) tmp[k++] = a[i++];
            else {
                inv += mid - i;
                tmp[k++] = a[j++];
            }
        }
        while (i < mid) tmp[k++] = a[i++];
        while (j < hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo);
        if (tracing) trace.add(Arrays.toString(Arrays.copyOfRange(a, lo, hi)) + " inv+" + inv);
        return inv;
    }

    // ---------- 快速排序 ----------

    /** 以 a[hi] 为 pivot，返回 pivot 的最终下标 */
    static int partition(int[] a, int lo, int hi) {
        int pivot = a[hi], i = lo;
        for (int j = lo; j < hi; j++) {
            comparisons++;
            if (a[j] < pivot) swap(a, i++, j);
        }
        swap(a, i, hi);
        return i;
    }

    static void quickSort(int[] a, int lo, int hi) {
        while (lo < hi) {
            swap(a, lo + RND.nextInt(hi - lo + 1), hi);
            int p = partition(a, lo, hi);
            if (p - lo < hi - p) {
                quickSort(a, lo, p - 1);
                lo = p + 1;
            } else {
                quickSort(a, p + 1, hi);
                hi = p - 1;
            }
        }
    }

    static int maxDepth;

    /** 反例：固定取最后一个元素做 pivot */
    static void quickSortFixedPivotWrong(int[] a, int lo, int hi, int depth) {
        maxDepth = Math.max(maxDepth, depth);
        if (lo >= hi) return;
        int p = partition(a, lo, hi);
        quickSortFixedPivotWrong(a, lo, p - 1, depth + 1);
        quickSortFixedPivotWrong(a, p + 1, hi, depth + 1);
    }

    /** 三路划分：[lo, lt) < pivot，[lt, gt] == pivot，(gt, hi] > pivot */
    static int[] partition3(int[] a, int lo, int hi, int pivot) {
        int lt = lo, i = lo, gt = hi;
        while (i <= gt) {
            comparisons++;
            if (a[i] < pivot) swap(a, lt++, i++);
            else if (a[i] > pivot) swap(a, i, gt--);
            else i++;
            if (tracing) trace.add(Arrays.toString(a) + " lt=" + lt + " i=" + i + " gt=" + gt);
        }
        return new int[]{lt, gt};
    }

    static void quickSort3(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int[] eq = partition3(a, lo, hi, a[lo + RND.nextInt(hi - lo + 1)]);
        quickSort3(a, lo, eq[0] - 1);
        quickSort3(a, eq[1] + 1, hi);
    }

    /** 第 k 小（k 从 1 开始），会打乱数组 */
    static int quickSelect(int[] a, int k) {
        int lo = 0, hi = a.length - 1, target = k - 1;
        while (true) {
            int[] eq = partition3(a, lo, hi, a[lo + RND.nextInt(hi - lo + 1)]);
            if (target < eq[0]) hi = eq[0] - 1;
            else if (target > eq[1]) lo = eq[1] + 1;
            else return a[target];
        }
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual:\n" + actual;
    }

    /** 随机 pivot 快排的期望比较次数：2(n+1)H(n) - 4n */
    static double expectedComparisons(int n) {
        double h = 0;
        for (int i = 1; i <= n; i++) h += 1.0 / i;
        return 2 * (n + 1) * h - 4.0 * n;
    }

    /** 反例：归并时把 <= 写成 <，相等元素右边先走 */
    static String mergeTagsWrong(String[] left, String[] right) {
        List<String> out = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.length && j < right.length) {
            if (left[i].charAt(0) < right[j].charAt(0)) out.add(left[i++]);
            else out.add(right[j++]);
        }
        while (i < left.length) out.add(left[i++]);
        while (j < right.length) out.add(right[j++]);
        return out.toString();
    }

    public static void main(String[] args) {
        // 归并：每次 merge 的结果与新增逆序对
        int[] src = {6, 3, 8, 5, 2, 7, 1, 4};
        int[] a = src.clone();
        assert mergeSort(a) == 18;
        eq(String.join("\n", trace), String.join("\n",
            "[3, 6] inv+1", "[5, 8] inv+1", "[3, 5, 6, 8] inv+1",
            "[2, 7] inv+0", "[1, 4] inv+0", "[1, 2, 4, 7] inv+3",
            "[1, 2, 3, 4, 5, 6, 7, 8] inv+12"));
        eq(mergeTagsWrong(new String[]{"3a"}, new String[]{"3b"}), "[3b, 3a]");
        assert mergeSort(new int[]{2, 2}) == 0;

        // partition：pivot = 4，记录发生交换的几步
        a = src.clone();
        String[] afterJ = {
            "0 [6, 3, 8, 5, 2, 7, 1, 4]", "1 [3, 6, 8, 5, 2, 7, 1, 4]", "1 [3, 6, 8, 5, 2, 7, 1, 4]",
            "1 [3, 6, 8, 5, 2, 7, 1, 4]", "2 [3, 2, 8, 5, 6, 7, 1, 4]", "2 [3, 2, 8, 5, 6, 7, 1, 4]",
            "3 [3, 2, 1, 5, 6, 7, 8, 4]"};
        for (int j = 0, i = 0; j < 7; j++) {
            if (a[j] < 4) swap(a, i++, j);
            eq(i + " " + Arrays.toString(a), afterJ[j]);
        }
        a = src.clone();
        assert partition(a, 0, 7) == 3;
        eq(Arrays.toString(a), "[3, 2, 1, 4, 6, 7, 8, 5]");

        // 三路划分：pivot = 5
        trace.clear();
        a = new int[]{5, 3, 8, 5, 1, 5, 9, 2};
        int[] mid = partition3(a, 0, 7, 5);
        eq(String.join("\n", trace), String.join("\n",
            "[5, 3, 8, 5, 1, 5, 9, 2] lt=0 i=1 gt=7",
            "[3, 5, 8, 5, 1, 5, 9, 2] lt=1 i=2 gt=7",
            "[3, 5, 2, 5, 1, 5, 9, 8] lt=1 i=2 gt=6",
            "[3, 2, 5, 5, 1, 5, 9, 8] lt=2 i=3 gt=6",
            "[3, 2, 5, 5, 1, 5, 9, 8] lt=2 i=4 gt=6",
            "[3, 2, 1, 5, 5, 5, 9, 8] lt=3 i=5 gt=6",
            "[3, 2, 1, 5, 5, 5, 9, 8] lt=3 i=6 gt=6",
            "[3, 2, 1, 5, 5, 5, 9, 8] lt=3 i=6 gt=5"));
        assert mid[0] == 3 && mid[1] == 5;

        tracing = false;
        // 最坏情况：1000 个有序数、1000 个相同的数
        int[] asc = new int[1000];
        for (int k = 0; k < 1000; k++) asc[k] = k;
        comparisons = 0;
        quickSortFixedPivotWrong(asc.clone(), 0, 999, 1);
        assert comparisons == 499_500 && maxDepth == 1000;
        assert Math.round(expectedComparisons(1000)) == 10_986;
        long sum = 0;
        for (int t = 0; t < 200; t++) {
            comparisons = 0;
            quickSort(asc.clone(), 0, 999);
            sum += comparisons;
        }
        assert Math.abs(sum / 200.0 - 10_986) < 300 : sum / 200.0;
        comparisons = 0;
        quickSort(new int[1000], 0, 999);
        assert comparisons == 499_500;          // 全相同：随机 pivot 也救不了两路划分
        comparisons = 0;
        quickSort3(new int[1000], 0, 999);
        assert comparisons == 1000;

        // 快速选择
        assert quickSelect(src.clone(), 3) == 3;
        int[] million = new Random(7).ints(1_000_000).toArray();
        int[] sortedMillion = million.clone();
        Arrays.sort(sortedMillion);
        assert quickSelect(million, 500_000) == sortedMillion[499_999];

        // 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 5000; t++) {
            int[] b = r.ints(r.nextInt(20), 0, 12).toArray();
            int[] want = b.clone();
            Arrays.sort(want);
            long naive = 0;
            for (int i = 0; i < b.length; i++)
                for (int j = i + 1; j < b.length; j++) if (b[i] > b[j]) naive++;
            int[] m = b.clone(), q = b.clone(), q3 = b.clone();
            assert mergeSort(m) == naive;
            quickSort(q, 0, q.length - 1);
            quickSort3(q3, 0, q3.length - 1);
            assert Arrays.equals(m, want) && Arrays.equals(q, want) && Arrays.equals(q3, want);
            if (b.length > 0) {
                int k = 1 + r.nextInt(b.length);
                assert quickSelect(b.clone(), k) == want[k - 1];
            }
        }
    }
}
