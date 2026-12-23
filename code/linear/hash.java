import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public class HashDemo {

    /** 与 JDK 8+ HashMap.hash 相同的扰动 */
    static int spread(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    static int indexFor(int hash, int capacity) {
        return hash & (capacity - 1);
    }

    /** 链地址法的哈希表，结构与 JDK 8 HashMap 的链表部分一致（不含树化） */
    static class MiniHashMap<K, V> {
        static class Node<K, V> {
            final int hash;
            final K key;
            V value;
            Node<K, V> next;

            Node(int hash, K key, V value) {
                this.hash = hash;
                this.key = key;
                this.value = value;
            }
        }

        Node<K, V>[] table;
        int size;

        @SuppressWarnings("unchecked")
        MiniHashMap(int capacity) {
            if (Integer.bitCount(capacity) != 1) throw new IllegalArgumentException("capacity 必须是 2 的幂");
            table = (Node<K, V>[]) new Node[capacity];
        }

        V get(K key) {
            int hash = spread(key);
            for (Node<K, V> e = table[indexFor(hash, table.length)]; e != null; e = e.next) {
                if (e.hash == hash && Objects.equals(e.key, key)) return e.value;
            }
            return null;
        }

        V put(K key, V value) {
            int hash = spread(key), i = indexFor(hash, table.length);
            Node<K, V> tail = null;
            for (Node<K, V> e = table[i]; e != null; e = e.next) {
                if (e.hash == hash && Objects.equals(e.key, key)) {
                    V old = e.value;
                    e.value = value;
                    return old;
                }
                tail = e;
            }
            Node<K, V> node = new Node<>(hash, key, value);
            if (tail == null) table[i] = node;
            else tail.next = node;
            if (++size > table.length * 3 / 4) resize();
            return null;
        }

        V remove(K key) {
            int hash = spread(key), i = indexFor(hash, table.length);
            Node<K, V> prev = null;
            for (Node<K, V> e = table[i]; e != null; prev = e, e = e.next) {
                if (e.hash == hash && Objects.equals(e.key, key)) {
                    if (prev == null) table[i] = e.next;
                    else prev.next = e.next;
                    size--;
                    return e.value;
                }
            }
            return null;
        }

        @SuppressWarnings("unchecked")
        void resize() {
            Node<K, V>[] old = table;
            int oldCap = old.length;
            table = (Node<K, V>[]) new Node[oldCap * 2];
            for (int j = 0; j < oldCap; j++) {
                Node<K, V> lo = new Node<>(0, null, null), hi = new Node<>(0, null, null);
                Node<K, V> loTail = lo, hiTail = hi;
                for (Node<K, V> e = old[j]; e != null; e = e.next) {
                    if ((e.hash & oldCap) == 0) loTail = loTail.next = e;
                    else hiTail = hiTail.next = e;
                }
                loTail.next = hiTail.next = null;
                table[j] = lo.next;
                table[j + oldCap] = hi.next;
            }
        }

        List<K> bucket(int i) {
            List<K> keys = new ArrayList<>();
            for (Node<K, V> e = table[i]; e != null; e = e.next) keys.add(e.key);
            return keys;
        }

        List<K> keys() {
            List<K> keys = new ArrayList<>();
            for (int i = 0; i < table.length; i++) keys.addAll(bucket(i));
            return keys;
        }
    }

    /** 线性探测的整数集合（不扩容，只为演示探测与删除） */
    static class ProbingSet {
        static final byte EMPTY = 0, USED = 1, DELETED = 2;
        final int[] keys;
        final byte[] state;

        ProbingSet(int capacity) {
            keys = new int[capacity];
            state = new byte[capacity];
        }

        int home(int key) { return Math.floorMod(key, keys.length); }

        /** 返回 key 所在槽位，没有则返回 -1；只有遇到 EMPTY 才能断定不存在 */
        int find(int key) {
            int i = home(key);
            for (int step = 0; step < keys.length; step++) {
                if (state[i] == EMPTY) return -1;
                if (state[i] == USED && keys[i] == key) return i;
                i = (i + 1) % keys.length;
            }
            return -1;
        }

        boolean add(int key) {
            if (find(key) >= 0) return false;
            int i = home(key);
            for (int step = 0; step < keys.length; step++) {
                if (state[i] != USED) {
                    keys[i] = key;
                    state[i] = USED;
                    return true;
                }
                i = (i + 1) % keys.length;
            }
            throw new IllegalStateException("full");
        }

        boolean remove(int key) {
            int i = find(key);
            if (i < 0) return false;
            state[i] = DELETED;
            return true;
        }

        /** 反例：直接置空，会切断后面键的探测路径 */
        void removeWrong(int key) {
            int i = find(key);
            if (i >= 0) state[i] = EMPTY;
        }
    }

    /** 反例：只重写 equals，没重写 hashCode */
    static class PointWrong {
        final int x, y;

        PointWrong(int x, int y) { this.x = x; this.y = y; }

        @Override
        public boolean equals(Object o) {
            return o instanceof PointWrong p && p.x == x && p.y == y;
        }
    }

    /** 可变对象当 key */
    static class MutablePoint {
        int x, y;

        MutablePoint(int x, int y) { this.x = x; this.y = y; }

        @Override
        public boolean equals(Object o) {
            return o instanceof MutablePoint p && p.x == x && p.y == y;
        }

        @Override
        public int hashCode() { return 31 * x + y; }
    }

    record Point(int x, int y) { }

    /** 装填因子 alpha 下线性探测的平均探测次数：{命中, 未命中} */
    static double[] probes(double alpha, long seed) {
        int cap = 1 << 18, n = (int) (cap * alpha);
        boolean[] used = new boolean[cap];
        Random r = new Random(seed);
        long hit = 0, miss = 0;
        for (int k = 0; k < n; k++) {
            int i = r.nextInt(cap);
            hit++;
            while (used[i]) {
                i = (i + 1) & (cap - 1);
                hit++;
            }
            used[i] = true;
        }
        for (int start = 0; start < cap; start++) {
            int i = start;
            miss++;
            while (used[i]) {
                i = (i + 1) & (cap - 1);
                miss++;
            }
        }
        return new double[]{(double) hit / n, (double) miss / cap};
    }

    /** 不小于 n 的最小 2 的幂 */
    static int tableSizeFor(int n) {
        return n <= 1 ? 1 : Integer.highestOneBit(n - 1) << 1;
    }

    public static void main(String[] args) {
        // 扰动
        int h = "java".hashCode();
        assert h == 3_254_818 && h == 0x31AA22;
        assert h >>> 16 == 0x31 && spread("java") == 0x31AA13;
        assert indexFor(h, 16) == 2 && indexFor(spread("java"), 16) == 3;
        for (int k = 1; k <= 8; k++) {
            int id = k * 65536;
            assert indexFor(id, 16) == 0 && indexFor(spread(id), 16) == k;
        }
        for (int t = -1000; t < 1000; t++) assert (t & 15) == Math.floorMod(t, 16);
        assert Math.abs(Integer.MIN_VALUE) % 10 == -8;
        int neg = 0x9234_5678;
        assert ((neg ^ (neg >> 16)) & 0xFFFF) == ((neg ^ (neg >>> 16)) & 0xFFFF);
        assert (neg ^ (neg >> 16)) >>> 16 == (~neg) >>> 16 && (neg ^ (neg >>> 16)) >>> 16 == neg >>> 16;
        assert -7 % 16 == -7 && (-7 & 15) == 9;
        // 容量不是 2 的幂时，& 会让一些桶永远用不到
        Set<Integer> reach = new HashSet<>();
        for (int t = 0; t < 1000; t++) reach.add(t & (10 - 1));
        assert reach.equals(Set.of(0, 1, 8, 9));
        assert tableSizeFor(100) == 128 && tableSizeFor(134) == 256 && tableSizeFor(16) == 16 && tableSizeFor(17) == 32;

        // 扩容拆分
        for (int hash : new int[]{5, 21, 37, 53}) {
            assert indexFor(hash, 16) == 5;
            assert indexFor(hash, 32) == ((hash & 16) == 0 ? 5 : 21);
        }
        assert (5 & 16) == 0 && (21 & 16) != 0 && (37 & 16) == 0 && (53 & 16) != 0;

        // 正文例子：容量 8，第 7 个键触发扩容
        MiniHashMap<Integer, String> m = new MiniHashMap<>(8);
        Map<Integer, String> jdk = new HashMap<>(8);
        int[] keys = {1, 9, 17, 4, 12, 6, 25};
        for (int i = 0; i < 6; i++) {
            m.put(keys[i], "v" + keys[i]);
            jdk.put(keys[i], "v" + keys[i]);
        }
        assert m.table.length == 8 && m.size == 6;
        assert m.bucket(1).equals(List.of(1, 9, 17)) && m.bucket(4).equals(List.of(4, 12)) && m.bucket(6).equals(List.of(6));
        assert m.keys().equals(new ArrayList<>(jdk.keySet()));
        m.put(25, "v25");
        jdk.put(25, "v25");
        assert m.table.length == 16;
        assert m.bucket(1).equals(List.of(1, 17)) && m.bucket(9).equals(List.of(9, 25));
        assert m.bucket(4).equals(List.of(4)) && m.bucket(12).equals(List.of(12)) && m.bucket(6).equals(List.of(6));
        assert m.keys().equals(new ArrayList<>(jdk.keySet())) && m.keys().equals(List.of(1, 17, 4, 6, 9, 25, 12));

        // 线性探测与墓碑
        ProbingSet p = new ProbingSet(8);
        for (int k : new int[]{10, 18, 3, 26}) p.add(k);
        assert p.find(10) == 2 && p.find(18) == 3 && p.find(3) == 4 && p.find(26) == 5;
        p.remove(18);
        assert p.find(18) == -1 && p.find(26) == 5 && p.find(3) == 4;
        assert !p.add(26) && p.add(34) && p.find(34) == 3;
        ProbingSet pw = new ProbingSet(8);
        for (int k : new int[]{10, 18, 3, 26}) pw.add(k);
        pw.removeWrong(18);
        assert pw.find(26) == -1 && pw.find(3) == -1;

        for (double alpha : new double[]{0.5, 0.75, 0.9}) {
            double[] got = probes(alpha, 42);
            double hit = (1 + 1 / (1 - alpha)) / 2, miss = (1 + 1 / ((1 - alpha) * (1 - alpha))) / 2;
            assert Math.abs(got[0] - hit) < hit * 0.05 && Math.abs(got[1] - miss) < miss * 0.1;
        }

        // 泊松分布：λ = 0.5 时一个桶恰好 8 个节点的概率
        double prob = Math.exp(-0.5) * Math.pow(0.5, 8) / 40320;
        assert prob > 5.8e-8 && prob < 5.9e-8;

        // equals / hashCode
        Set<PointWrong> bad = new HashSet<>();
        bad.add(new PointWrong(1, 2));
        assert new PointWrong(1, 2).equals(new PointWrong(1, 2));
        assert !bad.contains(new PointWrong(1, 2));
        bad.add(new PointWrong(1, 2));
        assert bad.size() == 2;
        assert new HashSet<>(List.of(new Point(1, 2))).contains(new Point(1, 2));

        Map<MutablePoint, String> map = new HashMap<>();
        MutablePoint key = new MutablePoint(1, 2);
        map.put(key, "A");
        key.x = 5;
        assert map.get(key) == null && map.get(new MutablePoint(1, 2)) == null && map.size() == 1;
        assert "Aa".hashCode() == 2112 && "BB".hashCode() == 2112;
        assert "AaAa".hashCode() == 2_031_744 && "BBBB".hashCode() == 2_031_744 && "AaBB".hashCode() == 2_031_744;

        // 与 java.util.HashMap 对拍
        Random r = new Random(42);
        for (int round = 0; round < 200; round++) {
            MiniHashMap<String, Integer> mine = new MiniHashMap<>(16);
            Map<String, Integer> ref = new HashMap<>();
            int range = 1 + r.nextInt(300);
            for (int op = 0; op < 2000; op++) {
                String k = r.nextInt(50) == 0 ? null : "k" + r.nextInt(range);
                switch (r.nextInt(3)) {
                    case 0 -> { assert Objects.equals(mine.put(k, op), ref.put(k, op)); }
                    case 1 -> { assert Objects.equals(mine.remove(k), ref.remove(k)); }
                    default -> { assert Objects.equals(mine.get(k), ref.get(k)); }
                }
                assert mine.size == ref.size();
            }
            assert new HashSet<>(mine.keys()).equals(ref.keySet()) && mine.keys().size() == ref.size();
        }
        for (int round = 0; round < 500; round++) {
            ProbingSet mine = new ProbingSet(16);
            Set<Integer> ref = new HashSet<>();
            for (int op = 0; op < 200; op++) {
                int k = r.nextInt(60) - 30;
                if (r.nextBoolean() && ref.size() < 15) { assert mine.add(k) == ref.add(k); }
                else { assert mine.remove(k) == ref.remove(k); }
                int q = r.nextInt(60) - 30;
                assert mine.find(q) >= 0 == ref.contains(q);
            }
        }
    }
}
