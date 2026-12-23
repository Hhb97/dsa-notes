import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

public class BTreeDemo {

    // 约定：m 阶 = 每个节点最多 m 个孩子、m - 1 个键

    // ---------- B 树：键和数据可以待在任何一层 ----------

    static class BTree {
        static class Node {
            List<Integer> keys = new ArrayList<>();
            List<Node> children = new ArrayList<>();      // 叶子没有孩子

            boolean isLeaf() { return children.isEmpty(); }
        }

        final int m;
        Node root = new Node();
        int splits;

        BTree(int m) { this.m = m; }

        boolean contains(int key) {
            Node x = root;
            while (true) {
                int i = lowerBound(x.keys, key);
                if (i < x.keys.size() && x.keys.get(i) == key) return true;
                if (x.isLeaf()) return false;
                x = x.children.get(i);
            }
        }

        void insert(int key) {
            insert(root, key);
            if (root.keys.size() == m) {
                Node newRoot = new Node();
                newRoot.children.add(root);
                splitChild(newRoot, 0);
                root = newRoot;
            }
        }

        void insert(Node x, int key) {
            int i = lowerBound(x.keys, key);
            if (i < x.keys.size() && x.keys.get(i) == key) return;
            if (x.isLeaf()) {
                x.keys.add(i, key);
                return;
            }
            insert(x.children.get(i), key);
            if (x.children.get(i).keys.size() == m) splitChild(x, i);
        }

        /** 孩子 i 有 m 个键，已经超员：中间键上移，左右各成一个节点 */
        void splitChild(Node parent, int i) {
            Node left = parent.children.get(i), right = new Node();
            int mid = m / 2;
            right.keys.addAll(left.keys.subList(mid + 1, m));
            parent.keys.add(i, left.keys.get(mid));
            parent.children.add(i + 1, right);
            left.keys.subList(mid, m).clear();
            if (!left.isLeaf()) {
                right.children.addAll(left.children.subList(mid + 1, m + 1));
                left.children.subList(mid + 1, m + 1).clear();
            }
            splits++;
        }

        /** 检查全部不变量，返回高度（层数） */
        int check(Node x, long lo, long hi) {
            int min = x == root ? 0 : (m + 1) / 2 - 1;
            require(x.keys.size() >= min && x.keys.size() <= m - 1, "键数越界");
            requireSorted(x.keys, lo, hi);
            if (x.isLeaf()) return 1;
            require(x.children.size() == x.keys.size() + 1, "孩子数 != 键数 + 1");
            int h = -1;
            for (int i = 0; i < x.children.size(); i++) {
                long l = i == 0 ? lo : x.keys.get(i - 1);
                long r = i == x.keys.size() ? hi : x.keys.get(i);
                int c = check(x.children.get(i), l, r);
                require(h == -1 || h == c, "叶子不在同一层");
                h = c;
            }
            return h + 1;
        }

        String show(Node x) {
            StringBuilder sb = new StringBuilder(x.keys.toString().replace(",", ""));
            if (x.isLeaf()) return sb.toString();
            sb.append('(');
            for (int i = 0; i < x.children.size(); i++) {
                sb.append(i == 0 ? "" : ",").append(show(x.children.get(i)));
            }
            return sb.append(')').toString();
        }
    }

    // ---------- B+ 树：数据只在叶子，叶子串成链表 ----------

    static class BPlusTree {
        static class Node {
            List<Integer> keys = new ArrayList<>();
            List<Node> children;         // 内部节点才有
            List<String> values;         // 叶子才有
            Node next;                   // 叶子才有：右边的兄弟

            Node(boolean leaf) {
                if (leaf) values = new ArrayList<>();
                else children = new ArrayList<>();
            }

            boolean isLeaf() { return values != null; }
        }

        final int m;
        Node root = new Node(true);
        int visited;                     // 最近一次查询读了几个节点

        BPlusTree(int m) { this.m = m; }

        /** 内部节点的键是分隔符：小于它走左边，大于等于它走右边 */
        Node findLeaf(int key) {
            Node x = root;
            visited = 1;
            while (!x.isLeaf()) {
                x = x.children.get(upperBound(x.keys, key));
                visited++;
            }
            return x;
        }

        String get(int key) {
            Node leaf = findLeaf(key);
            int i = lowerBound(leaf.keys, key);
            return i < leaf.keys.size() && leaf.keys.get(i) == key ? leaf.values.get(i) : null;
        }

        /** 返回 [from, to] 内的键 */
        List<Integer> range(int from, int to) {
            List<Integer> out = new ArrayList<>();
            Node leaf = findLeaf(from);
            int i = lowerBound(leaf.keys, from);
            while (leaf != null) {
                for (; i < leaf.keys.size(); i++) {
                    if (leaf.keys.get(i) > to) return out;
                    out.add(leaf.keys.get(i));
                }
                leaf = leaf.next;
                i = 0;
                if (leaf != null) visited++;
            }
            return out;
        }

