import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.IntUnaryOperator;

public class CacheSkipListDemo {

    // ---------- LRU：哈希表 + 双向链表 ----------

    static class LRUCache {
        static class Node {
            int key, value;
            Node prev, next;
        }

        final int capacity;
        final Map<Integer, Node> map = new HashMap<>();
        final Node head = new Node(), tail = new Node();     // 哨兵：head 侧最新，tail 侧最旧

        LRUCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        int get(int key) {
            Node x = map.get(key);
            if (x == null) return -1;
            unlink(x);
            addFirst(x);
            return x.value;
        }

        void put(int key, int value) {
            Node x = map.get(key);
            if (x != null) {
                x.value = value;
                unlink(x);
                addFirst(x);
                return;
            }
            if (map.size() == capacity) {
                Node old = tail.prev;
                unlink(old);
                map.remove(old.key);         // 节点里必须存 key，否则这里删不掉哈希表的项
            }
            x = new Node();
            x.key = key;
            x.value = value;
            map.put(key, x);
            addFirst(x);
        }

        private void unlink(Node x) {
            x.prev.next = x.next;
            x.next.prev = x.prev;
        }

        private void addFirst(Node x) {
            x.prev = head;
            x.next = head.next;
            head.next.prev = x;
            head.next = x;
        }

        /** 从最新到最旧的 key */
        List<Integer> keys() {
            List<Integer> out = new ArrayList<>();
            for (Node x = head.next; x != tail; x = x.next) out.add(x.key);
            return out;
        }
    }

    static class LinkedLRU<K, V> extends LinkedHashMap<K, V> {
        final int capacity;

        LinkedLRU(int capacity) {
            super(16, 0.75f, true);          // 第三个参数 accessOrder = true：访问也会移动到末尾
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;        // 插入之后才调用，所以是 > 不是 >=
        }
    }

    // ---------- LFU：O(1) ----------

    static class LFUCache {
        final int capacity;
        int minFreq;
        final Map<Integer, Integer> values = new HashMap<>();
        final Map<Integer, Integer> freq = new HashMap<>();
        final Map<Integer, LinkedHashSet<Integer>> buckets = new HashMap<>();   // 次数 -> 按时间排的 key

        LFUCache(int capacity) {
            this.capacity = capacity;
        }

        int get(int key) {
            if (!values.containsKey(key)) return -1;
            touch(key);
            return values.get(key);
        }

        void put(int key, int value) {
            if (capacity == 0) return;
            if (values.containsKey(key)) {
                values.put(key, value);
                touch(key);
                return;
            }
            if (values.size() == capacity) {
                LinkedHashSet<Integer> bucket = buckets.get(minFreq);
                int old = bucket.iterator().next();       // 次数最少的里面，最久没用的
                bucket.remove(old);
                values.remove(old);
                freq.remove(old);
            }
            values.put(key, value);
            freq.put(key, 1);
            buckets.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
            minFreq = 1;                                  // 新 key 的次数一定是 1
        }

        private void touch(int key) {
            int f = freq.get(key);
            LinkedHashSet<Integer> bucket = buckets.get(f);
            bucket.remove(key);
            if (bucket.isEmpty() && f == minFreq) minFreq++;   // 这个 key 自己就去了 f + 1
            freq.put(key, f + 1);
            buckets.computeIfAbsent(f + 1, k -> new LinkedHashSet<>()).add(key);
        }
    }

    // ---------- 跳表 ----------

    static class SkipList {
        static final int MAX_LEVEL = 32;

        static class Node {
            final int key;
            int value;
            final Node[] next;

            Node(int key, int value, int level) {
                this.key = key;
                this.value = value;
                this.next = new Node[level];
            }
        }

        final Node head = new Node(0, 0, MAX_LEVEL);       // 头节点不存数据
        final IntUnaryOperator levels;                     // 测试时可以指定层高
        int level = 1, size;
        long steps;                                        // 查找时比较 key 的次数

        SkipList(IntUnaryOperator levels) {
            this.levels = levels;
        }

        SkipList(double p, Random r) {
            this(key -> randomLevel(p, r));
        }

        static int randomLevel(double p, Random r) {
            int lv = 1;
            while (lv < MAX_LEVEL && r.nextDouble() < p) lv++;
            return lv;
        }

        Integer get(int key) {
            Node x = head;
            for (int i = level - 1; i >= 0; i--) {
                while (x.next[i] != null && less(x.next[i], key)) x = x.next[i];   // 右边还小就往右
            }                                                                      // 否则下降一层
            x = x.next[0];
            return x != null && x.key == key ? x.value : null;
        }

        /** 每一层里最后一个小于 key 的节点 */
        private Node[] findPrev(int key) {
            Node[] prev = new Node[MAX_LEVEL];
            Node x = head;
            for (int i = MAX_LEVEL - 1; i >= 0; i--) {
                while (x.next[i] != null && x.next[i].key < key) x = x.next[i];
                prev[i] = x;
            }
            return prev;
        }

