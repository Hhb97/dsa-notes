import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

public class BstAvlDemo {

    static class Node {
        int key;
        int height = 1;          // 只有 AVL 用；空树高度算 0
        Node left, right;

        Node(int key) { this.key = key; }
    }

    // ---------- 普通 BST ----------

    static class Bst {
        Node root;

        boolean contains(int key) {
            Node x = root;
            while (x != null && x.key != key) {
                x = key < x.key ? x.left : x.right;
            }
            return x != null;
        }

        boolean insert(int key) {
            Node parent = null, x = root;
            while (x != null) {
                if (x.key == key) return false;
                parent = x;
                x = key < x.key ? x.left : x.right;
            }
            if (parent == null) root = new Node(key);
            else if (key < parent.key) parent.left = new Node(key);
            else parent.right = new Node(key);
            return true;
        }

        void delete(int key) {
            root = BstAvlDemo.delete(root, key);
        }
    }

    /** 从以 x 为根的 BST 里删 key，返回新的根 */
    static Node delete(Node x, int key) {
        if (x == null) return null;
        if (key < x.key) {
            x.left = delete(x.left, key);
        } else if (key > x.key) {
            x.right = delete(x.right, key);
        } else {
            if (x.left == null) return x.right;
            if (x.right == null) return x.left;
            Node s = x.right;
            while (s.left != null) s = s.left;
            x.key = s.key;
            x.right = delete(x.right, s.key);
        }
        return x;
    }

    // ---------- 合法性检查 ----------

    /** 错误示范：只和左右孩子比 */
    static boolean isBstWrong(Node x) {
        if (x == null) return true;
        if (x.left != null && x.left.key >= x.key) return false;
        if (x.right != null && x.right.key <= x.key) return false;
        return isBstWrong(x.left) && isBstWrong(x.right);
    }

    static boolean isBst(Node x, long lo, long hi) {
        if (x == null) return true;
        if (x.key <= lo || x.key >= hi) return false;
        return isBst(x.left, lo, x.key) && isBst(x.right, x.key, hi);
    }

    static boolean isBst(Node root) {
        return isBst(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    // ---------- AVL ----------

    static class Avl {
        Node root;
        List<String> log = new ArrayList<>();
        int fixes;               // 本次操作触发的失衡修复次数

        void insert(int key) {
            fixes = 0;
            root = insert(root, key);
        }

        void delete(int key) {
            fixes = 0;
            root = delete(root, key);
        }

        Node insert(Node x, int key) {
            if (x == null) return new Node(key);
            if (key < x.key) x.left = insert(x.left, key);
            else if (key > x.key) x.right = insert(x.right, key);
            else return x;
            return rebalance(x);
        }

        Node delete(Node x, int key) {
            if (x == null) return null;
            if (key < x.key) {
                x.left = delete(x.left, key);
            } else if (key > x.key) {
                x.right = delete(x.right, key);
            } else {
                if (x.left == null) return x.right;
                if (x.right == null) return x.left;
                Node s = x.right;
                while (s.left != null) s = s.left;
                x.key = s.key;
                x.right = delete(x.right, s.key);
            }
            return rebalance(x);
        }

        /** 前提：左右子树都已经是 AVL，且高度差不超过 2 */
        Node rebalance(Node x) {
            update(x);
            int bf = height(x.left) - height(x.right);
            if (bf > 1) {
                boolean inner = height(x.left.left) < height(x.left.right);
                record(x, inner ? "LR" : "LL");
                if (inner) x.left = rotateLeft(x.left);
                return rotateRight(x);
            }
            if (bf < -1) {
                boolean inner = height(x.right.right) < height(x.right.left);
                record(x, inner ? "RL" : "RR");
                if (inner) x.right = rotateRight(x.right);
                return rotateLeft(x);
            }
            return x;
        }

        void record(Node x, String type) {
            fixes++;
            if (log.size() < 20) log.add(type + "@" + x.key);
        }
    }

    static int height(Node x) {
        return x == null ? 0 : x.height;
    }

    static void update(Node x) {
        x.height = 1 + Math.max(height(x.left), height(x.right));
    }

    static Node rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        y.right = x;
        update(x);
        update(y);
        return y;
    }

    static Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        update(x);
        update(y);
        return y;
    }

    /** 错误示范：LR 型也只做一次右旋 */
    static Node fixLrWrong(Node x) {
        return rotateRight(x);
    }

    // ---------- 高度上界 ----------

    /** 高度为 h 的 AVL 树最少有几个节点 */
    static long minNodes(int h) {
        long a = 0, b = 1;       // N(0), N(1)
        for (int i = 0; i < h; i++) {
            long c = a + b + 1;
            a = b;
            b = c;
        }
        return a;
    }

