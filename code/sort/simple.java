import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class SimpleSortDemo {

    static long comparisons, moves;          // 每次排序前清零
    static List<String> trace = new ArrayList<>();

    static void bubbleSort(int[] a) {
        for (int end = a.length - 1; end > 0; end--) {
            boolean swapped = false;
            for (int j = 0; j < end; j++) {
                comparisons++;
                if (a[j] > a[j + 1]) {
                    swap(a, j, j + 1);
                    swapped = true;
                }
            }
            trace.add(Arrays.toString(a));
            if (!swapped) return;
        }
    }

    static void selectionSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                comparisons++;
                if (a[j] < a[min]) min = j;
            }
            if (min != i) swap(a, i, min);
            trace.add(Arrays.toString(a));
        }
    }

    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int x = a[i], j = i - 1;
            while (j >= 0 && a[j] > x) {
                a[j + 1] = a[j];
                moves++;
                j--;
            }
            a[j + 1] = x;
            trace.add(Arrays.toString(a));
        }
    }

    static void shellSort(int[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < a.length; i++) {
                int x = a[i], j = i - gap;
                while (j >= 0 && a[j] > x) {
                    a[j + gap] = a[j];
                    moves++;
                    j -= gap;
                }
                a[j + gap] = x;
            }
            trace.add(Arrays.toString(a) + " moves=" + moves);
        }
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
        moves++;                             // 冒泡、选择：统计交换次数
    }

    static long inversions(int[] a) {
        long c = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                if (a[i] > a[j]) c++;
        return c;
    }

    /** 带标签的记录，只按 key 比较，用来观察稳定性 */
    record Item(int key, String tag) {
        public String toString() { return key + tag; }
    }

    static void selectionSort(Item[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) if (a[j].key < a[min].key) min = j;
            Item t = a[i];
            a[i] = a[min];
            a[min] = t;
        }
    }

    static void insertionSort(Item[] a, boolean strict) {
        for (int i = 1; i < a.length; i++) {
            Item x = a[i];
            int j = i - 1;
            while (j >= 0 && (strict ? a[j].key > x.key : a[j].key >= x.key)) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = x;
        }
    }

    static void shellSort(Item[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2)
            for (int i = gap; i < a.length; i++) {
                Item x = a[i];
                int j = i - gap;
                while (j >= 0 && a[j].key > x.key) {
                    a[j + gap] = a[j];
                    j -= gap;
                }
                a[j + gap] = x;
            }
    }

    interface Sorter { void sort(int[] a); }

    static String run(Sorter s, int... input) {
        comparisons = moves = 0;
        trace.clear();
        int[] a = input.clone();
        s.sort(a);
        int[] want = input.clone();
        Arrays.sort(want);
        assert Arrays.equals(a, want);
        return String.join("\n", trace) + "\ncmp=" + comparisons + " moves=" + moves;
    }

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual:\n" + actual;
    }

    public static void main(String[] args) {
        int[] a = {8, 6, 7, 3, 5, 1, 4, 2};
        assert inversions(a) == 23;
        eq(run(SimpleSortDemo::bubbleSort, a), String.join("\n",
            "[6, 7, 3, 5, 1, 4, 2, 8]",
            "[6, 3, 5, 1, 4, 2, 7, 8]",
            "[3, 5, 1, 4, 2, 6, 7, 8]",
            "[3, 1, 4, 2, 5, 6, 7, 8]",
            "[1, 3, 2, 4, 5, 6, 7, 8]",
            "[1, 2, 3, 4, 5, 6, 7, 8]",
            "[1, 2, 3, 4, 5, 6, 7, 8]",
            "cmp=28 moves=23"));
        eq(run(SimpleSortDemo::selectionSort, a), String.join("\n",
            "[1, 6, 7, 3, 5, 8, 4, 2]",
            "[1, 2, 7, 3, 5, 8, 4, 6]",
            "[1, 2, 3, 7, 5, 8, 4, 6]",
            "[1, 2, 3, 4, 5, 8, 7, 6]",
            "[1, 2, 3, 4, 5, 8, 7, 6]",
            "[1, 2, 3, 4, 5, 6, 7, 8]",
            "[1, 2, 3, 4, 5, 6, 7, 8]",
            "cmp=28 moves=5"));
        eq(run(SimpleSortDemo::insertionSort, a), String.join("\n",
            "[6, 8, 7, 3, 5, 1, 4, 2]",
            "[6, 7, 8, 3, 5, 1, 4, 2]",
            "[3, 6, 7, 8, 5, 1, 4, 2]",
            "[3, 5, 6, 7, 8, 1, 4, 2]",
            "[1, 3, 5, 6, 7, 8, 4, 2]",
            "[1, 3, 4, 5, 6, 7, 8, 2]",
            "[1, 2, 3, 4, 5, 6, 7, 8]",
            "cmp=0 moves=23"));
        eq(run(SimpleSortDemo::shellSort, a), String.join("\n",
            "[5, 1, 4, 2, 8, 6, 7, 3] moves=4",
            "[4, 1, 5, 2, 7, 3, 8, 6] moves=7",
            "[1, 2, 3, 4, 5, 6, 7, 8] moves=15",
            "cmp=0 moves=15"));

        // 已有序：冒泡一趟结束，插入零次移动，选择照样 28 次比较
        int[] ok = {1, 2, 3, 4, 5, 6, 7, 8};
        eq(run(SimpleSortDemo::bubbleSort, ok), "[1, 2, 3, 4, 5, 6, 7, 8]\ncmp=7 moves=0");
        assert run(SimpleSortDemo::selectionSort, ok).endsWith("cmp=28 moves=0");
        assert run(SimpleSortDemo::insertionSort, ok).endsWith("moves=0");

        // 稳定性
        Item[] in = {new Item(5, "a"), new Item(5, "b"), new Item(2, "c")};
        Item[] s = in.clone();
        selectionSort(s);
        eq(Arrays.toString(s), "[2c, 5b, 5a]");
        s = in.clone();
        insertionSort(s, true);
        eq(Arrays.toString(s), "[2c, 5a, 5b]");
        s = in.clone();
        insertionSort(s, false);              // 把 > 写成 >=：结果仍有序，但相等元素被颠倒
        eq(Arrays.toString(s), "[2c, 5b, 5a]");
        Item[] sh = {new Item(2, "a"), new Item(2, "b"), new Item(1, "c"), new Item(3, "d")};
        shellSort(sh);
        eq(Arrays.toString(sh), "[1c, 2b, 2a, 3d]");

        // 1 万个数：只交换首尾，逆序对 2n - 3；随机排列平均 n(n-1)/4
        int n = 10_000;
        int[] near = new int[n];
        for (int i = 0; i < n; i++) near[i] = i;
        near[0] = n - 1;
        near[n - 1] = 0;
        moves = 0;
        insertionQuiet(near);
        assert moves == 19_997 : moves;
        Random r = new Random(42);
        int[] rnd = shuffled(n, r);
        moves = 0;
        insertionQuiet(rnd.clone());
        assert Math.abs(moves - 24_997_500) < 500_000 : moves;
        moves = 0;
        shellQuiet(rnd.clone());
        assert moves < 300_000 : moves;       // 同一份随机数据，希尔排序不到插入排序的 1/80

        // 折半增量的坏输入：小数全在偶数位、大数全在奇数位，gap > 1 的趟全部白做
        int big = 16_384, half = big / 2;
        int[] bad = new int[big];
        for (int i = 0; i < half; i++) {
            bad[2 * i] = i;
            bad[2 * i + 1] = half + i;
        }
        moves = 0;
        shellQuiet(bad);
        assert moves == 33_550_336 && moves == (long) half * (half - 1) / 2 : moves;
        moves = 0;
        shellQuiet(shuffled(big, r));
        assert moves < 2_000_000 : moves;

        // 随机对拍，顺便验证：冒泡交换次数 = 插入移动次数 = 逆序对数
        for (int t = 0; t < 3000; t++) {
            int[] b = r.ints(r.nextInt(16), 0, 10).toArray();
            long inv = inversions(b);
            assert run(SimpleSortDemo::bubbleSort, b).endsWith("moves=" + inv);
            assert run(SimpleSortDemo::insertionSort, b).endsWith("moves=" + inv);
            run(SimpleSortDemo::selectionSort, b);
            assert moves <= Math.max(0, b.length - 1);
            run(SimpleSortDemo::shellSort, b);
        }
    }

    /** 大数组不记录每趟状态 */
    static void insertionQuiet(int[] a) { gapSort(a, 1); }

    static void shellQuiet(int[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2) gapSort(a, gap);
    }

    static void gapSort(int[] a, int gap) {
        for (int i = gap; i < a.length; i++) {
            int x = a[i], j = i - gap;
            for (; j >= 0 && a[j] > x; j -= gap) {
                a[j + gap] = a[j];
                moves++;
            }
            a[j + gap] = x;
        }
    }

    static int[] shuffled(int n, Random r) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            int j = r.nextInt(i + 1);
            a[i] = a[j];
            a[j] = i;
        }
        return a;
    }
}