        void put(int key, int value) {
            Node[] prev = findPrev(key);
            Node x = prev[0].next[0];
            if (x != null && x.key == key) {
                x.value = value;
                return;
            }
            int lv = levels.applyAsInt(key);
            level = Math.max(level, lv);
            x = new Node(key, value, lv);
            for (int i = 0; i < lv; i++) {                 // 在它出现的每一层做一次链表插入
                x.next[i] = prev[i].next[i];
                prev[i].next[i] = x;
            }
            size++;
        }

        boolean remove(int key) {
            Node[] prev = findPrev(key);
            Node x = prev[0].next[0];
            if (x == null || x.key != key) return false;
            for (int i = 0; i < x.next.length; i++) prev[i].next[i] = x.next[i];
            while (level > 1 && head.next[level - 1] == null) level--;
            size--;
            return true;
        }

        /** [from, to] 内的 key：定位到起点后沿最底层走 */
        List<Integer> range(int from, int to) {
            List<Integer> out = new ArrayList<>();
            Node x = findPrev(from)[0].next[0];
            for (; x != null && x.key <= to; x = x.next[0]) out.add(x.key);
            return out;
        }

        private boolean less(Node x, int key) {
            steps++;
            return x.key < key;
        }

        List<Integer> layer(int i) {
            List<Integer> out = new ArrayList<>();
            for (Node x = head.next[i]; x != null; x = x.next[i]) out.add(x.key);
            return out;
        }
    }

    // ---------- 实验 ----------

    interface Cache {
        int get(int key);
        void put(int key, int value);
    }

    /** 80 个热点 key 反复访问，每轮之后夹一次 200 个冷 key 的扫描，返回热点命中率（%） */
    static double hotHitRate(Cache c) {
        Random r = new Random(42);
        int cold = 1_000_000, hit = 0, total = 0;
        for (int round = 0; round < 200; round++) {
            for (int i = 0; i < 400; i++) {
                int k = r.nextInt(80);
                if (round > 0) {
                    total++;
                    if (c.get(k) != -1) hit++;
                    else c.put(k, k);
                } else if (c.get(k) == -1) c.put(k, k);
            }
            for (int i = 0; i < 200; i++) {
                int k = cold++;
                if (c.get(k) == -1) c.put(k, k);
            }
        }
        return 100.0 * hit / total;
    }

    static Cache of(LRUCache x) {
        return new Cache() {
            public int get(int key) { return x.get(key); }
            public void put(int key, int value) { x.put(key, value); }
        };
    }

    static Cache of(LFUCache x) {
        return new Cache() {
            public int get(int key) { return x.get(key); }
            public void put(int key, int value) { x.put(key, value); }
        };
    }

    /** {平均每次查找的比较次数, 每个节点的平均指针数, 最高层} */
    static double[] measure(int n, double p) {
        SkipList s = new SkipList(p, new Random(42));
        for (int i = 0; i < n; i++) s.put(i, i);
        long pointers = 0;
        for (SkipList.Node x = s.head.next[0]; x != null; x = x.next[0]) pointers += x.next.length;
        Random r = new Random(7);
        s.steps = 0;
        for (int i = 0; i < 100_000; i++) assert s.get(r.nextInt(n)) != null;
        return new double[]{s.steps / 100_000.0, pointers / (double) n, s.level};
    }

