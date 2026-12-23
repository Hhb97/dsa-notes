import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class BinaryTreeDemo {

    static class Node {
        int val;
        Node left, right;

        Node(int val) { this.val = val; }

        Node(int val, Node left, Node right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    // ---------- 递归遍历 ----------

    static void preorder(Node x, List<Integer> out) {
        if (x == null) return;
        out.add(x.val);
        preorder(x.left, out);
        preorder(x.right, out);
    }

    static void inorder(Node x, List<Integer> out) {
        if (x == null) return;
        inorder(x.left, out);
        out.add(x.val);
        inorder(x.right, out);
    }

    static void postorder(Node x, List<Integer> out) {
        if (x == null) return;
        postorder(x.left, out);
        postorder(x.right, out);
        out.add(x.val);
    }

    // ---------- 迭代遍历 ----------

    static List<Integer> preorderIter(Node root) {
        List<Integer> out = new ArrayList<>();
        Deque<Node> stack = new ArrayDeque<>();
        if (root != null) stack.push(root);
        while (!stack.isEmpty()) {
            Node x = stack.pop();
            out.add(x.val);
            if (x.right != null) stack.push(x.right);
            if (x.left != null) stack.push(x.left);
        }
        return out;
    }

    static List<Integer> inorderIter(Node root) {
        List<Integer> out = new ArrayList<>();
        Deque<Node> stack = new ArrayDeque<>();
        Node cur = root;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            Node x = stack.pop();
            out.add(x.val);
            cur = x.right;
        }
        return out;
    }

    /** 记录中序迭代每次出栈前的栈（左底右顶）与弹出的值，只用于核对正文表格 */
    static List<String> inorderTrace(Node root) {
        List<String> out = new ArrayList<>();
        Deque<Node> stack = new ArrayDeque<>();
        Node cur = root;
        while (cur != null || !stack.isEmpty()) {
            for (; cur != null; cur = cur.left) stack.push(cur);
            StringBuilder sb = new StringBuilder();
            stack.descendingIterator().forEachRemaining(x -> sb.append(x.val).append(' '));
            Node x = stack.pop();
            out.add(sb.append("-> ").append(x.val).toString());
            cur = x.right;
        }
        return out;
    }

    static List<Integer> postorderIter(Node root) {
        List<Integer> out = new ArrayList<>();
        Deque<Node> stack = new ArrayDeque<>();
        Node cur = root, last = null;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            Node top = stack.peek();
            if (top.right != null && top.right != last) {
                cur = top.right;
            } else {
                out.add(top.val);
                last = stack.pop();
            }
        }
        return out;
    }

    /** 层序：每层一个列表 */
    static List<List<Integer>> levelOrder(Node root) {
        List<List<Integer>> levels = new ArrayList<>();
        Deque<Node> queue = new ArrayDeque<>();
        if (root != null) queue.offer(root);
        while (!queue.isEmpty()) {
            int size = queue.size();
            List<Integer> level = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                Node x = queue.poll();
                level.add(x.val);
                if (x.left != null) queue.offer(x.left);
                if (x.right != null) queue.offer(x.right);
            }
            levels.add(level);
        }
        return levels;
    }

    /** 错误示范：把 queue.size() 写进循环条件，层会混在一起 */
    static List<List<Integer>> levelOrderWrong(Node root) {
        List<List<Integer>> levels = new ArrayList<>();
        Deque<Node> queue = new ArrayDeque<>();
        if (root != null) queue.offer(root);
        while (!queue.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            for (int i = 0; i < queue.size(); i++) {
                Node x = queue.poll();
                level.add(x.val);
                if (x.left != null) queue.offer(x.left);
                if (x.right != null) queue.offer(x.right);
            }
            levels.add(level);
        }
        return levels;
    }

    // ---------- 由前序 + 中序重建 ----------

    static List<String> trace = new ArrayList<>();

    static Node build(int[] pre, int[] in) {
        Map<Integer, Integer> pos = new HashMap<>();
        for (int i = 0; i < in.length; i++) pos.put(in[i], i);
        return build(pre, 0, pre.length, 0, pos);
    }

    /** 用 pre[preLo, preHi) 建树；这棵子树的中序段从 inLo 开始，长度相同 */
    static Node build(int[] pre, int preLo, int preHi, int inLo, Map<Integer, Integer> pos) {
        if (preLo == preHi) return null;
        Node root = new Node(pre[preLo]);
        int leftSize = pos.get(root.val) - inLo;
        int split = preLo + 1 + leftSize;
        if (pre.length <= 8) trace.add(root.val + ":" + leftSize + ":" + (preHi - split));
        root.left = build(pre, preLo + 1, split, inLo, pos);
        root.right = build(pre, split, preHi, inLo + leftSize + 1, pos);
        return root;
    }

    // ---------- 从子树收集信息 ----------

    static int height(Node x) {
        if (x == null) return 0;
        return 1 + Math.max(height(x.left), height(x.right));
    }

    static int best;

    /** 直径：任意两节点间最长路径的边数 */
    static int diameter(Node root) {
        best = 0;
        depth(root);
        return best;
    }

    static int depth(Node x) {
        if (x == null) return 0;
        int l = depth(x.left);
        int r = depth(x.right);
        best = Math.max(best, l + r);
        return 1 + Math.max(l, r);
    }

    /** 错误示范：只算经过根的那条路径 */
    static int diameterWrong(Node root) {
        return root == null ? 0 : height(root.left) + height(root.right);
    }

    static long heightCalls;

    static int heightCounted(Node x) {
        heightCalls++;
        if (x == null) return 0;
        return 1 + Math.max(heightCounted(x.left), heightCounted(x.right));
    }

    /** 结果正确但慢：每个节点都重新求一遍左右高度 */
    static int diameterSlow(Node x) {
        if (x == null) return 0;
        int through = heightCounted(x.left) + heightCounted(x.right);
        return Math.max(through, Math.max(diameterSlow(x.left), diameterSlow(x.right)));
    }

    static Node lca(Node x, Node p, Node q) {
        if (x == null || x == p || x == q) return x;
        Node l = lca(x.left, p, q);
        Node r = lca(x.right, p, q);
        if (l != null && r != null) return x;
        return l != null ? l : r;
    }

    // ---------- 测试辅助 ----------

    static Node find(Node x, int v) {
        if (x == null || x.val == v) return x;
        Node l = find(x.left, v);
        return l != null ? l : find(x.right, v);
    }

    static boolean same(Node a, Node b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && same(a.left, b.left) && same(a.right, b.right);
    }

    /** {n0, n1, n2}：度为 0 / 1 / 2 的节点数 */
    static int[] degrees(Node x) {
        int[] c = new int[3];
        for (Deque<Node> s = push(x); !s.isEmpty(); ) {
            Node y = s.pop();
            int d = 0;
            if (y.left != null) { d++; s.push(y.left); }
            if (y.right != null) { d++; s.push(y.right); }
            c[d]++;
        }
        return c;
    }

    static Deque<Node> push(Node x) {
        Deque<Node> s = new ArrayDeque<>();
        if (x != null) s.push(x);
        return s;
    }

    static Node random(Random r, int[] vals, int lo, int hi) {
        if (lo == hi) return null;
        int leftSize = r.nextInt(hi - lo);
        return new Node(vals[lo], random(r, vals, lo + 1, lo + 1 + leftSize),
                random(r, vals, lo + 1 + leftSize, hi));
    }

    static List<Node> pathTo(Node x, Node target) {
        if (x == null) return null;
        if (x == target) return new ArrayList<>(List.of(x));
        List<Node> p = pathTo(x.left, target);
        if (p == null) p = pathTo(x.right, target);
        if (p != null) p.add(0, x);
        return p;
    }

    static int[] toArray(List<Integer> l) {
        return l.stream().mapToInt(Integer::intValue).toArray();
    }

    /** 顺序存储：根在 0，左右孩子在 2i+1、2i+2；返回最大下标 */
    static int maxIndex(Node x, int i) {
        if (x == null) return -1;
        return Math.max(i, Math.max(maxIndex(x.left, 2 * i + 1), maxIndex(x.right, 2 * i + 2)));
    }

    public static void main(String[] args) {
        // 正文的 8 个节点
        Node t = new Node(1,
                new Node(2, new Node(4), new Node(5, new Node(7), null)),
                new Node(3, null, new Node(6, new Node(8), null)));
        List<Integer> pre = new ArrayList<>(), in = new ArrayList<>(), post = new ArrayList<>();
        preorder(t, pre);
        inorder(t, in);
        postorder(t, post);
        assert pre.equals(List.of(1, 2, 4, 5, 7, 3, 6, 8));
        assert in.equals(List.of(4, 2, 7, 5, 1, 3, 8, 6));
        assert post.equals(List.of(4, 7, 5, 2, 8, 6, 3, 1));
        assert levelOrder(t).equals(List.of(List.of(1), List.of(2, 3), List.of(4, 5, 6), List.of(7, 8)));
        assert levelOrderWrong(t).equals(List.of(List.of(1, 2, 3), List.of(4, 5), List.of(6, 7), List.of(8)))
                : levelOrderWrong(t);
        assert Arrays.equals(degrees(t), new int[]{3, 3, 2});
        assert height(t) == 4 && diameter(t) == 6;
        assert maxIndex(t, 0) == 13;
        assert lca(t, find(t, 4), find(t, 7)).val == 2;
        assert lca(t, find(t, 7), find(t, 8)).val == 1;
        assert lca(t, find(t, 5), find(t, 7)).val == 5;

        assert lca(t, find(t, 5), new Node(99)).val == 5;      // 99 不在树里，照样返回 5
        assert inorderTrace(t).equals(List.of("1 2 4 -> 4", "1 2 -> 2", "1 5 7 -> 7", "1 5 -> 5",
                "1 -> 1", "3 -> 3", "6 8 -> 8", "6 -> 6"));

        // 重建：根:左子树大小:右子树大小
        assert same(build(toArray(pre), toArray(in)), t);
        assert trace.equals(List.of("1:4:3", "2:1:2", "4:0:0", "5:1:0", "7:0:0", "3:0:2", "6:1:0", "8:0:0")) : trace;

        // 直径不经过根
        Node d = new Node(1, new Node(2, new Node(3, new Node(4), null), new Node(5, null, new Node(6))), null);
        assert diameter(d) == 4 && diameterWrong(d) == 3;

        // 只有前序 + 后序：两棵不同的树
        Node a = new Node(1, new Node(2), null), b = new Node(1, null, new Node(2));
        List<Integer> a1 = new ArrayList<>(), b1 = new ArrayList<>(), a2 = new ArrayList<>(), b2 = new ArrayList<>();
        preorder(a, a1); preorder(b, b1); postorder(a, a2); postorder(b, b2);
        assert a1.equals(b1) && a2.equals(b2) && !same(a, b);

        // 空树与单节点
        assert preorderIter(null).isEmpty() && inorderIter(null).isEmpty() && postorderIter(null).isEmpty();
        assert levelOrder(null).isEmpty() && height(null) == 0 && diameter(new Node(1)) == 0;
        assert build(new int[0], new int[0]) == null;

        // 节点数与高度
        assert (1 << 20) - 1 == 1_048_575 && (1 << 19) - 1 < 1_000_000;
        // 只有右孩子的 8 节点链，最后一个下标 254，需要 255 个格子
        Node chain8 = null;
        for (int i = 8; i >= 1; i--) chain8 = new Node(i, null, chain8);
        assert maxIndex(chain8, 0) == 254;

        // 朴素直径在链上的高度调用次数：n(n+1)
        Node chain = null;
        for (int i = 1000; i >= 1; i--) chain = new Node(i, null, chain);
        assert diameterSlow(chain) == 999 && heightCalls == 1000L * 1001 : heightCalls;
        assert diameter(chain) == 999;

        // 百万节点的链：递归爆栈，迭代没事
        Node deep = null;
        for (int i = 1_000_000; i >= 1; i--) deep = new Node(i, null, deep);
        boolean overflow = false;
        try {
            inorder(deep, new ArrayList<>());
        } catch (StackOverflowError e) {
            overflow = true;
        }
        assert overflow;
        assert inorderIter(deep).size() == 1_000_000 && postorderIter(deep).size() == 1_000_000;

        // 随机树对拍
        Random r = new Random(42);
        for (int round = 0; round < 5_000; round++) {
            int n = r.nextInt(30);
            int[] vals = new int[n];
            for (int i = 0; i < n; i++) vals[i] = i;
            for (int i = n - 1; i > 0; i--) {
                int j = r.nextInt(i + 1), x = vals[i];
                vals[i] = vals[j];
                vals[j] = x;
            }
            Node root = random(r, vals, 0, n);
            List<Integer> p = new ArrayList<>(), q = new ArrayList<>(), s = new ArrayList<>();
            preorder(root, p);
            inorder(root, q);
            postorder(root, s);
            assert p.equals(preorderIter(root)) && q.equals(inorderIter(root)) && s.equals(postorderIter(root));
            assert same(root, build(toArray(p), toArray(q)));
            assert diameter(root) == diameterSlow(root);
            if (n == 0) continue;
            int[] c = degrees(root);
            assert c[0] == c[2] + 1 && c[0] + c[1] + c[2] == n;
            int h = height(root);
            assert levelOrder(root).size() == h && n <= (1 << h) - 1;
            assert h >= 32 - Integer.numberOfLeadingZeros(n);
            Node u = find(root, r.nextInt(n)), v = find(root, r.nextInt(n));
            List<Node> pu = pathTo(root, u), pv = pathTo(root, v);
            Node common = null;
            for (int i = 0; i < Math.min(pu.size(), pv.size()) && pu.get(i) == pv.get(i); i++) common = pu.get(i);
            assert lca(root, u, v) == common;
        }
    }
}
