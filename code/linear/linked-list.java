import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Random;

public class LinkedListDemo {

    static class Node {
        int val;
        Node next;

        Node(int val) { this.val = val; }

        Node(int val, Node next) { this.val = val; this.next = next; }
    }

    /** 双向循环链表：一个哨兵节点，空表时前后都指向自己 */
    static class DoublyList {
        static class DNode {
            int val;
            DNode prev, next;
        }

        final DNode head = new DNode();

        DoublyList() { head.prev = head.next = head; }

        DNode addLast(int val) {
            DNode x = new DNode();
            x.val = val;
            x.prev = head.prev;
            x.next = head;
            head.prev.next = x;
            head.prev = x;
            return x;
        }

        void unlink(DNode x) {
            x.prev.next = x.next;
            x.next.prev = x.prev;
        }

        List<Integer> toList() {
            List<Integer> out = new ArrayList<>();
            for (DNode x = head.next; x != head; x = x.next) out.add(x.val);
            return out;
        }
    }

    /** 删除所有值为 val 的节点 */
    static Node removeAll(Node head, int val) {
        Node dummy = new Node(0, head);
        Node prev = dummy;
        while (prev.next != null) {
            if (prev.next.val == val) prev.next = prev.next.next;
            else prev = prev.next;
        }
        return dummy.next;
    }

    /** 反例：删除后也前进，连续两个目标会漏掉一个 */
    static Node removeAllWrong(Node head, int val) {
        Node dummy = new Node(0, head);
        for (Node prev = dummy; prev != null && prev.next != null; prev = prev.next) {
            if (prev.next.val == val) prev.next = prev.next.next;
        }
        return dummy.next;
    }

    static Node reverse(Node head) {
        Node prev = null, cur = head;
        while (cur != null) {
            Node next = cur.next;
            cur.next = prev;
            prev = cur;
            cur = next;
        }
        return prev;
    }

    static Node reverseRecursive(Node head) {
        if (head == null || head.next == null) return head;
        Node newHead = reverseRecursive(head.next);
        head.next.next = head;
        head.next = null;
        return newHead;
    }

