import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Random;

public class HeapDemo {

    /** 小顶堆：a[0..size) 里每个父节点都 <= 自己的孩子 */
    static class MinHeap {
        int[] a = new int[8];
        int size;

        void push(int x) {
            if (size == a.length) a = Arrays.copyOf(a, size * 2);
            a[size] = x;
            siftUp(size++);
        }

        int pop() {
            if (size == 0) throw new NoSuchElementException();
            int top = a[0];
            a[0] = a[--size];
            siftDown(0);
            return top;
        }

        void siftUp(int i) {
            int x = a[i];
            while (i > 0) {
                int parent = (i - 1) / 2;
                if (a[parent] <= x) break;
                a[i] = a[parent];
                i = parent;
            }
            a[i] = x;
        }

        void siftDown(int i) {
            int x = a[i];
            while (2 * i + 1 < size) {
                int child = 2 * i + 1;
                if (child + 1 < size && a[child + 1] < a[child]) child++;
                if (x <= a[child]) break;
                a[i] = a[child];
                i = child;
            }
            a[i] = x;
        }
    }

    static long moves;                       // 统计 siftDown 里元素下沉的层数

    /** 大顶堆的下沉，只看 a[0..size) */
    static void siftDown(int[] a, int i, int size) {
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;
            if (child + 1 < size && a[child + 1] > a[child]) child++;
            if (a[i] >= a[child]) return;
            swap(a, i, child);
            moves++;
            i = child;
        }
    }

    static void buildHeap(int[] a) {
        for (int i = a.length / 2 - 1; i >= 0; i--) siftDown(a, i, a.length);
    }

    static void heapSort(int[] a) {
        buildHeap(a);
        for (int end = a.length - 1; end > 0; end--) {
            swap(a, 0, end);
            siftDown(a, 0, end);
        }
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    static int heapWrites;                   // 统计 topK 里进入堆的元素个数

    /** 最大的 k 个数，返回的小顶堆堆顶就是第 k 大 */
    static PriorityQueue<Integer> topK(int[] nums, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>(k);
        for (int x : nums) {
            if (heap.size() < k) {
                heap.offer(x);
                heapWrites++;
            } else if (x > heap.peek()) {
                heap.poll();
                heap.offer(x);
                heapWrites++;
            }
        }
        return heap;
    }

    static class MedianFinder {
        PriorityQueue<Integer> lo = new PriorityQueue<>(Collections.reverseOrder());
        PriorityQueue<Integer> hi = new PriorityQueue<>();

        void add(int x) {
            lo.offer(x);
            hi.offer(lo.poll());
            if (hi.size() > lo.size()) lo.offer(hi.poll());
        }

        double median() {
            if (lo.size() > hi.size()) return lo.peek();
            return ((long) lo.peek() + hi.peek()) / 2.0;
        }
    }

    static void eq(String actual, String expected) {
        assert actual.equals(expected) : "actual: " + actual;
    }

    static String sorted(PriorityQueue<Integer> q) {
        List<Integer> list = new ArrayList<>(q);
        Collections.sort(list);
        return list.toString();
    }

    static String show(MinHeap h) {
        return Arrays.toString(Arrays.copyOf(h.a, h.size));
    }

    static boolean isMaxHeap(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[(i - 1) / 2] < a[i]) return false;
        return true;
    }

    public static void main(String[] args) {
        // 图 1、图 2：插入 1，再弹出堆顶
        MinHeap h = new MinHeap();
        for (int x : new int[]{2, 4, 3, 9, 5, 8, 7}) h.push(x);
        eq(show(h), "[2, 4, 3, 9, 5, 8, 7]");
        h.push(1);
        eq(show(h), "[1, 2, 3, 4, 5, 8, 7, 9]");
        assert h.pop() == 1;
        eq(show(h), "[2, 4, 3, 9, 5, 8, 7]");

        // 建堆：每个 i 下沉之后的数组
        int[] a = {4, 10, 3, 5, 1, 8, 7};
        moves = 0;
        siftDown(a, 2, 7);
        eq(Arrays.toString(a), "[4, 10, 8, 5, 1, 3, 7]");
        siftDown(a, 1, 7);
        eq(Arrays.toString(a), "[4, 10, 8, 5, 1, 3, 7]");
        siftDown(a, 0, 7);
        eq(Arrays.toString(a), "[10, 5, 8, 4, 1, 3, 7]");
        assert moves == 3;

        // 反例：从 0 往后下沉，建不成堆
        int[] wrong = {1, 2, 3, 4, 5, 6, 7};
        for (int i = 0; i < 3; i++) siftDown(wrong, i, 7);
        eq(Arrays.toString(wrong), "[3, 5, 7, 4, 2, 6, 1]");
        assert !isMaxHeap(wrong);

        // 堆排序：每一趟之后的数组
        String[] pass = {
            "[8, 5, 7, 4, 1, 3, 10]", "[7, 5, 3, 4, 1, 8, 10]", "[5, 4, 3, 1, 7, 8, 10]",
            "[4, 1, 3, 5, 7, 8, 10]", "[3, 1, 4, 5, 7, 8, 10]", "[1, 3, 4, 5, 7, 8, 10]"};
        for (int end = 6, p = 0; end > 0; end--, p++) {
            swap(a, 0, end);
            siftDown(a, 0, end);
            eq(Arrays.toString(a), pass[p]);
        }

        // 建堆的上限：满二叉树 n = 2^k - 1 时，各节点高度之和 = n - k；逐个插入最坏是深度之和
        int k20 = 20, n20 = (1 << k20) - 1;
        long heights = 0, depths = 0;
        for (int d = 0; d < k20; d++) {
            heights += (long) (k20 - 1 - d) << d;
            depths += (long) d << d;
        }
        assert heights == n20 - k20 && heights == 1_048_555;
        assert depths == 18_874_370;
        int[] asc = new int[n20];
        for (int i = 0; i < n20; i++) asc[i] = i;
        moves = 0;
        buildHeap(asc);
        assert isMaxHeap(asc) && moves <= heights : moves;

        // topK 逐步
        int[] nums = {7, 2, 9, 4, 11, 5, 8};
        String[] heapAfter = {"[7]", "[2, 7]", "[2, 7, 9]", "[4, 7, 9]", "[7, 9, 11]", "[7, 9, 11]", "[8, 9, 11]"};
        for (int i = 0; i < nums.length; i++) eq(sorted(topK(Arrays.copyOf(nums, i + 1), 3)), heapAfter[i]);
        assert topK(nums, 3).peek() == 8;

        // 随机顺序的 100 万个数取前 100，只有约 1000 个数进过堆（期望 1020）
        Random r = new Random(42);
        int[] big = r.ints(1_000_000).toArray();
        heapWrites = 0;
        int kth = topK(big, 100).peek();
        assert heapWrites > 850 && heapWrites < 1200 : heapWrites;
        Arrays.sort(big);
        assert kth == big[big.length - 100];
        double expect = 100;
        for (int i = 101; i <= 1_000_000; i++) expect += 100.0 / i;
        assert Math.round(expect) == 1021 || Math.round(expect) == 1020 : expect;

        // 中位数逐步
        MedianFinder mf = new MedianFinder();
        int[] stream = {5, 2, 8, 1, 9, 3};
        String[] los = {"[5]", "[2]", "[2, 5]", "[1, 2]", "[1, 2, 5]", "[1, 2, 3]"};
        String[] his = {"[]", "[5]", "[8]", "[5, 8]", "[8, 9]", "[5, 8, 9]"};
        double[] med = {5, 3.5, 5, 3.5, 5, 4};
        for (int i = 0; i < stream.length; i++) {
            mf.add(stream[i]);
            eq(sorted(mf.lo), los[i]);
            eq(sorted(mf.hi), his[i]);
            assert mf.median() == med[i];
        }

        eq(mf.lo + " " + mf.hi, "[3, 1, 2] [5, 9, 8]");

        // PriorityQueue：遍历顺序不是有序的
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : new int[]{5, 3, 8, 1, 4}) pq.offer(x);
        eq(pq.toString(), "[1, 3, 8, 5, 4]");
        StringBuilder polled = new StringBuilder();
        while (!pq.isEmpty()) polled.append(pq.poll()).append(' ');
        eq(polled.toString(), "1 3 4 5 8 ");

        // 比较器减法溢出
        PriorityQueue<Integer> bad = new PriorityQueue<>((x, y) -> x - y);
        bad.offer(2_000_000_000);
        bad.offer(-2_000_000_000);
        assert bad.peek() == 2_000_000_000;
        assert 2_000_000_000 - (-2_000_000_000) == -294_967_296;
        PriorityQueue<Integer> good = new PriorityQueue<>(Integer::compare);
        good.offer(2_000_000_000);
        good.offer(-2_000_000_000);
        assert good.peek() == -2_000_000_000;

        // 入堆后修改优先级，堆不会自动调整
        PriorityQueue<int[]> tasks = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));
        int[] t1 = {1}, t2 = {2};
        tasks.offer(t1);
        tasks.offer(t2);
        t1[0] = 9;
        assert tasks.peek() == t1;

        // 随机对拍
        for (int t = 0; t < 3000; t++) {
            int[] b = r.ints(r.nextInt(30), -20, 20).toArray();
            int[] want = b.clone();
            Arrays.sort(want);
            int[] got = b.clone();
            heapSort(got);
            assert Arrays.equals(got, want);
            MinHeap mh = new MinHeap();
            PriorityQueue<Integer> jdk = new PriorityQueue<>();
            MedianFinder m = new MedianFinder();
            for (int i = 0; i < b.length; i++) {
                mh.push(b[i]);
                jdk.offer(b[i]);
                if (r.nextInt(4) == 0) assert mh.pop() == jdk.poll();
                m.add(b[i]);
                int[] pre = Arrays.copyOf(b, i + 1);
                Arrays.sort(pre);
                assert m.median() == (pre[i / 2] + pre[(i + 1) / 2]) / 2.0;
            }
            while (mh.size > 0) assert mh.pop() == jdk.poll();
            assert jdk.isEmpty();
        }
    }
}
