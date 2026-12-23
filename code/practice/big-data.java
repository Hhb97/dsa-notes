import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

public class BigDataDemo {

    // ---------- 位图 ----------

    static class Bitmap {
        final long[] words;

        Bitmap(long bits) {
            words = new long[(int) ((bits + 63) >>> 6)];       // 每个 long 存 64 位
        }

        void set(long i) {
            words[(int) (i >>> 6)] |= 1L << (i & 63);          // i / 64 是第几个 long，i % 64 是第几位
        }

        boolean get(long i) {
            return (words[(int) (i >>> 6)] >>> (i & 63) & 1) == 1;
        }

        void clear(long i) {
            words[(int) (i >>> 6)] &= ~(1L << (i & 63));
        }
    }

    /** 错误：写成 1 << i，int 移位只看低 5 位 */
    static long maskWrong(int i) {
        return 1 << i;
    }

    /** 2-bit 位图找只出现一次的数：00 没见过，01 一次，10 多次 */
    static List<Integer> onlyOnce(int[] a, int range) {
        Bitmap lo = new Bitmap(range), hi = new Bitmap(range);
        for (int v : a) {
            if (hi.get(v)) continue;
            if (lo.get(v)) {
                lo.clear(v);
                hi.set(v);
            } else lo.set(v);
        }
        List<Integer> out = new ArrayList<>();
        for (int v = 0; v < range; v++) if (lo.get(v)) out.add(v);
        return out;
    }

    // ---------- 布隆过滤器 ----------

    static long bloomBits(long n, double p) {
        return (long) Math.ceil(-n * Math.log(p) / (Math.log(2) * Math.log(2)));
    }

    static int bloomHashes(long n, long m) {
        return Math.max(1, (int) Math.round((double) m / n * Math.log(2)));
    }

    static double bloomFpr(long n, long m, int k) {
        return Math.pow(1 - Math.exp(-(double) k * n / m), k);
    }

    static class BloomFilter {
        final long m;
        final int k;
        final Bitmap bits;

        BloomFilter(long n, double p) {
            this(bloomBits(n, p), bloomHashes(n, bloomBits(n, p)));
        }

        BloomFilter(long m, int k) {
            this.m = m;
            this.k = k;
            bits = new Bitmap(m);
        }

        /** 双重哈希：两个 64 位哈希线性组合出第 i 个位置，不必真写 k 个哈希函数 */
        long index(long key, int i) {
            long h1 = mix(key), h2 = mix(h1);
            return Math.floorMod(h1 + i * h2, m);
        }

        void add(long key) {
            for (int i = 0; i < k; i++) bits.set(index(key, i));
        }

        boolean mightContain(long key) {
            for (int i = 0; i < k; i++) {
                if (!bits.get(index(key, i))) return false;    // 有一位是 0，一定没加过
            }
            return true;                                       // 全是 1，只能说「可能加过」
        }
    }

    /** 计数版：每个位置一个计数器（这里用 byte，工程上常用 4 bit） */
    static class CountingBloom {
        final BloomFilter base;
        final byte[] count;

        CountingBloom(long n, double p) {
            base = new BloomFilter(n, p);
            count = new byte[(int) base.m];
        }

        void add(long key) {
            for (int i = 0; i < base.k; i++) {
                int x = (int) base.index(key, i);
                if (count[x] < Byte.MAX_VALUE) count[x]++;
            }
        }

        /** 只能删确实加过的 key，否则会把别人的计数减掉 */
        void remove(long key) {
            for (int i = 0; i < base.k; i++) {
                int x = (int) base.index(key, i);
                if (count[x] > 0 && count[x] < Byte.MAX_VALUE) count[x]--;
            }
        }

        boolean mightContain(long key) {
            for (int i = 0; i < base.k; i++) if (count[(int) base.index(key, i)] == 0) return false;
            return true;
        }
    }

    /** SplitMix64 的混合函数，把相邻整数打散 */
    static long mix(long x) {
        x += 0x9E3779B97F4A7C15L;
        x = (x ^ x >>> 30) * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
        return x ^ x >>> 31;
    }