    static int maxHeight(long n) {
        int h = 0;
        while (minNodes(h + 1) <= n) h++;
        return h;
    }

    // ---------- 测试辅助 ----------

    /** 紧凑写法：叶子写 k，其余写 k(左,右)，空写 - */
    static String show(Node x) {
        if (x == null) return "-";
        if (x.left == null && x.right == null) return "" + x.key;
        return x.key + "(" + show(x.left) + "," + show(x.right) + ")";
    }

    /** 真实高度，不信任 height 字段；顺便检查 AVL 条件，不满足返回 -1 */
    static int checkAvl(Node x) {
        if (x == null) return 0;
        int l = checkAvl(x.left), r = checkAvl(x.right);
        if (l < 0 || r < 0 || Math.abs(l - r) > 1) return -1;
        int h = 1 + Math.max(l, r);
        return h == x.height ? h : -1;
    }

    /** 迭代求高度，退化成链也不会爆栈 */
    static int levels(Node root) {
        Deque<Node> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        int h = 0;
        while (!q.isEmpty()) {
            h++;
            for (int i = q.size(); i > 0; i--) {
                Node x = q.poll();
                if (x.left != null) q.add(x.left);
                if (x.right != null) q.add(x.right);
            }
        }
        return h;
    }

    static void inorder(Node x, List<Integer> out) {
        if (x == null) return;
        inorder(x.left, out);
        out.add(x.key);
        inorder(x.right, out);
    }

    static List<Integer> keys(Node x) {
        List<Integer> out = new ArrayList<>();
        inorder(x, out);
        return out;
    }

    static Bst bst(int... keys) {
        Bst t = new Bst();
        for (int k : keys) t.insert(k);
        return t;
    }

    static Avl avl(int... keys) {
        Avl t = new Avl();
        for (int k : keys) t.insert(k);
        return t;
    }

    /** 高度 h、节点最少的 AVL 树（斐波那契树），左边高 */
    static Node fib(int h, int[] next) {
        if (h <= 0) return null;
        Node l = fib(h - 1, next);
        Node x = new Node(next[0]++);
        x.left = l;
        x.right = fib(h - 2, next);
        update(x);
        return x;
    }