        void put(int key, String value) {
            put(root, key, value);
            if (root.keys.size() == m) {
                Node newRoot = new Node(false);
                newRoot.children.add(root);
                splitChild(newRoot, 0);
                root = newRoot;
            }
        }

        void put(Node x, int key, String value) {
            if (x.isLeaf()) {
                int i = lowerBound(x.keys, key);
                if (i < x.keys.size() && x.keys.get(i) == key) {
                    x.values.set(i, value);
                } else {
                    x.keys.add(i, key);
                    x.values.add(i, value);
                }
                return;
            }
            int i = upperBound(x.keys, key);
            put(x.children.get(i), key, value);
            if (x.children.get(i).keys.size() == m) splitChild(x, i);
        }

        void splitChild(Node parent, int i) {
            Node left = parent.children.get(i), right = new Node(left.isLeaf());
            int mid = m / 2;
            parent.keys.add(i, left.keys.get(mid));
            parent.children.add(i + 1, right);
            if (left.isLeaf()) {
                right.keys.addAll(left.keys.subList(mid, m));
                right.values.addAll(left.values.subList(mid, m));
                left.values.subList(mid, m).clear();
                right.next = left.next;
                left.next = right;
            } else {
                right.keys.addAll(left.keys.subList(mid + 1, m));
                right.children.addAll(left.children.subList(mid + 1, m + 1));
                left.children.subList(mid + 1, m + 1).clear();
            }
            left.keys.subList(mid, m).clear();
        }

        /** 检查全部不变量，返回高度；按从左到右的顺序收集叶子 */
        int check(Node x, long lo, long hi, List<Node> leaves) {
            int min = x == root ? 0 : x.isLeaf() ? m / 2 : (m + 1) / 2 - 1;
            require(x.keys.size() >= min && x.keys.size() <= m - 1, "键数越界");
            requireSorted(x.keys, lo - 1, hi);       // 分隔符左闭右开：lo <= key < hi
            if (x.isLeaf()) {
                require(x.values.size() == x.keys.size(), "键和值数量不等");
                leaves.add(x);
                return 1;
            }
            require(x.children.size() == x.keys.size() + 1, "孩子数 != 键数 + 1");
            int h = -1;
            for (int i = 0; i < x.children.size(); i++) {
                long l = i == 0 ? lo : x.keys.get(i - 1);
                long r = i == x.keys.size() ? hi : x.keys.get(i);
                int c = check(x.children.get(i), l, r, leaves);
                require(h == -1 || h == c, "叶子不在同一层");
                h = c;
            }
            return h + 1;
        }

        int check() {
            List<Node> leaves = new ArrayList<>();
            int h = check(root, Integer.MIN_VALUE, 1L << 40, leaves);
            for (int i = 0; i < leaves.size(); i++) {
                Node expected = i + 1 < leaves.size() ? leaves.get(i + 1) : null;
                require(leaves.get(i).next == expected, "叶子链表断了");
            }
            return h;
        }

        int[] leafStats() {
            int leaves = 0, keys = 0;
            for (Node x = findLeaf(Integer.MIN_VALUE); x != null; x = x.next) {
                leaves++;
                keys += x.keys.size();
            }
            return new int[]{leaves, keys};
        }

        String show(Node x) {
            StringBuilder sb = new StringBuilder(x.keys.toString().replace(",", ""));
            if (x.isLeaf()) return sb.toString();
            sb.append('(');
            for (int i = 0; i < x.children.size(); i++) {
                sb.append(i == 0 ? "" : ",").append(show(x.children.get(i)));
            }
            return sb.append(')').toString();
        }
    }

    // ---------- 高度估算 ----------

    /** levels 层 B+ 树最多放多少行：上面全是目录页，最下面一层是叶子页 */
    static long bPlusCapacity(int levels, long fanout, long rowsPerLeaf) {
        long rows = rowsPerLeaf;
        for (int i = 1; i < levels; i++) rows *= fanout;
        return rows;
    }

    /** 每个节点 k 个键、k + 1 个孩子的满 B 树，levels 层共有多少键：(k+1)^levels - 1 */
    static long bTreeCapacity(int levels, long k) {
        long nodes = 1;
        for (int i = 0; i < levels; i++) nodes *= k + 1;
        return nodes - 1;
    }

    // ---------- 工具 ----------

