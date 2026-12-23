---
level: 进阶
tags: [栈, 循环队列, 单调栈, 单调队列, ArrayDeque, 滑动窗口]
summary: 从括号匹配、表达式求值讲到循环队列的空满判断，再用单调栈和单调队列把一类 O(n²) 的「找最近更大 / 窗口最大」降到 O(n)。
---

# 栈、队列与单调栈

> [!ABSTRACT] 一句话版本
> - 栈后进先出，适合「**最近的还没处理完的**先处理」：括号、表达式、函数调用、撤销。
> - 循环队列用取模复用数组，关键是区分空和满；最简单的办法是**空一格**。
> - 单调栈 / 单调队列在元素进来时丢掉「永远没机会当答案」的旧元素，每个元素最多进出一次，总共 O(n)。
> - Java 里栈和队列都用 `ArrayDeque`，不要用 `java.util.Stack`。

## 一、栈：最近的先处理

括号匹配要求每个右括号与**最近一个还没配对的**左括号同类，「最近」正是栈顶：

```java
static boolean isValid(String s) {
    Map<Character, Character> pair = Map.of(')', '(', ']', '[', '}', '{');
    Deque<Character> stack = new ArrayDeque<>();
    for (char c : s.toCharArray()) {
        if (!pair.containsKey(c)) stack.push(c);
        else if (stack.isEmpty() || !stack.pop().equals(pair.get(c))) return false;
    }
    return stack.isEmpty();               // 还有剩余左括号也算不匹配
}
```

只数左右括号的个数不行：`([)]` 三种括号数目都对得上，但交叉了。

**表达式求值**用两个栈，一个放数、一个放运算符。新运算符进栈前，先把栈顶优先级**不低于**它的都算掉：

```java
} else if (c == '(') {
    ops.push(c);
} else if (c == ')') {
    while (ops.peek() != '(') apply(nums, ops.pop());
    ops.pop();
} else {
    while (!ops.isEmpty() && rank(ops.peek()) >= rank(c)) apply(nums, ops.pop());
    ops.push(c);
}
```

以 `3+4*(8-6)/2` 为例，几个关键时刻：

| 读到 | 动作 | 数栈（右为顶） | 运算符栈（右为顶） |
| --- | --- | --- | --- |
| `*` | `+` 优先级更低，不算，`*` 入栈 | 3 4 | + * |
| `)` | 算到 `(` 为止：8 − 6 = 2 | 3 4 2 | + * |
| `/` | `*` 与 `/` 同级，先算 4 × 2 = 8 | 3 8 | + / |
| 结束 | 8 / 2 = 4，再 3 + 4 = 7 | 7 | 空 |

`>=` 里的等号保证同级运算从左到右：写成 `>`，`8-3-2` 会先算 3 − 2，得到 7 而不是 3。左括号的 `rank` 设为 0，普通运算符就不会越过它。

## 二、循环队列：空和满怎么区分

用数组做队列，出队时 `head` 后移，前面空出来的格子用不上。循环队列让下标到末尾后绕回 0：`(i + 1) % 长度`。

问题在于：队列空时 `head == tail`，全部装满时 `tail` 绕一圈回来，也是 `head == tail`。常见解法是**故意空一格**：容量 4 就开 5 格数组，`tail` 的下一格是 `head` 就算满。

