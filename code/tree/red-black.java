import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

public class RedBlackDemo {

    static final boolean RED = true, BLACK = false;

    static class Node {
        int key;
        boolean color = RED;     // 新节点一律先染红
        Node left, right, parent;

        Node(int key) { this.key = key; }
    }

    static class Tree {
        Node root;
        int size, rotations, recolors;        // 后两个只统计最近一次插入
        List<String> log = new ArrayList<>();
        List<String> shots = new ArrayList<>();      // 小树：修复过程中每个动作之后的样子

        boolean contains(int key) {
            Node x = root;
            while (x != null && x.key != key) x = key < x.key ? x.left : x.right;
            return x != null;
        }

        boolean insert(int key) {
            rotations = recolors = 0;
            log.clear();
            shots.clear();
            Node p = null, x = root;
            while (x != null) {
                if (x.key == key) return false;
                p = x;
                x = key < x.key ? x.left : x.right;
            }
            Node z = new Node(key);
            z.parent = p;
            if (p == null) root = z;
            else if (key < p.key) p.left = z;
            else p.right = z;
            size++;
            shoot();
            fixAfterInsert(z);
            return true;
        }

        /** 循环不变量：整棵树只可能有一处违规，就是 z 与父节点同为红色 */
        void fixAfterInsert(Node z) {
            while (isRed(z.parent)) {
                Node p = z.parent, g = p.parent;
                boolean left = p == g.left;
                Node u = left ? g.right : g.left;
                if (isRed(u)) {
                    p.color = u.color = BLACK;
                    g.color = RED;
                    note("变色@" + g.key);
                    z = g;
                    continue;
                }
                if (z == (left ? p.right : p.left)) {
                    if (left) rotateLeft(p);
                    else rotateRight(p);
                    p = z;
                }
                p.color = BLACK;
                g.color = RED;
                if (left) rotateRight(g);
                else rotateLeft(g);
                break;
            }
            root.color = BLACK;
        }

        void note(String s) {
            recolors++;
            log.add(s);
            shoot();
        }

        void shoot() {
            if (size <= 8) shots.add(show(root));
        }

        void rotateLeft(Node x) {
            Node y = x.right;
            x.right = y.left;
            if (y.left != null) y.left.parent = x;
            replaceChild(x, y);
            y.left = x;
            x.parent = y;
            rotations++;
            log.add("左旋@" + x.key);
            shoot();
        }

        void rotateRight(Node x) {
            Node y = x.left;
            x.left = y.right;
            if (y.right != null) y.right.parent = x;
            replaceChild(x, y);
            y.right = x;
            x.parent = y;
            rotations++;
            log.add("右旋@" + x.key);
            shoot();
        }

        /** 让 y 顶替 x 在父节点下的位置 */
        void replaceChild(Node x, Node y) {
            y.parent = x.parent;
            if (x.parent == null) root = y;
            else if (x == x.parent.left) x.parent.left = y;
            else x.parent.right = y;
        }
    }

    static boolean isRed(Node x) {
        return x != null && x.color == RED;
    }

    // ---------- 性质检查 ----------