    static int lowerBound(List<Integer> keys, int key) {
        int lo = 0, hi = keys.size();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (keys.get(mid) >= key) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static int upperBound(List<Integer> keys, int key) {
        int lo = 0, hi = keys.size();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (keys.get(mid) > key) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static void require(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }

    /** 键严格递增，且都在开区间 (lo, hi) 内 */
    static void requireSorted(List<Integer> keys, long lo, long hi) {
        long prev = lo;
        for (int k : keys) {
            require(k > prev, "键的顺序错误");
            prev = k;
        }
        require(keys.isEmpty() || prev < hi, "键超出父节点给的范围");
    }

    public static void main(String[] args) {
        // 正文的插入序列（4 阶）：{键, B 树, B+ 树}
        String[][] steps = {
                {"10", "[10]", "[10]"},
                {"20", "[10 20]", "[10 20]"},
                {"30", "[10 20 30]", "[10 20 30]"},
                {"40", "[30]([10 20],[40])", "[30]([10 20],[30 40])"},
                {"50", "[30]([10 20],[40 50])", "[30]([10 20],[30 40 50])"},
                {"60", "[30]([10 20],[40 50 60])", "[30 50]([10 20],[30 40],[50 60])"},
                {"25", "[30]([10 20 25],[40 50 60])", "[30 50]([10 20 25],[30 40],[50 60])"},
                {"27", "[25 30]([10 20],[27],[40 50 60])", "[25 30 50]([10 20],[25 27],[30 40],[50 60])"},
                {"5", "[25 30]([5 10 20],[27],[40 50 60])", "[25 30 50]([5 10 20],[25 27],[30 40],[50 60])"},
                {"35", "[25 30 50]([5 10 20],[27],[35 40],[60])",
                        "[25 30 50]([5 10 20],[25 27],[30 35 40],[50 60])"},
                {"70", "[25 30 50]([5 10 20],[27],[35 40],[60 70])",
                        "[25 30 50]([5 10 20],[25 27],[30 35 40],[50 60 70])"},
                {"80", "[25 30 50]([5 10 20],[27],[35 40],[60 70 80])",
                        "[50]([25 30]([5 10 20],[25 27],[30 35 40]),[70]([50 60],[70 80]))"},
                {"90", "[50]([25 30]([5 10 20],[27],[35 40]),[80]([60 70],[90]))",
                        "[50]([25 30]([5 10 20],[25 27],[30 35 40]),[70]([50 60],[70 80 90]))"},
        };
        BTree b = new BTree(4);
        BPlusTree p = new BPlusTree(4);
        for (String[] step : steps) {
            int k = Integer.parseInt(step[0]);
            b.insert(k);
            p.put(k, "v" + k);
            b.check(b.root, Long.MIN_VALUE, Long.MAX_VALUE);
            p.check();
            assert b.show(b.root).equals(step[1]) && p.show(p.root).equals(step[2]);
        }
        assert b.splits == 5 && p.check() == 3;       // 40、27、35 各一次，90 连锁两次
        assert p.range(27, 55).equals(List.of(27, 30, 35, 40, 50)) && p.visited == 5;
        assert p.get(50).equals("v50") && p.visited == 3 && p.get(55) == null;
        assert p.range(91, 100).isEmpty() && new BPlusTree(4).range(0, 9).isEmpty();
        assert new BPlusTree(4).get(1) == null && !new BTree(4).contains(1);
        p.put(50, "new");
        assert p.get(50).equals("new") && p.leafStats()[1] == 13;

        // 高度估算
        assert 16 * 1024 / (8 + 6) == 1170 && 16 * 1024 / 1024 == 16;
        assert bPlusCapacity(2, 1170, 16) == 18_720;
        assert bPlusCapacity(3, 1170, 16) == 21_902_400;
        assert bPlusCapacity(4, 1170, 16) == 25_625_808_000L;
        assert 15 * 1024 / (8 + 6 + 5) == 808 && bPlusCapacity(3, 808, 15) == 9_792_960;
        assert 16 * 1024 / (1024 + 14) == 15;
        assert bTreeCapacity(3, 15) == 4_095 && bTreeCapacity(6, 15) == 16_777_215;
        assert bTreeCapacity(7, 15) == 268_435_455;
        assert bTreeCapacity(24, 1) < 21_902_400 && bTreeCapacity(25, 1) >= 21_902_400;   // 二叉树

        // 页填充率：100 阶、10 万个键，递增插入与随机插入
        int[][] expect = {{3, 2_000}, {3, 1_442}};
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < 100_000; i++) order.add(i);
        for (int[] e : expect) {
            BPlusTree x = new BPlusTree(100);
            for (int key : order) x.put(key, "");
            assert x.check() == e[0] && x.leafStats()[0] == e[1] && x.leafStats()[1] == 100_000;
            Collections.shuffle(order, new Random(42));
        }

        // 随机数据：不同阶数，与 TreeMap 对拍，每次插入后检查不变量
        Random r = new Random(42);
        for (int round = 0; round < 200; round++) {
            int m = 3 + r.nextInt(8);
            BTree x = new BTree(m);
            BPlusTree y = new BPlusTree(m);
            TreeMap<Integer, String> ref = new TreeMap<>();
            int range = 1 + r.nextInt(500);
            for (int op = 0; op < 200; op++) {
                int k = r.nextInt(range);
                x.insert(k);
                y.put(k, "v" + op);
                ref.put(k, "v" + op);
                x.check(x.root, Long.MIN_VALUE, Long.MAX_VALUE);
                y.check();
                int q = r.nextInt(range), q2 = q + r.nextInt(range);
                assert x.contains(q) == ref.containsKey(q);
                assert ref.containsKey(q) ? ref.get(q).equals(y.get(q)) : y.get(q) == null;
                assert y.range(q, q2).equals(new ArrayList<>(ref.subMap(q, true, q2, true).keySet()));
            }
        }
    }
}