<figure class="fig">
<svg viewBox="0 0 760 264" class="dg" role="img" aria-label="图 1：数组长 5 的循环队列：入队 4 个、出队 2 个、再入队 2 个后的 head 与 tail">
<text class="ts" x="20" y="48">1 入队 10～40</text>
<text class="tm" x="215" y="20" text-anchor="middle">0</text>
<text class="tm" x="285" y="20" text-anchor="middle">1</text>
<text class="tm" x="355" y="20" text-anchor="middle">2</text>
<text class="tm" x="425" y="20" text-anchor="middle">3</text>
<text class="tm" x="495" y="20" text-anchor="middle">4</text>
<rect class="b2" x="180" y="24" width="70" height="38"/>
<rect class="b2" x="250" y="24" width="70" height="38"/>
<rect class="b2" x="320" y="24" width="70" height="38"/>
<rect class="b2" x="390" y="24" width="70" height="38"/>
<rect class="b" x="460" y="24" width="70" height="38"/>
<text class="tb" x="215" y="43" text-anchor="middle" dominant-baseline="middle">10</text>
<text class="tb" x="285" y="43" text-anchor="middle" dominant-baseline="middle">20</text>
<text class="tb" x="355" y="43" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="tb" x="425" y="43" text-anchor="middle" dominant-baseline="middle">40</text>
<text class="ta" x="215" y="80" text-anchor="middle">head</text>
<text class="ta" x="495" y="80" text-anchor="middle">tail</text>
<text class="ts" x="556" y="48">(4 + 1) % 5 = 0 = head：满</text>
<text class="ts" x="20" y="134">2 出队两次</text>
<text class="tm" x="215" y="106" text-anchor="middle">0</text>
<text class="tm" x="285" y="106" text-anchor="middle">1</text>
<text class="tm" x="355" y="106" text-anchor="middle">2</text>
<text class="tm" x="425" y="106" text-anchor="middle">3</text>
<text class="tm" x="495" y="106" text-anchor="middle">4</text>
<rect class="b" x="180" y="110" width="70" height="38"/>
<rect class="b" x="250" y="110" width="70" height="38"/>
<rect class="b2" x="320" y="110" width="70" height="38"/>
<rect class="b2" x="390" y="110" width="70" height="38"/>
<rect class="b" x="460" y="110" width="70" height="38"/>
<text class="tb" x="355" y="129" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="tb" x="425" y="129" text-anchor="middle" dominant-baseline="middle">40</text>
<text class="ta" x="355" y="166" text-anchor="middle">head</text>
<text class="ta" x="495" y="166" text-anchor="middle">tail</text>
<text class="ts" x="556" y="134">size = (4 - 2 + 5) % 5 = 2</text>
<text class="ts" x="20" y="220">3 入队 50、60</text>
<text class="tm" x="215" y="192" text-anchor="middle">0</text>
<text class="tm" x="285" y="192" text-anchor="middle">1</text>
<text class="tm" x="355" y="192" text-anchor="middle">2</text>
<text class="tm" x="425" y="192" text-anchor="middle">3</text>
<text class="tm" x="495" y="192" text-anchor="middle">4</text>
<rect class="b2" x="180" y="196" width="70" height="38"/>
<rect class="b" x="250" y="196" width="70" height="38"/>
<rect class="b2" x="320" y="196" width="70" height="38"/>
<rect class="b2" x="390" y="196" width="70" height="38"/>
<rect class="b2" x="460" y="196" width="70" height="38"/>
<text class="tb" x="215" y="215" text-anchor="middle" dominant-baseline="middle">60</text>
<text class="tb" x="355" y="215" text-anchor="middle" dominant-baseline="middle">30</text>
<text class="tb" x="425" y="215" text-anchor="middle" dominant-baseline="middle">40</text>
<text class="tb" x="495" y="215" text-anchor="middle" dominant-baseline="middle">50</text>
<text class="ta" x="355" y="252" text-anchor="middle">head</text>
<text class="ta" x="285" y="252" text-anchor="middle">tail</text>
<text class="ts" x="556" y="220">(1 + 1) % 5 = 2 = head：满</text>
</svg>
<figcaption>图 1：空白格是逻辑上的空位；状态 1、3 都是满，条件统一为 (tail + 1) % 5 == head</figcaption>
</figure>

```java
boolean isEmpty() { return head == tail; }

boolean isFull() { return (tail + 1) % data.length == head; }

int size() { return (tail - head + data.length) % data.length; }

boolean offer(int x) {
    if (isFull()) return false;
    data[tail] = x;                       // tail 指向下一个要写的位置
    tail = (tail + 1) % data.length;
    return true;
}
```

`size` 里要先加 `data.length`：图 1 的状态 3 中 `tail - head = 1 - 2 = -1`，直接取模在 Java 里得到 −1，加 5 后才是正确的 4。

另一种做法是单独维护 `size` 字段，不浪费格子；但在一个线程入队、另一个线程出队的场景里，`size` 会被两边同时修改，而空一格的方案中 `head`、`tail` 各只有一方写，所以无锁环形队列多用下标判断。

## 三、两个栈拼成一个队列

`in` 栈只管进，`out` 栈只管出。`out` 空了，才把 `in` 整个倒过去，倒一次顺序正好反转：

```java
int poll() {
    if (out.isEmpty()) {
        while (!in.isEmpty()) {
            out.push(in.pop());
            moves++;
        }
    }
    return out.pop();
}
```

入队 1、2、3 后出队：倒 3 个，`out` 从顶到底是 1、2、3，弹出 1。再入队 4、连续出队两次，直接从 `out` 弹出 2、3，不用倒。第四次出队才倒 4。

**均摊 O(1)**：每个元素一生最多进 `in`、出 `in`、进 `out`、出 `out` 各一次，共 4 次操作。单次 `poll` 可能倒 n 个，但 n 次操作总共不超过 4n 次。