    // ---------- TopK ----------

    static long replaced;

    static int[] topKHeap(int[] a, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>();   // 小顶堆：堆顶是当前第 k 大
        for (int v : a) {
            if (heap.size() < k) heap.add(v);
            else if (v > heap.peek()) {
                heap.poll();
                heap.add(v);
                replaced++;
            }
        }
        return heap.stream().mapToInt(i -> i).sorted().toArray();
    }

    /** 三路划分的快速选择；会打乱 a，平均 O(n) */
    static int[] topKPartition(int[] a, int k, Random r) {
        int lo = 0, hi = a.length - 1, target = a.length - k;
        while (lo < hi) {
            int pivot = a[lo + r.nextInt(hi - lo + 1)];
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (target < lt) hi = lt - 1;
            else if (target > gt) lo = gt + 1;
            else break;                                        // target 落在等于 pivot 的一段
        }
        int[] top = Arrays.copyOfRange(a, target, a.length);
        Arrays.sort(top);
        return top;
    }

    static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    // ---------- 哈希分片 ----------

    /** 每个分片单独计数取前 k，再合并：同一个 key 只会落在一个分片 */
    static List<Integer> topKByPartition(int[] a, int parts, int k) {
        List<List<Integer>> files = new ArrayList<>();
        for (int i = 0; i < parts; i++) files.add(new ArrayList<>());
        for (int v : a) files.get(Math.floorMod(mix(v), parts)).add(v);
        PriorityQueue<int[]> heap = new PriorityQueue<>(BigDataDemo::byCount);   // {key, 次数}
        for (List<Integer> file : files) {
            Map<Integer, Integer> count = new HashMap<>();     // 一次只有一个分片在内存里
            for (int v : file) count.merge(v, 1, Integer::sum);
            count.forEach((key, c) -> {
                heap.add(new int[]{key, c});
                if (heap.size() > k) heap.poll();
            });
        }
        List<Integer> out = new ArrayList<>();
        while (!heap.isEmpty()) out.add(0, heap.poll()[0]);
        return out;
    }

    static int byCount(int[] x, int[] y) {
        return x[1] != y[1] ? Integer.compare(x[1], y[1]) : Integer.compare(y[0], x[0]);
    }

    // ---------- 外部排序 ----------

    static int mergePasses;

    static List<int[]> makeRuns(int[] a, int memory) {
        List<int[]> runs = new ArrayList<>();
        for (int i = 0; i < a.length; i += memory) {
            int[] run = Arrays.copyOfRange(a, i, Math.min(a.length, i + memory));
            Arrays.sort(run);                                  // 内存装得下一段，段内排好写回磁盘
            runs.add(run);
        }
        return runs;
    }

    static int[] externalSort(int[] a, int memory, int ways) {
        List<int[]> runs = makeRuns(a, memory);
        mergePasses = 0;
        while (runs.size() > 1) {
            List<int[]> next = new ArrayList<>();
            for (int i = 0; i < runs.size(); i += ways) {
                next.add(mergeRuns(runs.subList(i, Math.min(runs.size(), i + ways))));
            }
            runs = next;
            mergePasses++;
        }
        return runs.isEmpty() ? new int[0] : runs.get(0);
    }

