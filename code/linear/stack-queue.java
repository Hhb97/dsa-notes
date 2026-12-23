import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Stack;

public class StackQueueDemo {

    static boolean isValid(String s) {
        Map<Character, Character> pair = Map.of(')', '(', ']', '[', '}', '{');
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (!pair.containsKey(c)) stack.push(c);
            else if (stack.isEmpty() || !stack.pop().equals(pair.get(c))) return false;
        }
        return stack.isEmpty();
    }

    /** 反例：只数左右括号个数，识别不了 ([)] 这种交叉 */
    static boolean isValidWrong(String s) {
        int[] count = new int[3];
        for (char c : s.toCharArray()) {
            int open = "([{".indexOf(c);
            if (open >= 0) count[open]++;
            else if (--count[")]}".indexOf(c)] < 0) return false;
        }
        return count[0] == 0 && count[1] == 0 && count[2] == 0;
    }

    /** 中缀表达式求值：非负整数、+ - * / 与圆括号，无空格 */
    static int evaluate(String s) {
        Deque<Integer> nums = new ArrayDeque<>();
        Deque<Character> ops = new ArrayDeque<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) {
                int v = 0;
                while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + s.charAt(i++) - '0';
                i--;
                nums.push(v);
            } else if (c == '(') {
                ops.push(c);
            } else if (c == ')') {
                while (ops.peek() != '(') apply(nums, ops.pop());
                ops.pop();
            } else {
                while (!ops.isEmpty() && rank(ops.peek()) >= rank(c)) apply(nums, ops.pop());
                ops.push(c);
            }
        }
        while (!ops.isEmpty()) apply(nums, ops.pop());
        return nums.pop();
    }

    static int rank(char op) {
        return op == '(' ? 0 : op == '+' || op == '-' ? 1 : 2;
    }

    static void apply(Deque<Integer> nums, char op) {
        int b = nums.pop(), a = nums.pop();
        nums.push(switch (op) {
            case '+' -> a + b;
            case '-' -> a - b;
            case '*' -> a * b;
            default -> a / b;
        });
    }

    /** 循环队列：故意空一格来区分空和满 */
    static class RingQueue {
        final int[] data;
        int head, tail;

        RingQueue(int capacity) { data = new int[capacity + 1]; }

        boolean isEmpty() { return head == tail; }

        boolean isFull() { return (tail + 1) % data.length == head; }

        int size() { return (tail - head + data.length) % data.length; }

        boolean offer(int x) {
            if (isFull()) return false;
            data[tail] = x;
            tail = (tail + 1) % data.length;
            return true;
        }

        int poll() {
            if (isEmpty()) throw new IllegalStateException("empty");
            int x = data[head];
            head = (head + 1) % data.length;
            return x;
        }
    }

    /** 两个栈实现队列 */
    static class TwoStackQueue {
        final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
        int moves;

        void offer(int x) { in.push(x); }

        int poll() {
            if (out.isEmpty()) {
                while (!in.isEmpty()) {
                    out.push(in.pop());
                    moves++;
                }
            }
            return out.pop();
        }
    }

    /** 反例：out 还没空就倒，顺序会乱 */
    static class TwoStackQueueWrong extends TwoStackQueue {
        @Override
        int poll() {
            while (!in.isEmpty()) out.push(in.pop());
            return out.pop();
        }
    }

    /** 每个元素右边第一个比它大的值，没有则为 -1 */
    static int[] nextGreater(int[] a) {
        int[] ans = new int[a.length];
        Arrays.fill(ans, -1);
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            while (!stack.isEmpty() && a[stack.peek()] < a[i]) ans[stack.pop()] = a[i];
            stack.push(i);
        }
        return ans;
    }

    static int largestRectangle(int[] h) {
        int best = 0;
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i <= h.length; i++) {
            int cur = i == h.length ? 0 : h[i];
            while (!stack.isEmpty() && h[stack.peek()] >= cur) {
                int height = h[stack.pop()];
                int left = stack.isEmpty() ? -1 : stack.peek();
                best = Math.max(best, height * (i - left - 1));
            }
            stack.push(i);
        }
        return best;
    }

    static int[] maxSlidingWindow(int[] a, int k) {
        int[] ans = new int[a.length - k + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();
            dq.offerLast(i);
            if (i >= k - 1) ans[i - k + 1] = a[dq.peekFirst()];
        }
        return ans;
    }

    public static void main(String[] args) {
        assert isValid("{[()]}") && !isValid("([)]") && !isValid("(") && !isValid(")") && isValid("");
        assert isValidWrong("([)]");

        assert evaluate("3+4*(8-6)/2") == 7 && evaluate("8-3-2") == 3 && evaluate("12") == 12;
        assert evaluate("2*(3+4)-5") == 9;

        // 循环队列：容量 4，数组长 5
        RingQueue q = new RingQueue(4);
        assert q.isEmpty() && q.head == 0 && q.tail == 0;
        for (int x = 1; x <= 4; x++) assert q.offer(x * 10);
        assert q.head == 0 && q.tail == 4 && q.isFull() && !q.offer(99);
        assert q.poll() == 10 && q.poll() == 20 && q.head == 2 && q.size() == 2;
        assert q.offer(50) && q.tail == 0 && q.offer(60) && q.tail == 1;
        assert Arrays.equals(q.data, new int[]{60, 20, 30, 40, 50});
        assert q.isFull() && q.size() == 4 && (q.tail - q.head) == -1;

        // 自测题：head = 3、tail = 1
        RingQueue q2 = new RingQueue(4);
        q2.head = 3;
        q2.tail = 1;
        assert q2.size() == 3 && q2.offer(1) && q2.tail == 2 && q2.isFull() && !q2.offer(2);

        // 双栈队列
        TwoStackQueue tq = new TwoStackQueue();
        for (int x = 1; x <= 3; x++) tq.offer(x);
        assert tq.poll() == 1 && tq.moves == 3;
        tq.offer(4);
        assert tq.poll() == 2 && tq.poll() == 3 && tq.moves == 3;
        assert tq.poll() == 4 && tq.moves == 4;
        TwoStackQueue wrong = new TwoStackQueueWrong();
        for (int x = 1; x <= 3; x++) wrong.offer(x);
        assert wrong.poll() == 1;
        wrong.offer(4);
        assert wrong.poll() == 4;

        // Stack 与 ArrayDeque 的遍历方向
        Stack<Integer> st = new Stack<>();
        Deque<Integer> ad = new ArrayDeque<>();
        for (int x = 1; x <= 3; x++) {
            st.push(x);
            ad.push(x);
        }
        assert st.toString().equals("[1, 2, 3]") && ad.toString().equals("[3, 2, 1]");
        st.add(0, 9);
        assert st.toString().equals("[9, 1, 2, 3]") && st.peek() == 3;
        boolean npe = false;
        try {
            ad.push(null);
        } catch (NullPointerException e) {
            npe = true;
        }
        assert npe;
        Deque<Integer> big = new ArrayDeque<>();
        big.push(1000);
        big.push(1000);
        Integer x1 = big.pop(), x2 = big.pop();
        assert x1 != x2 && x1.equals(x2);

        assert Arrays.equals(nextGreater(new int[]{2, 1, 2, 4, 3}), new int[]{4, 2, 4, -1, -1});
        assert traceNext(new int[]{2, 1, 2, 4, 3}).equals("[0] [0, 1] [0, 2] [3] [3, 4]");
        assert largestRectangle(new int[]{2, 1, 5, 6, 2, 3}) == 10;
        assert largestRectangle(new int[]{3, 3, 3}) == 9 && largestRectangle(new int[0]) == 0;
        // 下标:高×宽=面积，按出栈顺序
        assert traceRect(new int[]{2, 1, 5, 6, 2, 3}).equals("0:2x1=2 3:6x1=6 2:5x2=10 5:3x1=3 4:2x4=8 1:1x6=6");
        int[] win = {1, 3, -1, -3, 5, 3, 6, 7};
        assert Arrays.equals(maxSlidingWindow(win, 3), new int[]{3, 3, 5, 5, 6, 7});
        assert traceWindow(win, 3).equals("[0] [1] [1, 2] [1, 2, 3] [4] [4, 5] [6] [7]");

        // 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 20_000; t++) {
            int[] a = r.ints(1 + r.nextInt(9), 0, 6).toArray();
            int n = a.length, best = 0;
            int[] ng = new int[n];
            for (int i = 0; i < n; i++) {
                ng[i] = -1;
                for (int j = n - 1; j > i; j--) if (a[j] > a[i]) ng[i] = a[j];
                int min = a[i];
                for (int j = i; j < n; j++) {
                    min = Math.min(min, a[j]);
                    best = Math.max(best, min * (j - i + 1));
                }
            }
            assert Arrays.equals(nextGreater(a), ng) && largestRectangle(a) == best;
            int k = 1 + r.nextInt(n);
            int[] w = new int[n - k + 1];
            for (int i = 0; i + k <= n; i++) w[i] = Arrays.stream(a, i, i + k).max().getAsInt();
            assert Arrays.equals(maxSlidingWindow(a, k), w);

            RingQueue ring = new RingQueue(3);
            TwoStackQueue two = new TwoStackQueue();
            Deque<Integer> ref = new ArrayDeque<>();
            for (int op = 0; op < 20; op++) {
                if (r.nextBoolean()) {
                    boolean ok = ring.offer(op);
                    assert ok == ref.size() < 3;
                    if (ok) {
                        ref.offer(op);
                        two.offer(op);
                    }
                } else if (!ref.isEmpty()) {
                    int e = ref.poll();
                    assert ring.poll() == e && two.poll() == e;
                }
                assert ring.size() == ref.size() && ring.isEmpty() == ref.isEmpty();
            }
            assert two.moves <= 20;
        }
        for (int t = 0; t < 5_000; t++) {
            int[] val = new int[1];
            String s = randomExpr(r, 3, val);
            assert evaluate(s) == val[0] : s;
        }
    }

    /** 随机生成表达式并按结构直接算出值（避免除零：除数取 1～9 的数字） */
    static String randomExpr(Random r, int depth, int[] val) {
        if (depth == 0 || r.nextInt(4) == 0) {
            val[0] = r.nextInt(20);
            return String.valueOf(val[0]);
        }
        int[] a = new int[1], b = new int[1];
        String left = "(" + randomExpr(r, depth - 1, a) + ")";
        String right = "(" + randomExpr(r, depth - 1, b) + ")";
        int c = r.nextInt(20), d = 1 + r.nextInt(9);
        return switch (r.nextInt(4)) {
            case 0 -> { val[0] = a[0] + b[0] * c - d; yield left + "+" + right + "*" + c + "-" + d; }
            case 1 -> { val[0] = a[0] - b[0] - c; yield left + "-" + right + "-" + c; }
            case 2 -> { val[0] = a[0] / d * c + b[0]; yield left + "/" + d + "*" + c + "+" + right; }
            default -> { val[0] = c - a[0] / d - b[0]; yield c + "-" + left + "/" + d + "-" + right; }
        };
    }

    static List<Integer> bottomUp(Deque<Integer> stack) {
        List<Integer> l = new ArrayList<>(stack);
        java.util.Collections.reverse(l);
        return l;
    }

    static String traceNext(int[] a) {
        List<String> states = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            while (!stack.isEmpty() && a[stack.peek()] < a[i]) stack.pop();
            stack.push(i);
            states.add(bottomUp(stack).toString());
        }
        return String.join(" ", states);
    }

    static String traceRect(int[] h) {
        List<String> pops = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i <= h.length; i++) {
            int cur = i == h.length ? 0 : h[i];
            while (!stack.isEmpty() && h[stack.peek()] >= cur) {
                int top = stack.pop(), width = i - (stack.isEmpty() ? -1 : stack.peek()) - 1;
                pops.add(top + ":" + h[top] + "x" + width + "=" + h[top] * width);
            }
            stack.push(i);
        }
        return String.join(" ", pops);
    }

    static String traceWindow(int[] a, int k) {
        List<String> states = new ArrayList<>();
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();
            dq.offerLast(i);
            states.add(dq.toString());
        }
        return String.join(" ", states);
    }
}