「`out` 为空才倒」不能省：上例中弹出 1、入队 4 后如果立刻倒，4 会压在 2 上面，下一次出队得到 4。

## 四、Java 里用 ArrayDeque

`Deque` 两端都能进出，既当栈也当队列。JDK 文档自己就建议用它代替 `Stack`：

| 对比 | `java.util.Stack` | `ArrayDeque` |
| --- | --- | --- |
| 实现 | 继承 `Vector`，方法带 `synchronized` | 循环数组，自动扩容 |
| 能否破坏栈结构 | 能：`add(0, x)` 直接插到栈底 | 没有按下标插入的方法 |
| 压入 1、2、3 后遍历 | `[1, 2, 3]`，从栈底开始 | `[3, 2, 1]`，从栈顶开始 |
| null 元素 | 允许 | 抛 `NullPointerException` |

`push / pop / peek` 操作队首，是栈；`offer / poll / peek` 尾进头出，是队列。需要在线程间传递数据时用 `BlockingQueue`，两者都不合适。

## 五、单调栈：右边第一个更大的数

对 `[2, 1, 2, 4, 3]` 的每个数，找右边第一个比它大的。暴力对每个数往右扫，递减数组要扫 n²/2 次。

换个角度：栈里放「还没找到答案的下标」。新来的数比栈顶大，它就是栈顶的答案，弹出；直到栈顶不比它小，再把自己压入。于是栈里的值从底到顶**不增**，这就是不变量。

```java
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
```

| i | a[i] | 弹出的下标 → 答案 | 栈（下标，右为顶） |
| --- | --- | --- | --- |
| 0 | 2 | — | 0 |
| 1 | 1 | — | 0 1 |
| 2 | 2 | 1 → 2 | 0 2 |
| 3 | 4 | 2 → 4，0 → 4 | 3 |
| 4 | 3 | — | 3 4 |

最后留在栈里的 3、4 没有更大的数，答案是 −1，结果 `[4, 2, 4, -1, -1]`。虽然有两层循环，但每个下标进栈一次、最多出栈一次，总操作不超过 2n。

## 例子：滑动窗口最大值

`[1, 3, -1, -3, 5, 3, 6, 7]`，窗口长 3，求每个窗口的最大值。

若 i < j 且 a[i] ≤ a[j]，那么 i 比 j 早过期又不比 j 大，j 进来之后 i **永远不可能**再当最大值，可以立刻丢掉。这样队列里的值从头到尾严格递减，队首就是最大值；它还要支持队首过期，所以用双端队列。

```java
static int[] maxSlidingWindow(int[] a, int k) {
    int[] ans = new int[a.length - k + 1];
    Deque<Integer> dq = new ArrayDeque<>();
    for (int i = 0; i < a.length; i++) {
        if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();    // 队首滑出窗口
        while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast(); // 队尾不如新来的
        dq.offerLast(i);
        if (i >= k - 1) ans[i - k + 1] = a[dq.peekFirst()];
    }
    return ans;
}
```

| i | a[i] | 队首过期 | 队尾弹出 | 队列（下标） | 窗口最大值 |
| --- | --- | --- | --- | --- | --- |
| 0 | 1 | — | — | 0 | — |
| 1 | 3 | — | 0 | 1 | — |
| 2 | −1 | — | — | 1 2 | 3 |
| 3 | −3 | — | — | 1 2 3 | 3 |
| 4 | 5 | 1 | 3、2 | 4 | 5 |
| 5 | 3 | — | — | 4 5 | 5 |
| 6 | 6 | — | 5、4 | 6 | 6 |
| 7 | 7 | — | 6 | 7 | 7 |