    static int[] mergeRuns(List<int[]> runs) {
        PriorityQueue<int[]> heap = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));
        int total = 0;
        for (int r = 0; r < runs.size(); r++) {
            heap.add(new int[]{runs.get(r)[0], r, 0});         // {值, 来自哪一段, 段内下标}
            total += runs.get(r).length;
        }
        int[] out = new int[total];
        for (int i = 0; i < total; i++) {
            int[] top = heap.poll();
            out[i] = top[0];
            int[] run = runs.get(top[1]);
            int pos = top[2] + 1;
            if (pos < run.length) heap.add(new int[]{run[pos], top[1], pos});
        }
        return out;
    }

    static int passes(long runs, long ways) {
        int p = 0;
        for (; runs > 1; runs = (runs + ways - 1) / ways) p++;
        return p;
    }

    // ---------- HyperLogLog（简化版，没有小基数修正） ----------

    static double hyperLogLog(int from, int distinct, int bits) {
        int m = 1 << bits;
        byte[] reg = new byte[m];
        for (int x = from; x < from + distinct; x++) {
            long h = mix(x);
            int bucket = (int) (h >>> 64 - bits);              // 前 14 位选桶
            byte rank = (byte) (Long.numberOfLeadingZeros(h << bits) + 1);   // 剩下的位里第一个 1 的位置
            if (rank > reg[bucket]) reg[bucket] = rank;
        }
        double sum = 0;
        for (byte b : reg) sum += Math.pow(2, -b);
        return 0.7213 / (1 + 1.079 / m) * m * m / sum;
    }

    public static void main(String[] args) {
        // 位图
        assert (1L << 32) / 8 == 512L * 1024 * 1024;
        assert 4_000_000_000L * 4 == 16_000_000_000L && 4_000_000_000L / 8 == 500_000_000L;
        Bitmap b = new Bitmap(100);
        assert b.words.length == 2;
        b.set(3);
        b.set(70);
        assert b.words[0] == 8 && b.words[1] == 64 && b.get(70) && !b.get(69);
        b.clear(70);
        assert !b.get(70);
        assert maskWrong(35) == 8 && 1L << 35 == 34_359_738_368L;
        int neg = -1;
        assert (neg & 0xFFFFFFFFL) == 4_294_967_295L;
        assert onlyOnce(new int[]{5, 2, 5, 7, 2, 5, 9}, 10).equals(List.of(7, 9));

        // 布隆过滤器：公式
        assert bloomBits(100_000, 0.01) == 958_506 && bloomHashes(100_000, 958_506) == 7;
        assert bloomBits(1_000_000_000L, 0.01) == 9_585_058_378L : bloomBits(1_000_000_000L, 0.01);
        assert bloomBits(1_000_000_000L, 0.001) == 14_377_587_567L : bloomBits(1_000_000_000L, 0.001);
        assert bloomHashes(1_000_000_000L, 14_377_587_567L) == 10;
        assert Math.round(bloomFpr(100_000, 958_506, 7) * 10_000) == 100;      // 1.00%
        assert Math.round(bloomFpr(200_000, 958_506, 7) * 10_000) == 1575;     // 15.75%

        // 布隆过滤器：实测。加入 0 ~ 99999，查询 100 万个没加过的数
        BloomFilter bf = new BloomFilter(100_000, 0.01);
        for (int i = 0; i < 100_000; i++) bf.add(i);
        for (int i = 0; i < 100_000; i++) assert bf.mightContain(i);        // 没有假阴性
        assert falsePositives(bf) == 9944;                                  // 0.99%
        for (int i = 100_000; i < 200_000; i++) bf.add(i);                  // 超量一倍
        assert falsePositives(bf) == 157_394;                               // 15.74%

        // 图里的小例子：16 位、3 个哈希，加入 2 和 7
        BloomFilter tiny = new BloomFilter(16L, 3);
        tiny.add(2);
        tiny.add(7);
        assert positions(tiny, 2).equals("14 2 6") && positions(tiny, 7).equals("7 12 1");
        assert positions(tiny, 3).equals("13 4 11") && !tiny.mightContain(3);
        assert positions(tiny, 8).equals("6 12 2") && tiny.mightContain(8);  // 假阳性

        // 直接清位会误删别人
        BloomFilter del = new BloomFilter(1000, 0.01);
        for (int i = 0; i < 1000; i++) del.add(i);
        for (int i = 0; i < del.k; i++) del.bits.clear(del.index(0, i));    // 错误地「删除」0
        int lost = 0;
        for (int i = 1; i < 1000; i++) if (!del.mightContain(i)) lost++;
        assert lost == 7;                                                   // 7 个数凭空「消失」
        CountingBloom cb = new CountingBloom(1000, 0.01);
        for (int i = 0; i < 1000; i++) cb.add(i);
        for (int i = 0; i < 500; i++) cb.remove(i);
        for (int i = 500; i < 1000; i++) assert cb.mightContain(i);
        int still = 0;
        for (int i = 0; i < 500; i++) if (cb.mightContain(i)) still++;
        assert still == 0;

        // TopK
        Random r = new Random(42);
        int[] big = r.ints(1_000_000).toArray();
        int[] sorted = big.clone();
        Arrays.sort(sorted);
        int[] expect = Arrays.copyOfRange(sorted, sorted.length - 100, sorted.length);
        replaced = 0;
        assert Arrays.equals(topKHeap(big, 100), expect);
        assert replaced == 897;                                 // 期望约 k·ln(n/k) = 921
        assert Arrays.equals(topKPartition(big.clone(), 100, r), expect);
        assert Arrays.equals(topKHeap(new int[]{5, 1, 9, 3, 7, 8}, 3), new int[]{7, 8, 9});

        // 外部排序
        int[] a = {8, 3, 11, 5, 1, 9, 12, 2, 7, 10, 4, 6};
        assert Arrays.deepToString(makeRuns(a, 3).toArray())
                .equals("[[3, 8, 11], [1, 5, 9], [2, 7, 12], [4, 6, 10]]");
        int[] want = a.clone();
        Arrays.sort(want);
        assert Arrays.equals(externalSort(a, 3, 2), want) && mergePasses == 2;
        assert Arrays.equals(externalSort(a, 3, 4), want) && mergePasses == 1;
        assert passes(100, 2) == 7 && passes(100, 10) == 2 && passes(100, 100) == 1;
        assert passes(10_000, 100) == 2;

        // HyperLogLog
        double worst = 0, square = 0;                      // 20 批互不相同的数，每批 100 万个
        for (int i = 0; i < 20; i++) {
            double err = hyperLogLog(i * 1_000_000, 1_000_000, 14) / 1_000_000 - 1;
            worst = Math.max(worst, Math.abs(err));
            square += err * err;
        }
        assert Math.round(worst * 10_000) == 227 && Math.round(Math.sqrt(square / 20) * 10_000) == 87;
        assert Math.abs(1.04 / Math.sqrt(16384) - 0.008125) < 1e-12 && 16384 * 6 / 8 == 12 * 1024;

        // 随机对拍
        for (int t = 0; t < 2000; t++) {
            int n = r.nextInt(30) + 1, k = r.nextInt(n) + 1;
            int[] v = r.ints(n, 0, 15).toArray();
            int[] s = v.clone();
            Arrays.sort(s);
            int[] top = Arrays.copyOfRange(s, n - k, n);
            assert Arrays.equals(topKHeap(v, k), top) && Arrays.equals(topKPartition(v.clone(), k, r), top);
            assert Arrays.equals(externalSort(v, r.nextInt(5) + 1, r.nextInt(4) + 2), s);
            Map<Integer, Integer> count = new HashMap<>();
            for (int x : v) count.merge(x, 1, Integer::sum);
            List<Integer> once = count.keySet().stream().filter(x -> count.get(x) == 1).sorted().toList();
            assert onlyOnce(v, 15).equals(once);
            List<Integer> hot = count.keySet().stream()
                    .sorted((x, y) -> count.get(x).equals(count.get(y)) ? x - y : count.get(y) - count.get(x))
                    .limit(3).toList();
            assert topKByPartition(v, 4, 3).equals(hot);
        }
    }

    static String positions(BloomFilter f, long key) {
        return f.index(key, 0) + " " + f.index(key, 1) + " " + f.index(key, 2);
    }

    static int falsePositives(BloomFilter bf) {
        int fp = 0;
        for (int i = 0; i < 1_000_000; i++) if (bf.mightContain(1_000_000_000L + i)) fp++;
        return fp;
    }
}
