import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class TrieUnionFindDemo {

    // ---------- 字典树：只含小写字母 ----------

    static class Trie {
        static class Node {
            Node[] next = new Node[26];
            int pass;                // 有多少个单词经过（或停在）这个节点
            boolean end;             // 有单词在这里结束
        }

        final Node root = new Node();
        int nodes = 1;               // 含根

        void insert(String word) {
            if (contains(word)) return;
            Node x = root;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (x.next[c] == null) {
                    x.next[c] = new Node();
                    nodes++;
                }
                x = x.next[c];
                x.pass++;
            }
            x.end = true;
        }

        /** 沿着 s 走到底，中途断了返回 null */
        Node walk(String s) {
            Node x = root;
            for (int i = 0; i < s.length() && x != null; i++) {
                x = x.next[s.charAt(i) - 'a'];
            }
            return x;
        }

        boolean contains(String word) {
            Node x = walk(word);
            return x != null && x.end;
        }

        boolean startsWith(String prefix) {
            return walk(prefix) != null;
        }

        int countPrefix(String prefix) {
            Node x = walk(prefix);
            return x == null ? 0 : x.pass;
        }

        void delete(String word) {
            if (!contains(word)) return;
            Node x = root;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (--x.next[c].pass == 0) {          // 没有别的单词用它，整段摘掉
                    nodes -= word.length() - i;
                    x.next[c] = null;
                    return;
                }
                x = x.next[c];
            }
            x.end = false;
        }
    }

    /** 字符集很大时用 Map 存孩子；没有孩子的节点不建 Map */
    static class MapTrie {
        static class Node {
            Map<Character, Node> next;
            boolean end;
        }

        final Node root = new Node();

        void insert(String word) {
            Node x = root;
            for (char c : word.toCharArray()) {
                if (x.next == null) x.next = new HashMap<>(4);
                x = x.next.computeIfAbsent(c, k -> new Node());
            }
            x.end = true;
        }

        boolean contains(String word) {
            Node x = root;
            for (char c : word.toCharArray()) {
                if (x.next == null || (x = x.next.get(c)) == null) return false;
            }
            return x.end;
        }
    }

    // ---------- 并查集 ----------

    static class UnionFind {
        final int[] parent, size;
        int count;                   // 当前有几个集合
        final boolean compress, bySize;
        long steps;                  // find 沿父指针走了多少步

        UnionFind(int n) { this(n, true, true); }

        UnionFind(int n, boolean compress, boolean bySize) {
            this.compress = compress;
            this.bySize = bySize;
            parent = new int[n];
            size = new int[n];
            count = n;
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
                steps++;
            }
            while (compress && parent[x] != root) {
                int up = parent[x];
                parent[x] = root;
                x = up;
            }
            return root;
        }

        /** 本来就在同一个集合时返回 false */
        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (bySize && size[ra] < size[rb]) {
                int t = ra;
                ra = rb;
                rb = t;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
            count--;
            return true;
        }

        boolean connected(int a, int b) { return find(a) == find(b); }

        int depth(int x) {
            int d = 0;
            for (; parent[x] != x; x = parent[x]) d++;
            return d;
        }
    }

    /** 无向图里第一条让图出现环的边；没有环返回 null */
    static int[] firstCycleEdge(int n, int[][] edges) {
        UnionFind uf = new UnionFind(n);
        for (int[] e : edges) {
            if (!uf.union(e[0], e[1])) return e;
        }
        return null;
    }

    /** 带权并查集：diff[x] = 值(x) - 值(parent[x]) */
    static class WeightedUnionFind {
        final int[] parent, size;
        final long[] diff;

        WeightedUnionFind(int n) {
            parent = new int[n];
            size = new int[n];
            diff = new long[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] == x) return x;
            int p = parent[x];
            int root = find(p);
            diff[x] += diff[p];
            parent[x] = root;
            return root;
        }

        /** 声明 值(b) - 值(a) = d；与已知信息矛盾时返回 false */
        boolean union(int a, int b, long d) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return diff[b] - diff[a] == d;
            long w = diff[a] + d - diff[b];           // 值(rb) - 值(ra)
            if (size[ra] < size[rb]) {
                int t = ra;
                ra = rb;
                rb = t;
                w = -w;
            }
            parent[rb] = ra;
            diff[rb] = w;
            size[ra] += size[rb];
            return true;
        }

        /** 值(b) - 值(a)；没有关系时返回 null */
        Long query(int a, int b) {
            return find(a) == find(b) ? diff[b] - diff[a] : null;
        }
    }

    public static void main(String[] args) {
        // 正文的 6 个单词
        String[] words = {"car", "card", "care", "cat", "do", "dog"};
        int[] nodesAfter = {4, 5, 6, 7, 9, 10};
        Trie t = new Trie();
        int chars = 0;
        for (int i = 0; i < words.length; i++) {
            t.insert(words[i]);
            chars += words[i].length();
            assert t.nodes == nodesAfter[i];
        }
        assert chars == 19;
        assert t.contains("car") && !t.contains("ca") && t.startsWith("ca") && !t.startsWith("cu");
        assert t.countPrefix("ca") == 4 && t.countPrefix("car") == 3 && t.countPrefix("do") == 2;
        t.insert("car");
        assert t.countPrefix("car") == 3 && t.nodes == 10;
        t.delete("care");
        assert t.nodes == 9 && t.contains("car") && t.contains("card") && !t.startsWith("care");
        t.delete("car");
        assert t.nodes == 9 && !t.contains("car") && t.contains("card");
        t.delete("dog");
        assert t.nodes == 8 && t.contains("do");
        assert !t.contains("") && new Trie().walk("a") == null;

        // 随机单词对拍
        Random r = new Random(42);
        for (int round = 0; round < 300; round++) {
            Trie x = new Trie();
            Set<String> ref = new HashSet<>();
            MapTrie y = new MapTrie();
            Set<String> added = new HashSet<>();
            for (int op = 0; op < 100; op++) {
                StringBuilder sb = new StringBuilder();
                for (int i = 1 + r.nextInt(5); i > 0; i--) sb.append((char) ('a' + r.nextInt(3)));
                String w = sb.toString();
                if (r.nextInt(3) > 0) {
                    x.insert(w);
                    ref.add(w);
                    y.insert(w);
                    added.add(w);
                } else {
                    x.delete(w);
                    ref.remove(w);
                }
                String q = w.substring(0, 1 + r.nextInt(w.length()));
                assert x.contains(q) == ref.contains(q) && y.contains(q) == added.contains(q);
                int cnt = 0;
                Set<String> prefixes = new HashSet<>(Set.of(""));
                for (String s : ref) {
                    if (s.startsWith(q)) cnt++;
                    for (int i = 1; i <= s.length(); i++) prefixes.add(s.substring(0, i));
                }
                assert x.countPrefix(q) == cnt && x.startsWith(q) == (cnt > 0);
                assert x.nodes == prefixes.size();
            }
        }

        // 并查集：逐步合并
        UnionFind uf = new UnionFind(8);
        int[][] pairs = {{0, 1}, {2, 3}, {0, 2}, {4, 5}, {6, 7}, {4, 6}, {0, 4}};
        String[] parents = {
                "[0, 0, 2, 3, 4, 5, 6, 7]",
                "[0, 0, 2, 2, 4, 5, 6, 7]",
                "[0, 0, 0, 2, 4, 5, 6, 7]",
                "[0, 0, 0, 2, 4, 4, 6, 7]",
                "[0, 0, 0, 2, 4, 4, 6, 6]",
                "[0, 0, 0, 2, 4, 4, 4, 6]",
                "[0, 0, 0, 2, 0, 4, 4, 6]",
        };
        for (int i = 0; i < pairs.length; i++) {
            assert uf.union(pairs[i][0], pairs[i][1]);
            assert Arrays.toString(uf.parent).equals(parents[i]) && uf.count == 7 - i;
        }
        assert uf.depth(7) == 3 && uf.size[0] == 8;
        assert uf.find(7) == 0 && Arrays.toString(uf.parent).equals("[0, 0, 0, 2, 0, 4, 0, 0]");
        assert uf.connected(3, 5) && Arrays.toString(uf.parent).equals("[0, 0, 0, 0, 0, 0, 0, 0]");
        assert !uf.union(3, 5) && uf.count == 1;

        // 找环
        int[] e = firstCycleEdge(5, new int[][]{{0, 1}, {1, 2}, {3, 4}, {2, 0}, {2, 3}});
        assert Arrays.equals(e, new int[]{2, 0});
        assert firstCycleEdge(3, new int[][]{{0, 1}, {1, 2}}) == null;

        // 四种组合的 find 总步数：{链状合并, 随机合并}
        int n = 10_000;
        long[][] steps = {{49_995_000, 7_592_671}, {19_997, 48_372}, {19_996, 34_755}, {19_996, 24_408}};
        for (int k = 0; k < 4; k++) {
            Random q = new Random(42);
            boolean compress = (k & 1) == 1, bySize = k >= 2;
            UnionFind chain = new UnionFind(n, compress, bySize), rnd = new UnionFind(n, compress, bySize);
            for (int i = 1; i < n; i++) chain.union(i, i - 1);
            for (int i = 0; i < n; i++) rnd.union(q.nextInt(n), q.nextInt(n));
            for (int i = 0; i < n; i++) {
                chain.find(i);
                rnd.find(i);
                assert !bySize || rnd.depth(i) <= Math.log(n) / Math.log(2);
            }
            assert chain.steps == steps[k][0] && rnd.steps == steps[k][1];
        }

        // 随机合并，与逐个改标签的朴素做法对拍
        for (int round = 0; round < 300; round++) {
            int size = 1 + r.nextInt(40);
            UnionFind x = new UnionFind(size);
            WeightedUnionFind y = new WeightedUnionFind(size);
            int[] label = new int[size], value = new int[size];
            for (int i = 0; i < size; i++) {
                label[i] = i;
                value[i] = r.nextInt(1000);
            }
            for (int op = 0; op < 60; op++) {
                int p = r.nextInt(size), q = r.nextInt(size);
                boolean joined = label[p] == label[q];
                Long gap = y.query(p, q);
                assert x.connected(p, q) == joined && (gap != null) == joined;
                assert !joined || gap == value[q] - value[p];
                assert !joined || !y.union(p, q, value[q] - value[p] + 1);
                assert x.union(p, q) != joined && y.union(p, q, value[q] - value[p]);
                int from = label[q], to = label[p];
                for (int i = 0; i < size; i++) if (label[i] == from) label[i] = to;
                assert x.count == Arrays.stream(label).distinct().count();
            }
        }

        // 带权
        WeightedUnionFind w = new WeightedUnionFind(5);
        assert w.union(0, 1, 3) && w.union(1, 2, 4) && w.union(3, 4, 10);
        assert w.query(0, 2) == 7 && w.query(0, 3) == null;
        assert w.union(2, 4, -5);
        assert w.query(0, 3) == -8;
        assert !w.union(0, 4, 9) && w.union(0, 4, 2);
    }
}