<figure class="fig">
<svg viewBox="0 0 760 196" class="dg" role="img" aria-label="图 2：窗口右移到 i = 4 时，下标 1 过期，下标 3 和 2 从队尾弹出，队列只剩下标 4">
<text class="ts" x="20" y="30">下标</text>
<text class="ts" x="20" y="68">a[i]</text>
<text class="tm" x="152" y="30" text-anchor="middle">0</text>
<text class="tm" x="216" y="30" text-anchor="middle">1</text>
<text class="tm" x="280" y="30" text-anchor="middle">2</text>
<text class="tm" x="344" y="30" text-anchor="middle">3</text>
<text class="tm" x="408" y="30" text-anchor="middle">4</text>
<text class="tm" x="472" y="30" text-anchor="middle">5</text>
<text class="tm" x="536" y="30" text-anchor="middle">6</text>
<text class="tm" x="600" y="30" text-anchor="middle">7</text>
<rect class="b" x="120" y="42" width="64" height="42"/>
<rect class="b4" x="184" y="42" width="64" height="42"/>
<rect class="b1" x="248" y="42" width="64" height="42"/>
<rect class="b1" x="312" y="42" width="64" height="42"/>
<rect class="b2" x="376" y="42" width="64" height="42"/>
<rect class="b" x="440" y="42" width="64" height="42"/>
<rect class="b" x="504" y="42" width="64" height="42"/>
<rect class="b" x="568" y="42" width="64" height="42"/>
<text class="tb" x="152" y="63" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="216" y="63" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="280" y="63" text-anchor="middle" dominant-baseline="middle">-1</text>
<text class="tb" x="344" y="63" text-anchor="middle" dominant-baseline="middle">-3</text>
<text class="tb" x="408" y="63" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="472" y="63" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="536" y="63" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tb" x="600" y="63" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="ts" x="20" y="142">加入前</text>
<rect class="b4" x="120" y="118" width="96" height="38"/>
<rect class="b1" x="216" y="118" width="96" height="38"/>
<rect class="b1" x="312" y="118" width="96" height="38"/>
<text class="t" x="168" y="137" text-anchor="middle" dominant-baseline="middle">1（值 3）</text>
<text class="t" x="264" y="137" text-anchor="middle" dominant-baseline="middle">2（值 -1）</text>
<text class="t" x="360" y="137" text-anchor="middle" dominant-baseline="middle">3（值 -3）</text>
<text class="ts" x="168" y="178" text-anchor="middle">过期，队首出</text>
<text class="ts" x="312" y="178" text-anchor="middle">≤ 5，队尾出</text>
<line class="la" x1="424" y1="137" x2="486" y2="137" marker-end="url(#arr-a)"/>
<rect class="b2" x="500" y="118" width="96" height="38"/>
<text class="t" x="548" y="137" text-anchor="middle" dominant-baseline="middle">4（值 5）</text>
<text class="ts" x="612" y="142">窗口最大值 = 5</text>
</svg>
<figcaption>图 2：i = 4 这一步：队首 1 滑出窗口，-3 与 -1 都不大于 5，永远没机会当最大值，一并弹出</figcaption>
</figure>