    /** 偶数个节点时返回后一个中点 */
    static Node middle(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    /** 返回环的入口，没有环返回 null */
    static Node cycleEntry(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                Node p = head;
                while (p != slow) {
                    p = p.next;
                    slow = slow.next;
                }
                return p;
            }
        }
        return null;
    }

    static Node merge(Node a, Node b) {
        Node dummy = new Node(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) {
                tail.next = a;
                a = a.next;
            } else {
                tail.next = b;
                b = b.next;
            }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;
        return dummy.next;
    }

    /** 删除倒数第 n 个节点（1 <= n <= 长度） */
    static Node removeNthFromEnd(Node head, int n) {
        Node dummy = new Node(0, head);
        Node fast = dummy, slow = dummy;
        for (int i = 0; i < n; i++) fast = fast.next;
        while (fast.next != null) {
            fast = fast.next;
            slow = slow.next;
        }
        slow.next = slow.next.next;
        return dummy.next;
    }

    /** LinkedList.node(index) 走的步数：从较近的一端出发 */
    static int stepsToNode(int index, int size) {
        return index < (size >> 1) ? index : size - 1 - index;
    }

    static Node of(int... vals) {
        Node dummy = new Node(0), tail = dummy;
        for (int v : vals) tail = tail.next = new Node(v);
        return dummy.next;
    }

    static List<Integer> toList(Node head) {
        List<Integer> out = new ArrayList<>();
        for (Node x = head; x != null; x = x.next) out.add(x.val);
        return out;
    }

    public static void main(String[] args) {
        assert toList(removeAll(of(6, 6, 1, 6, 2), 6)).equals(List.of(1, 2));
        assert toList(removeAllWrong(of(6, 6, 1, 6, 2), 6)).equals(List.of(6, 1, 2));
        assert removeAll(null, 1) == null && removeAll(of(1, 1), 1) == null;

        DoublyList d = new DoublyList();
        d.addLast(10);
        DoublyList.DNode x20 = d.addLast(20);
        d.addLast(30);
        assert d.toList().equals(List.of(10, 20, 30));
        d.unlink(x20);
        assert d.toList().equals(List.of(10, 30)) && d.head.prev.prev.val == 10;

        // 反转逐步状态
        Node prev = null, cur = of(1, 2, 3, 4);
        List<List<Integer>> prevStates = new ArrayList<>(), curStates = new ArrayList<>();
        while (cur != null) {
            Node next = cur.next;
            cur.next = prev;
            prev = cur;
            cur = next;
            prevStates.add(toList(prev));
            curStates.add(toList(cur));
        }
        assert prevStates.equals(List.of(List.of(1), List.of(2, 1), List.of(3, 2, 1), List.of(4, 3, 2, 1)));
        assert curStates.equals(List.of(List.of(2, 3, 4), List.of(3, 4), List.of(4), List.of()));
        assert toList(reverseRecursive(of(1, 2, 3, 4))).equals(List.of(4, 3, 2, 1));
        assert reverse(null) == null && reverseRecursive(null) == null;

        // 递归反转会栈溢出，迭代不会
        int[] many = new int[1_000_000];
        boolean overflow = false;
        try {
            reverseRecursive(of(many));
        } catch (StackOverflowError e) {
            overflow = true;
        }
        assert overflow && reverse(of(many)) != null;

        assert middle(of(1, 2, 3, 4, 5)).val == 3 && middle(of(1, 2, 3, 4)).val == 3;

        // 环：1→2→3→4→5→6→3，a = 2，c = 4
        Node[] n = new Node[7];
        for (int i = 6; i >= 1; i--) n[i] = new Node(i, i == 6 ? null : n[i + 1]);
        n[6].next = n[3];
        assert cycleEntry(n[1]) == n[3];
        Node slow = n[1], fast = n[1];
        StringBuilder trace = new StringBuilder();
        do {
            slow = slow.next;
            fast = fast.next.next;
            trace.append(slow.val).append('/').append(fast.val).append(' ');
        } while (slow != fast);
        assert trace.toString().equals("2/3 3/5 4/3 5/5 ") : trace;
        // 任意 a、c 都成立，且慢指针在入环后一圈之内被追上
        for (int a = 0; a <= 12; a++) {
            for (int c = 1; c <= 12; c++) {
                Node[] m = new Node[a + c];
                for (int i = a + c - 1; i >= 0; i--) m[i] = new Node(i, i == a + c - 1 ? null : m[i + 1]);
                m[a + c - 1].next = m[a];
                assert cycleEntry(m[0]) == m[a];
                int steps = 0;
                Node s = m[0], f = m[0];
                do {
                    s = s.next;
                    f = f.next.next;
                    steps++;
                } while (s != f);
                assert steps % c == 0 && steps <= a + c;
            }
        }
        // 快指针每次走 3 步：a = 1、c = 4 时第 2 步相遇，但从相遇点走 a 步到不了入口
        Node[] q = new Node[5];
        for (int i = 4; i >= 0; i--) q[i] = new Node(i, i == 4 ? null : q[i + 1]);
        q[4].next = q[1];
        Node s1 = q[0].next.next, s3 = q[0].next.next.next.next.next.next;
        assert q[0].next != q[0].next.next.next && s1 == s3 && s1 == q[2] && s1.next != q[1];
        assert cycleEntry(of(1, 2, 3)) == null && cycleEntry(null) == null;

        assert toList(merge(of(1, 3, 6), of(2, 3, 4, 9))).equals(List.of(1, 2, 3, 3, 4, 6, 9));
        assert toList(removeNthFromEnd(of(1, 2, 3, 4, 5), 2)).equals(List.of(1, 2, 3, 5));
        assert toList(removeNthFromEnd(of(1, 2, 3, 4, 5), 5)).equals(List.of(2, 3, 4, 5));
        assert removeNthFromEnd(of(1), 1) == null;

        // 用下标遍历 LinkedList 的总步数
        long steps = 0;
        for (int i = 0; i < 100_000; i++) steps += stepsToNode(i, 100_000);
        assert steps == 2_499_950_000L;
        assert stepsToNode(50_000, 100_000) == 49_999;

        LinkedList<Integer> jdk = new LinkedList<>(List.of(1, 2, 3, 4));
        for (ListIterator<Integer> it = jdk.listIterator(); it.hasNext(); )
            if (it.next() % 2 == 0) it.remove();
        assert jdk.equals(List.of(1, 3));

        // 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 20_000; t++) {
            int[] a = r.ints(r.nextInt(9), 0, 5).toArray(), b = r.ints(r.nextInt(9), 0, 5).toArray();
            List<Integer> la = toList(of(a));
            List<Integer> rev = new ArrayList<>(la);
            java.util.Collections.reverse(rev);
            assert toList(reverse(of(a))).equals(rev) && toList(reverseRecursive(of(a))).equals(rev);
            if (a.length > 0) {
                Node h = of(a), mid = h;
                for (int i = 0; i < a.length / 2; i++) mid = mid.next;
                assert middle(h) == mid;
                int k = 1 + r.nextInt(a.length);
                List<Integer> del = new ArrayList<>(la);
                del.remove(a.length - k);
                assert toList(removeNthFromEnd(of(a), k)).equals(del);
            }
            List<Integer> kept = new ArrayList<>(la);
            kept.removeIf(v -> v == 2);
            assert toList(removeAll(of(a), 2)).equals(kept);
            java.util.Arrays.sort(a);
            java.util.Arrays.sort(b);
            List<Integer> both = new ArrayList<>(toList(of(a)));
            both.addAll(toList(of(b)));
            java.util.Collections.sort(both);
            assert toList(merge(of(a), of(b))).equals(both);
        }
    }
}