    static void check(Tree t) {
        if (isRed(t.root)) throw new IllegalStateException("根是红色");
        blackHeight(t.root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    /** 返回从 x 走到 NIL 经过的黑节点数（x 自己和 NIL 都算）；任何一条性质不满足就抛异常 */
    static int blackHeight(Node x, long lo, long hi) {
        if (x == null) return 1;
        if (x.key <= lo || x.key >= hi) throw new IllegalStateException("顺序错误 " + x.key);
        if (isRed(x) && (isRed(x.left) || isRed(x.right)))
            throw new IllegalStateException("红红相连 " + x.key);
        int l = blackHeight(x.left, lo, x.key);
        int r = blackHeight(x.right, x.key, hi);
        if (l != r) throw new IllegalStateException("黑高不等 " + x.key);
        return l + (isRed(x) ? 0 : 1);
    }

    // ---------- 与 2-3-4 树对应 ----------

    /** 黑节点吸收它的红孩子，得到一个 2-3-4 树节点；写成 [k k](子,子) */
    static String to234(Node black) {
        if (black == null) return "";
        List<Integer> keys = new ArrayList<>();
        List<Node> kids = new ArrayList<>();
        absorb(black.left, keys, kids);
        keys.add(black.key);
        absorb(black.right, keys, kids);
        StringBuilder sb = new StringBuilder(keys.toString().replace(",", ""));
        if (kids.get(0) == null) return sb.toString();
        sb.append('(');
        for (int i = 0; i < kids.size(); i++) sb.append(i == 0 ? "" : ",").append(to234(kids.get(i)));
        return sb.append(')').toString();
    }

    static void absorb(Node x, List<Integer> keys, List<Node> kids) {
        if (isRed(x)) {
            kids.add(x.left);
            keys.add(x.key);
            kids.add(x.right);
        } else {
            kids.add(x);
        }
    }

    // ---------- 高度 ----------

    static int height(Node x) {
        return x == null ? 0 : 1 + Math.max(height(x.left), height(x.right));
    }

    /** 高度为 h（按节点层数）的红黑树最少几个节点：最长路径红黑交替，其余位置全黑 */
    static long minNodes(int h) {
        return h % 2 == 0 ? 2 * (1L << (h / 2)) - 2 : 3 * (1L << (h / 2)) - 2;
    }

    /** 按定义递归求最小值，用来验证上面的公式；bh 是黑节点层数（不含 NIL） */
    static long minNodesSlow(int h, int bh, boolean red) {
        if (h == 0) return bh == 0 ? 0 : Integer.MAX_VALUE;
        int below = red ? bh : bh - 1;
        if (below < 0) return Integer.MAX_VALUE;
        long deep = minNodesSlow(h - 1, below, false);
        if (!red) deep = Math.min(deep, minNodesSlow(h - 1, below, true));
        return 1 + deep + ((1L << below) - 1);
    }

    // ---------- 测试辅助 ----------

    /** 紧凑写法：红节点前面加 *，叶子写 k，其余写 k(左,右)，空写 - */
    static String show(Node x) {
        if (x == null) return "-";
        String s = (isRed(x) ? "*" : "") + x.key;
        if (x.left == null && x.right == null) return s;
        return s + "(" + show(x.left) + "," + show(x.right) + ")";
    }

    static String broken(Tree t) {
        try {
            check(t);
            return null;
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    static void inorder(Node x, List<Integer> out) {
        if (x == null) return;
        inorder(x.left, out);
        out.add(x.key);
        inorder(x.right, out);
    }

    static Tree of(int... keys) {
        Tree t = new Tree();
        for (int k : keys) t.insert(k);
        return t;
    }

    public static void main(String[] args) {
        // 正文的插入序列：{键, 动作, 插入后的树, 对应的 2-3-4 树}
        String[][] steps = {
                {"10", "", "10", "[10]"},
                {"20", "", "10(-,*20)", "[10 20]"},
                {"30", "左旋@10", "20(*10,*30)", "[10 20 30]"},
                {"15", "变色@20", "20(10(-,*15),30)", "[20]([10 15],[30])"},
                {"12", "右旋@15 左旋@10", "20(12(*10,*15),30)", "[20]([10 12 15],[30])"},
                {"5", "变色@12", "20(*12(10(*5,-),15),30)", "[12 20]([5 10],[15],[30])"},
                {"3", "右旋@10", "20(*12(5(*3,*10),15),30)", "[12 20]([3 5 10],[15],[30])"},
                {"1", "变色@5 右旋@20", "12(*5(3(*1,-),10),*20(15,30))", "[5 12 20]([1 3],[10],[15],[30])"},
        };
        Tree t = new Tree();
        for (String[] step : steps) {
            t.insert(Integer.parseInt(step[0]));
            check(t);
            assert String.join(" ", t.log).equals(step[1]) : t.log;
            if (step[0].equals("12")) assert t.shots.equals(List.of("20(10(-,*15(*12,-)),30)",
                    "20(10(-,*12(-,*15)),30)", "20(12(*10,*15),30)")) : t.shots;
            if (step[0].equals("1")) assert t.shots.equals(List.of("20(*12(5(*3(*1,-),*10),15),30)",
                    "20(*12(*5(3(*1,-),10),15),30)", "12(*5(3(*1,-),10),*20(15,30))")) : t.shots;
            assert show(t.root).equals(step[2]) && to234(t.root).equals(step[3]) : show(t.root);
        }
        assert height(t.root) == 4 && blackHeight(t.root, Long.MIN_VALUE, Long.MAX_VALUE) == 3;
        assert !t.insert(12) && t.size == 8 && t.contains(15) && !t.contains(16);
        assert broken(new Tree()) == null && !new Tree().contains(1);

        // 错误做法一：新节点染黑，第二个键就破坏黑高
        Tree w = of(10);
        w.root.right = new Node(20);
        w.root.right.parent = w.root;
        w.root.right.color = BLACK;
        assert broken(w).equals("黑高不等 10");
        // 错误做法二：内侧情况只转一次，红红相连只是换了个位置
        w = of(10, 15);
        Node z = new Node(12), p = w.root.right;
        p.left = z;
        z.parent = p;
        p.color = BLACK;
        w.root.color = RED;
        w.rotateLeft(w.root);
        assert show(w.root).equals("15(*10(-,*12),-)") && broken(w).equals("红红相连 10");

        // 高度上界：公式与按定义求最小值一致
        for (int h = 1; h <= 14; h++) {
            long best = Long.MAX_VALUE;
            for (int bh = 1; bh <= h; bh++) best = Math.min(best, minNodesSlow(h, bh, false));
            assert best == minNodes(h);
        }
        assert minNodes(4) == 6;
        assert minNodes(37) == 786_430 && minNodes(38) == 1_048_574;
        assert (int) (2 * Math.log(1_000_001) / Math.log(2)) == 39;

        // 与 AVL 页面同样的数据：先有序插入，再用固定种子打乱；{高度, 旋转次数, 变色次数}
        int[][][] expect = {
                {{1_000}, {17, 983, 978}, {12, 612, 517}},
                {{10_000}, {24, 9_976, 9_971}, {16, 5_848, 5_118}},
        };
        for (int[][] e : expect) {
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < e[0][0]; i++) order.add(i);
            for (int k = 1; k <= 2; k++) {
                Tree s = new Tree();
                int rotations = 0, recolors = 0;
                for (int key : order) {
                    s.insert(key);
                    rotations += s.rotations;
                    recolors += s.recolors;
                }
                check(s);
                assert Arrays.equals(e[k], new int[]{height(s.root), rotations, recolors});
                Collections.shuffle(order, new Random(42));
            }
        }

        // 随机数据：每次插入后都检查全部性质，并与 TreeSet 对拍
        Random r = new Random(42);
        for (int round = 0; round < 300; round++) {
            Tree x = new Tree();
            TreeSet<Integer> ref = new TreeSet<>();
            int range = 1 + r.nextInt(400);
            for (int op = 0; op < 200; op++) {
                int k = r.nextInt(range);
                assert x.insert(k) == ref.add(k);
                check(x);
                assert x.rotations <= 2 && x.size == ref.size();
                assert height(x.root) <= 2 * Math.log(x.size + 1) / Math.log(2) + 1e-9;
                int probe = r.nextInt(range);
                assert x.contains(probe) == ref.contains(probe);
            }
            List<Integer> keys = new ArrayList<>();
            inorder(x.root, keys);
            assert keys.equals(new ArrayList<>(ref));
        }
    }
}