    public static void main(String[] args) {
        // 三种删除
        int[] base = {50, 30, 70, 20, 40, 60, 80, 65};
        assert show(bst(base).root).equals("50(30(20,40),70(60(-,65),80))");
        Bst t = bst(base);
        t.delete(20);
        assert show(t.root).equals("50(30(-,40),70(60(-,65),80))");
        t = bst(base);
        t.delete(60);
        assert show(t.root).equals("50(30(20,40),70(65,80))");
        t = bst(base);
        t.delete(50);
        assert show(t.root).equals("60(30(20,40),70(65,80))") : show(t.root);
        assert t.contains(65) && !t.contains(50);

        // 合法性检查的反例
        Node bad = new Node(50);
        bad.left = new Node(30);
        bad.right = new Node(70);
        bad.left.left = new Node(20);
        bad.left.right = new Node(60);
        assert isBstWrong(bad) && !isBst(bad);
        assert keys(bad).equals(List.of(20, 30, 60, 50, 70));
        assert isBst(bst(Integer.MIN_VALUE, Integer.MAX_VALUE).root);
        assert !isBst(new Node(Integer.MIN_VALUE), Integer.MIN_VALUE, Integer.MAX_VALUE);

        // 四种旋转
        assert show(avl(50, 30, 60, 20, 40, 10).root).equals("30(20(10,-),50(40,60))");
        assert show(avl(50, 40, 70, 60, 80, 90).root).equals("70(50(40,60),80(-,90))");
        assert show(avl(50, 30, 60, 20, 40, 45).root).equals("40(30(20,-),50(45,60))");
        assert show(avl(50, 40, 70, 60, 80, 55).root).equals("60(50(40,55),70(-,80))");
        // LR 的中间状态：先对 30 左旋
        Node mid = bst(50, 30, 60, 20, 40, 45).root;
        for (Node x : List.of(mid.left.right, mid.left, mid)) update(x);
        mid.left = rotateLeft(mid.left);
        assert show(mid).equals("50(40(30(20,-),45),60)") : show(mid);
        // RL 的中间状态：先对 70 右旋
        mid = bst(50, 40, 70, 60, 80, 55).root;
        for (Node x : List.of(mid.right.left, mid.right, mid)) update(x);
        mid.right = rotateRight(mid.right);
        assert show(mid).equals("50(40,60(55,70(-,80)))") : show(mid);
        // LR 型只右旋一次，依旧失衡
        Node lr = fixLrWrong(bst(30, 10, 20).root);
        assert show(lr).equals("10(-,30(20,-))") && levels(lr) == 3;

        // 删除后左孩子两侧等高：必须按 LL 处理，当成 LR 会留下新的失衡
        Avl eq = avl(50, 30, 60, 20, 40, 70, 10, 45);
        assert show(eq.root).equals("50(30(20(10,-),40(-,45)),60(-,70))") && eq.log.isEmpty();
        eq.delete(70);
        assert eq.log.equals(List.of("LL@50")) && show(eq.root).equals("30(20(10,-),50(40(-,45),60))");
        Node eqWrong = avl(50, 30, 60, 20, 40, 70, 10, 45).root;
        eqWrong.right = new Node(60);
        eqWrong.left = rotateLeft(eqWrong.left);
        eqWrong = rotateRight(eqWrong);
        assert show(eqWrong).equals("40(30(20(10,-),-),50(45,60))") && checkAvl(eqWrong) == -1;

        // 逐步插入：{插入的键, 触发的旋转, 插入后的树}
        Avl a = new Avl();
        String[][] steps = {
                {"30", "", "30"},
                {"20", "", "30(20,-)"},
                {"10", "LL@30", "20(10,30)"},
                {"40", "", "20(10,30(-,40))"},
                {"50", "RR@30", "20(10,40(30,50))"},
                {"25", "RL@20", "30(20(10,25),40(-,50))"},
                {"5", "", "30(20(10(5,-),25),40(-,50))"},
                {"7", "LR@10", "30(20(7(5,10),25),40(-,50))"},
        };
        for (String[] step : steps) {
            a.log.clear();
            a.insert(Integer.parseInt(step[0]));
            assert String.join("", a.log).equals(step[1]) && show(a.root).equals(step[2]) : show(a.root);
        }

        // 高度上界
        long[] n = {0, 1, 2, 4, 7, 12, 20, 33};
        for (int h = 0; h < n.length; h++) assert minNodes(h) == n[h];
        assert minNodes(28) == 832_039 && minNodes(29) == 1_346_268 && maxHeight(1_000_000) == 28;

        for (int h = 1; h <= 40; h++) assert h < 1.4405 * Math.log(minNodes(h) + 2) / Math.log(2) - 0.3277;

        // 有序插入：BST 退化成链；随机顺序则高度约为 log n 的常数倍
        int[][] expect = {{1_000, 1_000, 27, 10, 12, 14}, {10_000, 10_000, 30, 14, 16, 18}};
        for (int[] e : expect) {
            int size = e[0];
            List<Integer> shuffled = new ArrayList<>();
            for (int i = 0; i < size; i++) shuffled.add(i);
            Bst s1 = new Bst(), s2 = new Bst();
            Avl v1 = new Avl(), v2 = new Avl();
            for (int k : shuffled) { s1.insert(k); v1.insert(k); }
            Collections.shuffle(shuffled, new Random(42));
            for (int k : shuffled) { s2.insert(k); v2.insert(k); }
            assert levels(s1.root) == e[1] && levels(s2.root) == e[2];
            assert levels(v1.root) == e[3] && levels(v2.root) == e[4] && maxHeight(size) == e[5];
        }

        // 斐波那契树删除一次，修复一路传到根
        int[] fixes = {2, 2, 3, 3, 4};
        for (int h = 5; h <= 9; h++) {
            Avl f = new Avl();
            f.root = fib(h, new int[]{1});
            int size = keys(f.root).size();
            assert size == minNodes(h) && checkAvl(f.root) == h;
            f.delete(size);
            assert f.fixes == fixes[h - 5] && checkAvl(f.root) == h - 1;
        }

        // 与 TreeSet 对拍
        Random r = new Random(42);
        int maxInsertFix = 0, maxDeleteFix = 0;
        for (int round = 0; round < 200; round++) {
            Avl x = new Avl();
            Bst y = new Bst();
            TreeSet<Integer> ref = new TreeSet<>();
            int range = 1 + r.nextInt(200);
            for (int op = 0; op < 400; op++) {
                int k = r.nextInt(range);
                if (r.nextInt(5) < 3) {
                    x.insert(k);
                    maxInsertFix = Math.max(maxInsertFix, x.fixes);
                    assert y.insert(k) == ref.add(k);
                } else {
                    x.delete(k);
                    maxDeleteFix = Math.max(maxDeleteFix, x.fixes);
                    y.delete(k);
                    ref.remove(k);
                }
                assert checkAvl(x.root) >= 0 && isBst(x.root) && isBst(y.root);
                assert levels(x.root) <= maxHeight(ref.size());
                assert y.contains(k) == ref.contains(k);
            }
            assert keys(x.root).equals(new ArrayList<>(ref)) && keys(y.root).equals(new ArrayList<>(ref));
        }
        assert maxInsertFix == 1 && maxDeleteFix == 3;
    }
}
