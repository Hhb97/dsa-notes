import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ArrayDemo {

    /** 一维数组元素地址：首元素地址 + 下标 × 元素大小 */
    static long address(long base, int index, int elementSize) {
        return base + (long) index * elementSize;
    }

    /** 在 index 处插入，a 的前 size 个位置有效；返回搬动的元素个数 */
    static int insert(int[] a, int size, int index, int value) {
        int moved = 0;
        for (int j = size; j > index; j--) {
            a[j] = a[j - 1];
            moved++;
        }
        a[index] = value;
        return moved;
    }

    /** 反例：从前往后搬，会把 a[index] 一路复制下去 */
    static void insertWrong(int[] a, int size, int index, int value) {
        for (int j = index; j < size; j++) a[j + 1] = a[j];
        a[index] = value;
    }

    /** 删除 index 处的元素；返回搬动的元素个数 */
    static int delete(int[] a, int size, int index) {
        int moved = 0;
        for (int j = index; j < size - 1; j++) {
            a[j] = a[j + 1];
            moved++;
        }
        return moved;
    }

    /** 最小可用的动态数组，扩容规则与 ArrayList 一样是 1.5 倍 */
    static class IntList {
        int[] data = new int[10];
        int size;
        long copied;                              // 统计扩容一共复制了多少个元素

        void add(int value) {
            if (size == data.length) {
                copied += size;
                data = Arrays.copyOf(data, data.length + (data.length >> 1));
            }
            data[size++] = value;
        }

        int get(int index) {
            if (index < 0 || index >= size) throw new IndexOutOfBoundsException("index " + index);
            return data[index];
        }
    }

    /** 从容量 10 开始追加 n 个元素：返回 {扩容次数, 复制总数, 最终容量} */
    static long[] growthCost(int n, String rule) {
        long capacity = 10, copied = 0, times = 0;
        while (capacity < n) {
            copied += capacity;
            times++;
            capacity = switch (rule) {
                case "1.5x" -> capacity + (capacity >> 1);
                case "2x" -> capacity * 2;
                default -> capacity + 10;
            };
        }
        return new long[]{times, copied, capacity};
    }

    /** 容量减半的时机不对会抖动：在满 / 不满之间交替 add、remove，返回复制总数 */
    static long shrinkThrash(int capacity, int rounds, int shrinkWhenOneOver) {
        int size = capacity;
        long copied = 0;
        for (int i = 0; i < rounds; i++) {
            if (size == capacity) {
                copied += size;
                capacity *= 2;
            }
            size++;
            size--;
            if (size <= capacity / shrinkWhenOneOver) {
                copied += size;
                capacity /= 2;
            }
        }
        return copied;
    }

    /** 原地删除所有等于 val 的元素，返回剩余长度，保持相对顺序 */
    static int removeElement(int[] a, int val) {
        int write = 0;
        for (int read = 0; read < a.length; read++) {
            if (a[read] != val) a[write++] = a[read];
        }
        return write;
    }

    /** 整体右移 k 位：三次反转 */
    static void rotate(int[] a, int k) {
        int n = a.length;
        if (n == 0) return;
        k %= n;
        reverse(a, 0, n - 1);
        reverse(a, 0, k - 1);
        reverse(a, k, n - 1);
    }

    static void reverse(int[] a, int i, int j) {
        while (i < j) swap(a, i++, j--);
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    /** 荷兰国旗：只含 0、1、2 的数组一趟排好 */
    static void sortColors(int[] a) {
        int lt = 0, i = 0, gt = a.length - 1;
        while (i <= gt) {
            if (a[i] == 0) swap(a, lt++, i++);
            else if (a[i] == 2) swap(a, i, gt--);
            else i++;
        }
    }

    /** 反例：换到右边之后也 i++，换回来的元素没检查就跳过了 */
    static void sortColorsWrong(int[] a) {
        int lt = 0, i = 0, gt = a.length - 1;
        while (i <= gt) {
            if (a[i] == 0) swap(a, lt++, i++);
            else if (a[i] == 2) swap(a, i++, gt--);
            else i++;
        }
    }

    static long sumByRow(int[][] m) {
        long sum = 0;
        for (int r = 0; r < m.length; r++)
            for (int c = 0; c < m[r].length; c++) sum += m[r][c];
        return sum;
    }

    static long sumByColumn(int[][] m) {
        long sum = 0;
        for (int c = 0; c < m[0].length; c++)
            for (int r = 0; r < m.length; r++) sum += m[r][c];
        return sum;
    }

    /** 模拟 32 KB、64 字节缓存行、全相联 LRU 的缓存，统计遍历 n×n 的 int 矩阵的未命中次数 */
    static int cacheMisses(int n, boolean byRow) {
        int lines = 32 * 1024 / 64;
        Map<Integer, Boolean> lru = new LinkedHashMap<>(1024, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, Boolean> e) {
                return size() > lines;
            }
        };
        int misses = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int r = byRow ? i : j, c = byRow ? j : i;
                int line = (int) (address(0, r * n + c, 4) / 64);
                if (lru.get(line) == null) {
                    misses++;
                    lru.put(line, true);
                }
            }
        }
        return misses;
    }

    static void removeTwosWrong(List<Integer> list) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == 2) list.remove(i);
        }
    }

    public static void main(String[] args) {
        // 地址公式
        assert address(0x1000, 0, 4) == 0x1000 && address(0x1000, 5, 4) == 0x1014;
        assert address(0x1000, 2 * 4 + 3, 4) == 0x102C;

        // 插入与删除
        int[] a = {3, 7, 1, 8, 5, 0};
        assert insert(a, 5, 2, 9) == 3 && Arrays.equals(a, new int[]{3, 7, 9, 1, 8, 5});
        assert delete(a, 6, 2) == 3 && Arrays.equals(Arrays.copyOf(a, 5), new int[]{3, 7, 1, 8, 5});
        int[] w = {3, 7, 1, 8, 5, 0};
        insertWrong(w, 5, 2, 9);
        assert Arrays.equals(w, new int[]{3, 7, 9, 1, 1, 1});
        int insertTotal = 0, deleteTotal = 0;
        for (int i = 0; i <= 5; i++) insertTotal += insert(new int[6], 5, i, 0);
        for (int i = 0; i < 5; i++) deleteTotal += delete(new int[5], 5, i);
        assert insertTotal == 15 && deleteTotal == 10;      // 平均 15/6 = 2.5，10/5 = 2

        // 扩容
        IntList list = new IntList();
        List<Integer> capacities = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            list.add(i);
            if (capacities.isEmpty() || capacities.get(capacities.size() - 1) != list.data.length)
                capacities.add(list.data.length);
        }
        assert capacities.equals(List.of(10, 15, 22, 33, 49, 73, 109));
        assert list.copied == 10 + 15 + 22 + 33 + 49 + 73 && list.copied == 202 && list.get(99) == 99;
        assert Arrays.equals(growthCost(100, "1.5x"), new long[]{6, 202, 109});
        assert Arrays.equals(growthCost(100, "2x"), new long[]{4, 150, 160});
        assert Arrays.equals(growthCost(100, "+10"), new long[]{9, 450, 100});
        assert Arrays.equals(growthCost(1_000_000, "1.5x"), new long[]{29, 2_430_972, 1_215_487});
        assert Arrays.equals(growthCost(1_000_000, "2x"), new long[]{17, 1_310_710, 1_310_720});
        assert Arrays.equals(growthCost(1_000_000, "+10"), new long[]{99_999, 49_999_500_000L, 1_000_000});
        for (int n = 11; n < 20_000; n++) {
            assert growthCost(n, "2x")[1] < 2L * n && growthCost(n, "1.5x")[1] < 3L * n;
        }
        assert shrinkThrash(1024, 1000, 2) == 2_048_000 && shrinkThrash(1024, 1000, 4) == 1024;

        // 原地技巧
        int[] e = {3, 2, 2, 3, 4};
        assert removeElement(e, 3) == 3 && Arrays.equals(Arrays.copyOf(e, 3), new int[]{2, 2, 4});
        int[] s = {1, 2, 3, 4, 5, 6, 7};
        reverse(s, 0, 6);
        assert Arrays.equals(s, new int[]{7, 6, 5, 4, 3, 2, 1});
        reverse(s, 0, 2);
        assert Arrays.equals(s, new int[]{5, 6, 7, 4, 3, 2, 1});
        reverse(s, 3, 6);
        assert Arrays.equals(s, new int[]{5, 6, 7, 1, 2, 3, 4});
        int[] colors = {2, 0, 2, 1, 1, 0};
        sortColors(colors);
        assert Arrays.equals(colors, new int[]{0, 0, 1, 1, 2, 2});
        int[] bad = {1, 2, 0};
        sortColorsWrong(bad);
        assert Arrays.equals(bad, new int[]{1, 0, 2});
        assert traceColors(new int[]{2, 0, 2, 1, 1, 0}).equals(List.of(
                "0 0 5 [0, 0, 2, 1, 1, 2]", "0 0 4 [0, 0, 2, 1, 1, 2]", "1 1 4 [0, 0, 2, 1, 1, 2]",
                "2 2 4 [0, 0, 1, 1, 2, 2]", "2 2 3 [0, 0, 1, 1, 2, 2]", "2 3 3 [0, 0, 1, 1, 2, 2]"));

        // 二维遍历与缓存
        int[][] m = new int[64][48];
        long expect = 0;
        for (int r = 0; r < 64; r++) for (int c = 0; c < 48; c++) expect += m[r][c] = r * 31 + c;
        assert sumByRow(m) == expect && sumByColumn(m) == expect;
        assert cacheMisses(1024, true) == 65_536 && cacheMisses(1024, false) == 1_048_576;

        // 常见坑
        List<Integer> l1 = new ArrayList<>(List.of(1, 2, 2, 3));
        removeTwosWrong(l1);
        assert l1.equals(List.of(1, 2, 3));
        List<Integer> l2 = new ArrayList<>(List.of(1, 2, 2, 3));
        l2.removeIf(x -> x == 2);
        assert l2.equals(List.of(1, 3));
        List<Integer> l3 = new ArrayList<>(List.of(5, 1, 7));
        l3.remove(1);
        assert l3.equals(List.of(5, 7));
        List<Integer> l4 = new ArrayList<>(List.of(5, 1, 7));
        l4.remove(Integer.valueOf(7));
        assert l4.equals(List.of(5, 1));
        assert Arrays.asList(new int[]{1, 2, 3}).size() == 1;
        int[][] grid = new int[2][];
        Arrays.fill(grid, new int[3]);
        grid[0][0] = 9;
        assert grid[1][0] == 9;

        // 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 20_000; t++) {
            int n = r.nextInt(10);
            int[] b = r.ints(n, 0, 3).toArray();
            int[] sorted = b.clone(), mine = b.clone();
            Arrays.sort(sorted);
            sortColors(mine);
            assert Arrays.equals(mine, sorted);

            int k = r.nextInt(15);
            int[] rotated = b.clone(), naive = new int[n];
            for (int i = 0; i < n; i++) naive[(i + k) % n] = b[i];
            rotate(rotated, k);
            assert Arrays.equals(rotated, naive);

            int[] kept = b.clone();
            int len = removeElement(kept, 1);
            assert Arrays.equals(Arrays.copyOf(kept, len), Arrays.stream(b).filter(x -> x != 1).toArray());

            List<Integer> jdk = new ArrayList<>();
            int[] buf = new int[12];
            int size = 0;
            for (int op = 0; op < 12; op++) {
                if (size > 0 && r.nextInt(3) == 0) {
                    int idx = r.nextInt(size);
                    assert delete(buf, size, idx) == size - 1 - idx;
                    size--;
                    jdk.remove(idx);
                } else {
                    int idx = r.nextInt(size + 1), v = r.nextInt(100);
                    assert insert(buf, size, idx, v) == size - idx;
                    size++;
                    jdk.add(idx, v);
                }
                assert size == jdk.size();
                for (int i = 0; i < size; i++) assert buf[i] == jdk.get(i);
            }
        }
    }

    /** 每一步记录「处理前的 lt i gt」与「处理后的数组」 */
    static List<String> traceColors(int[] a) {
        List<String> steps = new ArrayList<>();
        int lt = 0, i = 0, gt = a.length - 1;
        while (i <= gt) {
            String before = lt + " " + i + " " + gt + " ";
            if (a[i] == 0) swap(a, lt++, i++);
            else if (a[i] == 2) swap(a, i, gt--);
            else i++;
            steps.add(before + Arrays.toString(a));
        }
        return steps;
    }
}