过期检查用 `if` 就够：窗口每次只右移一格，最多一个下标过期。暴力是 O(nk)，用堆是 O(n log n)，单调队列 O(n)。队列里存**下标**而不是值，否则没法判断过期。窗口类问题的通用写法见 [双指针、滑动窗口与前缀和](#/paradigm/two-pointers)。

## 深化：柱状图中最大的矩形

柱高 `[2, 1, 5, 6, 2, 3]`，每根宽 1，求能框出的最大矩形面积。

最大矩形的高一定等于某根柱子的高，否则还能再往上长。所以对每根柱子，求「以它为最矮柱」能向两边延伸多远，也就是**左右两边第一个比它矮的位置**。

维护高度从底到顶递增的栈。柱子 `top` 被弹出的那一刻，两个边界同时已知：

- 右边界：当前的 i，它是让 `top` 出栈的更矮柱子；
- 左边界：弹出后的新栈顶，它比 `top` 矮，两者之间更高的柱子早已弹出。

<figure class="fig">
<svg viewBox="0 0 760 236" class="dg" role="img" aria-label="图 3：柱高 2 1 5 6 2 3，弹出下标 2 时以高 5 为准的矩形宽 2 面积 10">
<rect class="b" x="150" y="150" width="70" height="50"/>
<rect class="b" x="220" y="175" width="70" height="25"/>
<rect class="b4" x="430" y="150" width="70" height="50"/>
<rect class="b" x="500" y="125" width="70" height="75"/>
<rect class="b3" x="290" y="75" width="140" height="125"/>
<rect class="b" x="360" y="50" width="70" height="25"/>
<text class="tb" x="185" y="142" text-anchor="middle">2</text>
<text class="tb" x="255" y="167" text-anchor="middle">1</text>
<text class="tb" x="395" y="42" text-anchor="middle">6</text>
<text class="tb" x="465" y="142" text-anchor="middle">2</text>
<text class="tb" x="535" y="117" text-anchor="middle">3</text>
<text class="tb" x="325" y="68" text-anchor="middle">5</text>
<text class="tm" x="185" y="220" text-anchor="middle">0</text>
<text class="tm" x="255" y="220" text-anchor="middle">1</text>
<text class="tm" x="325" y="220" text-anchor="middle">2</text>
<text class="tm" x="395" y="220" text-anchor="middle">3</text>
<text class="tm" x="465" y="220" text-anchor="middle">4</text>
<text class="tm" x="535" y="220" text-anchor="middle">5</text>
<text class="ts" x="90" y="220">下标</text>
<text class="ta" x="360" y="140" text-anchor="middle" dominant-baseline="middle">5 × 2 = 10</text>
<text class="ts" x="590" y="60">弹 3：6 × 1 = 6</text>
<text class="ta" x="590" y="86">弹 2：5 × 2 = 10</text>
<text class="ts" x="590" y="112">栈变为 [1, 4]</text>
</svg>
<figcaption>图 3：i = 4（高 2）到来时弹出下标 2：左边界是新栈顶 1，右边界是 4，宽 4 - 1 - 1 = 2</figcaption>
</figure>

```java
static int largestRectangle(int[] h) {
    int best = 0;
    Deque<Integer> stack = new ArrayDeque<>();
    for (int i = 0; i <= h.length; i++) {
        int cur = i == h.length ? 0 : h[i];              // 末尾补一根高 0 的柱子，清空栈
        while (!stack.isEmpty() && h[stack.peek()] >= cur) {
            int height = h[stack.pop()];
            int left = stack.isEmpty() ? -1 : stack.peek();
            best = Math.max(best, height * (i - left - 1));
        }
        stack.push(i);
    }
    return best;
}
```

| i | 弹出的下标 | 高 | 左边界 | 宽 = i − left − 1 | 面积 |
| --- | --- | --- | --- | --- | --- |
| 1 | 0 | 2 | −1 | 1 | 2 |
| 4 | 3 | 6 | 2 | 1 | 6 |
| 4 | 2 | 5 | 1 | 2 | **10** |
| 6（补 0） | 5 | 3 | 4 | 1 | 3 |
| 6 | 4 | 2 | 1 | 4 | 8 |
| 6 | 1 | 1 | −1 | 6 | 6 |

三个容易错的点：栈空时左边界是 −1，说明它左边没有更矮的，能一直延伸到开头；末尾不补 0，递增数组一次弹出都不会发生，结果是 0；相等高度用 `>=` 弹出，前面几根算出的宽度偏小，但最后一根会算出完整宽度，`[3, 3, 3]` 得 9，答案仍正确。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 空栈时直接 `pop()` | `ArrayDeque` 抛 `NoSuchElementException` | 先判 `isEmpty()`，或用返回 null 的 `poll()` |
| 用 `==` 比较弹出的两个 `Integer` | 弹出两个 1000，`==` 为 false，因为默认只缓存 −128～127 | 用 `equals` 或先拆箱成 `int` |
| 弹操作数时先左后右 | `8-6` 算成 −2，因为**后**弹出的才是左操作数 | `int b = nums.pop(), a = nums.pop();` |
| `(tail - head) % length` 求长度 | 绕回后得到负数 | 先加 `length` 再取模 |
| 单调队列里存值 | 判断不了队首是否已滑出窗口 | 存下标 |

## 自测题

> [!QUESTION] 循环队列数组长 5，head = 3、tail = 1，里面有几个元素？再入队两次会怎样？
> (1 − 3 + 5) % 5 = 3 个，在下标 3、4、0。第一次入队写到下标 1，tail 变 2，此时 (2 + 1) % 5 = 3 = head，已满；第二次入队失败。

> [!QUESTION] 单调栈有两层循环，为什么是 O(n)？
> 内层每执行一次就弹出一个下标，而每个下标只入栈一次，所以内层在整个过程中总共最多执行 n 次，合计不超过 2n，不是每轮 n 次。

> [!QUESTION] 双栈队列为什么必须等 `out` 空了才能倒？
> `out` 里的元素更早入队，应该先出。提前倒会把新元素压在它们上面：1、2、3 入队，弹出 1，4 入队后若立刻倒，下一次弹出的是 4 而不是 2。

> [!QUESTION] 要找左边第一个更**小**的数，单调栈怎么改？
> 栈内保持从底到顶递增：先把大于等于 a[i] 的弹掉，剩下的栈顶就是左边第一个更小的，栈空则不存在，再把 i 压入。答案在**压入时**得到，而不是弹出时。

> [!QUESTION] 滑动窗口最大值为什么不直接用优先队列？
> 可以，但堆不能高效删除任意的过期元素，只能等它到堆顶再丢，堆里可能积压到 n 个，复杂度 O(n log n)。单调队列借助「新的更大则旧的无用」，做到 O(n)。
