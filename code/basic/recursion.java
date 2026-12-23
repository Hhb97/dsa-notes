import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class RecursionDemo {

    static long factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    static int calls;                       // 统计调用次数
    static int[] callsOf = new int[64];     // callsOf[k]：fib(k) 被调用几次

    static long fib(int n) {
        calls++;
        callsOf[n]++;
        if (n < 2) return n;
        return fib(n - 1) + fib(n - 2);
    }

    static long fibMemo(int n, long[] memo) {
        calls++;
        if (n < 2) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    /** 约定：返回 x 的 n 次方，n >= 0 */
    static long power(long x, int n) {
        calls++;
        if (n == 0) return 1;
        long half = power(x, n / 2);        // 相信它：half 就是 x^(n/2)
        return n % 2 == 0 ? half * half : half * half * x;
    }

    /** 反例：同一个子问题算了两遍，退化成 O(n) */
    static long powerWrong(long x, int n) {
        calls++;
        if (n == 0) return 1;
        long r = powerWrong(x, n / 2) * powerWrong(x, n / 2);
        return n % 2 == 0 ? r : r * x;
    }

    static class Node {
        int val;
        Node next;
        Node(int val, Node next) { this.val = val; this.next = next; }
    }

    /** 约定：反转以 head 开头的链表，返回新的头节点 */
    static Node reverse(Node head) {
        if (head == null || head.next == null) return head;
        Node newHead = reverse(head.next);  // 相信它：head.next 之后已经反转好
        head.next.next = head;              // 原来的第二个节点现在是尾巴，接上 head
        head.next = null;
        return newHead;
    }

    /** 约定：把 n 个盘子从 from 移到 to，借助 via */
    static void hanoi(int n, char from, char to, char via, List<String> out) {
        if (n == 0) return;
        hanoi(n - 1, from, via, to, out);
        out.add(n + ":" + from + ">" + to);
        hanoi(n - 1, via, to, from, out);
    }

    /** state 表示这一帧执行到哪一步：0 刚进入，1 左侧子问题已完成 */
    static class Frame {
        final int n;
        final char from, to, via;
        int state = 0;
        Frame(int n, char from, char to, char via) {
            this.n = n; this.from = from; this.to = to; this.via = via;
        }
    }

    static int maxStack;

    static List<String> hanoiIterative(int n) {
        List<String> out = new ArrayList<>();
        Deque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(n, 'A', 'C', 'B'));
        while (!stack.isEmpty()) {
            maxStack = Math.max(maxStack, stack.size());
            Frame f = stack.peek();
            if (f.n == 0) {
                stack.pop();                                    // 终止条件：直接返回
            } else if (f.state == 0) {
                f.state = 1;                                    // 记住：回来后从第 1 步继续
                stack.push(new Frame(f.n - 1, f.from, f.via, f.to));
            } else {
                out.add(f.n + ":" + f.from + ">" + f.to);
                stack.pop();                                    // 第二个调用是最后一步，本帧可以先丢掉
                stack.push(new Frame(f.n - 1, f.via, f.to, f.from));
            }
        }
        return out;
    }

    static int depth;

    static void dive() {
        depth++;
        dive();
    }

    /** 在指定栈大小的线程里一直递归，返回溢出时的深度 */
    static int overflowDepth(long stackBytes) throws InterruptedException {
        depth = 0;
        Thread t = new Thread(null, () -> {
            try {
                dive();
            } catch (StackOverflowError expected) {
                // depth 停在溢出的那一层
            }
        }, "deep", stackBytes);
        t.start();
        t.join();
        return depth;
    }

    /** 尾递归：递归调用是最后一步，返回后没有别的运算 */
    static long sumTail(int n, long acc) {
        if (n == 0) return acc;
        return sumTail(n - 1, acc + n);
    }

    /** 尾递归手工改成循环：参数变成变量，调用变成赋值 */
    static long sumLoop(int n) {
        long acc = 0;
        while (n != 0) {
            acc += n;
            n--;
        }
        return acc;
    }

    static boolean tailOverflows(int n) throws InterruptedException {
        boolean[] overflow = {false};
        Thread t = new Thread(null, () -> {
            try {
                sumTail(n, 0);
            } catch (StackOverflowError e) {
                overflow[0] = true;
            }
        }, "tail", 1 << 20);
        t.start();
        t.join();
        return overflow[0];
    }

    static Node listOf(int... values) {
        Node head = null;
        for (int i = values.length - 1; i >= 0; i--) head = new Node(values[i], head);
        return head;
    }

    static String text(Node head) {
        StringBuilder sb = new StringBuilder();
        for (Node p = head; p != null; p = p.next) sb.append(p.val);
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        assert factorial(4) == 24 && factorial(0) == 1 && factorial(1) == 1;

        assert fib(5) == 5 && calls == 15;
        assert callsOf[5] == 1 && callsOf[4] == 1 && callsOf[3] == 2;
        assert callsOf[2] == 3 && callsOf[1] == 5 && callsOf[0] == 3;
        calls = 0;
        assert fibMemo(5, new long[6]) == 5 && calls == 9;
        calls = 0;
        assert fib(30) == 832_040 && calls == 2_692_537;
        calls = 0;
        assert fibMemo(30, new long[31]) == 832_040 && calls == 59;
        long[] f = new long[30];
        f[1] = 1;
        for (int i = 2; i < 30; i++) f[i] = f[i - 1] + f[i - 2];
        for (int n = 1; n < 28; n++) {               // 调用次数 = 2·fib(n+1) − 1
            calls = 0;
            assert fib(n) == f[n] && calls == 2 * f[n + 1] - 1;
        }

        calls = 0;
        assert power(2, 10) == 1024 && calls == 5;
        calls = 0;
        assert powerWrong(2, 10) == 1024 && calls == 31;
        calls = 0;
        assert power(1, 1_000_000) == 1 && calls == 21;
        calls = 0;
        assert powerWrong(1, 1_000_000) == 1 && calls == 2_097_151;
        assert power(3, 0) == 1 && power(3, 13) == 1_594_323;

        assert text(reverse(listOf(1, 2, 3, 4))).equals("4321");
        assert reverse(null) == null && text(reverse(listOf(7))).equals("7");

        List<String> moves = new ArrayList<>();
        hanoi(3, 'A', 'C', 'B', moves);
        assert moves.equals(List.of("1:A>C", "2:A>B", "1:C>B", "3:A>C", "1:B>A", "2:B>C", "1:A>C"));
        assert hanoiIterative(2).equals(List.of("1:A>B", "2:A>C", "1:B>C"));
        maxStack = 0;
        assert hanoiIterative(3).equals(moves) && maxStack == 4;
        for (int n = 0; n <= 14; n++) {
            List<String> rec = new ArrayList<>();
            hanoi(n, 'A', 'C', 'B', rec);
            assert rec.size() == (1 << n) - 1;
            assert hanoiIterative(n).equals(rec);
            checkLegal(n, rec);
        }

        int small = overflowDepth(256 * 1024), large = overflowDepth(8 * 1024 * 1024);
        assert large > small && small > 0;

        assert sumTail(1000, 0) == 500_500 && sumLoop(1000) == 500_500;
        assert sumLoop(10_000_000) == 50_000_005_000_000L;
        assert tailOverflows(10_000_000);            // JVM 不做尾调用优化

        Random r = new Random(42);
        for (int t = 0; t < 2000; t++) {
            int x = r.nextInt(7) - 3, n = r.nextInt(20);
            long expect = 1;
            for (int i = 0; i < n; i++) expect *= x;
            assert power(x, n) == expect && powerWrong(x, n) == expect;
        }
    }

    /** 模拟搬运，保证大盘从不压在小盘上，且最后都在 C */
    static void checkLegal(int n, List<String> moves) {
        List<Deque<Integer>> pegs = List.of(new ArrayDeque<>(), new ArrayDeque<>(), new ArrayDeque<>());
        for (int i = n; i >= 1; i--) pegs.get(0).push(i);
        for (String m : moves) {
            int len = m.length();
            int disk = pegs.get(m.charAt(len - 3) - 'A').pop();
            assert disk == Integer.parseInt(m.substring(0, m.indexOf(':')));
            Deque<Integer> to = pegs.get(m.charAt(len - 1) - 'A');
            assert to.isEmpty() || to.peek() > disk;
            to.push(disk);
        }
        assert pegs.get(2).size() == n;
    }
}