    public static void main(String[] args) {
        // LRU 推演
        LRUCache c = new LRUCache(3);
        c.put(1, 10);
        c.put(2, 20);
        c.put(3, 30);
        assert c.keys().equals(List.of(3, 2, 1));
        assert c.get(1) == 10 && c.keys().equals(List.of(1, 3, 2));
        c.put(4, 40);
        assert c.keys().equals(List.of(4, 1, 3)) && c.get(2) == -1;
        c.put(3, 33);
        assert c.keys().equals(List.of(3, 4, 1));
        c.put(5, 50);
        assert c.keys().equals(List.of(5, 3, 4)) && c.get(1) == -1;

        // LFU 推演
        LFUCache f = new LFUCache(3);
        f.put(1, 10);
        f.put(2, 20);
        f.put(3, 30);
        assert f.get(1) == 10 && f.get(1) == 10 && f.get(2) == 20;
        assert f.freq.equals(Map.of(1, 3, 2, 2, 3, 1)) && f.minFreq == 1;
        f.put(4, 40);                                     // 淘汰 3
        assert f.get(3) == -1 && f.freq.equals(Map.of(1, 3, 2, 2, 4, 1));
        assert f.get(4) == 40 && f.minFreq == 2;          // 2 和 4 都是 2 次
        f.put(5, 50);                                     // 平局，淘汰更久没用的 2
        assert f.get(2) == -1 && f.freq.equals(Map.of(1, 3, 4, 2, 5, 1)) && f.minFreq == 1;
        LFUCache zero = new LFUCache(0);
        zero.put(1, 1);
        assert zero.get(1) == -1;

        // 循环扫描：容量 100、循环访问 101 个 key，一次都不命中
        LRUCache loop = new LRUCache(100);
        int hit = 0;
        for (int i = 0; i < 101 * 50; i++) {
            if (loop.get(i % 101) != -1) hit++;
            else loop.put(i % 101, 0);
        }
        assert hit == 0;
        double lru = hotHitRate(of(new LRUCache(100))), lfu = hotHitRate(of(new LFUCache(100)));
        assert Math.round(lru * 10) == 801 && Math.round(lfu * 10) == 1000 : lru + " " + lfu;

        // 只读的 get 也会改结构：遍历时 get 触发 fail-fast
        LinkedLRU<Integer, Integer> m = new LinkedLRU<>(3);
        for (int i = 1; i <= 3; i++) m.put(i, i);
        m.get(1);
        assert List.copyOf(m.keySet()).equals(List.of(2, 3, 1));
        boolean failed = false;
        try {
            Iterator<Integer> it = m.keySet().iterator();
            it.next();
            m.get(2);
            it.next();
        } catch (java.util.ConcurrentModificationException e) {
            failed = true;
        }
        assert failed;

        // LRU、LFU 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 300; t++) {
            int cap = r.nextInt(6) + 1;
            LRUCache a = new LRUCache(cap);
            LinkedLRU<Integer, Integer> b = new LinkedLRU<>(cap);
            LFUCache x = new LFUCache(cap);
            Map<Integer, int[]> y = new HashMap<>();      // 朴素 LFU：key -> {value, 次数, 最近时间}
            for (int i = 0; i < 300; i++) {
                int k = r.nextInt(10);
                if (r.nextBoolean()) {
                    assert a.get(k) == b.getOrDefault(k, -1);   // JDK 17 中 getOrDefault 也算访问
                    int[] e = y.get(k);
                    assert x.get(k) == (e == null ? -1 : e[0]);
                    if (e != null) {
                        e[1]++;
                        e[2] = i;
                    }
                } else {
                    a.put(k, i);
                    b.put(k, i);
                    x.put(k, i);
                    int[] e = y.get(k);
                    if (e == null && y.size() == cap) {
                        int worst = -1;
                        for (int q : y.keySet()) {
                            int[] u = y.get(q), w = worst < 0 ? null : y.get(worst);
                            if (w == null || u[1] < w[1] || u[1] == w[1] && u[2] < w[2]) worst = q;
                        }
                        y.remove(worst);
                    }
                    y.put(k, new int[]{i, e == null ? 1 : e[1] + 1, i});
                }
                List<Integer> order = new ArrayList<>(b.keySet());
                java.util.Collections.reverse(order);
                assert a.keys().equals(order) && a.map.keySet().equals(b.keySet());
                assert x.values.keySet().equals(y.keySet());
            }
        }

        // 跳表：正文的固定层高例子
        Map<Integer, Integer> lv = Map.of(3, 1, 6, 4, 7, 1, 9, 2, 12, 1, 17, 2, 19, 1, 21, 1, 25, 3, 26, 1);
        SkipList s = new SkipList(lv::get);
        for (int k : new int[]{12, 3, 26, 9, 6, 25, 7, 21, 17, 19}) s.put(k, k * 10);
        assert s.level == 4 && s.size == 10;
        assert s.layer(3).equals(List.of(6)) && s.layer(2).equals(List.of(6, 25));
        assert s.layer(1).equals(List.of(6, 9, 17, 25));
        assert s.layer(0).equals(List.of(3, 6, 7, 9, 12, 17, 19, 21, 25, 26));
        s.steps = 0;
        assert s.get(19) == 190 && s.steps == 6 : s.steps;
        assert s.get(20) == null && s.range(8, 20).equals(List.of(9, 12, 17, 19));
        assert s.remove(6) && !s.remove(6) && s.level == 3;

        // 跳表与 TreeMap 对拍
        for (double p : new double[]{0.5, 0.25}) {
            SkipList k = new SkipList(p, new Random(1));
            TreeMap<Integer, Integer> tm = new TreeMap<>();
            for (int i = 0; i < 100_000; i++) {
                int key = r.nextInt(2000) - 1000;
                switch (r.nextInt(3)) {
                    case 0 -> {
                        k.put(key, i);
                        tm.put(key, i);
                    }
                    case 1 -> {
                        assert k.remove(key) == (tm.remove(key) != null);
                    }
                    default -> {
                        Integer v = tm.get(key);
                        assert java.util.Objects.equals(k.get(key), v);
                    }
                }
                assert k.size == tm.size();
                if (i % 1000 == 0) {
                    assert k.layer(0).equals(new ArrayList<>(tm.keySet()));
                    assert k.range(key, key + 50).equals(new ArrayList<>(tm.subMap(key, true, key + 50, true).keySet()));
                }
            }
        }

        double[] half = measure(100_000, 0.5), quarter = measure(100_000, 0.25);
        assert Math.round(half[0] * 10) == 303 && Math.round(half[1] * 100) == 200 && half[2] == 16;
        assert Math.round(quarter[0] * 10) == 308 && Math.round(quarter[1] * 100) == 133 && quarter[2] == 11;
    }
}
