---
level: 基础
tags: [递归, 调用栈, 递归树, 记忆化, 汉诺塔]
summary: 从栈帧讲清递归怎么执行、怎么只凭「约定」写对递归，再用递归树算次数，用记忆化和显式栈解决重复计算与栈溢出。
---

# 递归：调用栈、终止条件与递归树

> [!ABSTRACT] 一句话版本
> - 递归 = 终止条件 + 把问题变小 + 用小问题的答案拼出大问题的答案。
> - 写的时候**只相信函数的约定**，不要在脑子里一层层往下跟；分析成本时才画递归树。
> - 时间看树上有多少个节点，空间看树有多高；层数可能很大时，改成循环或显式栈。

## 一、它解决什么问题

有些结构天生嵌套：文件夹里有文件夹，二叉树的子树还是二叉树。用循环处理，你得自己记住「处理完这个子文件夹后回到哪里」；递归把这份记录交给了**调用栈**。

每调用一次方法，JVM 就压入一个栈帧，存放这次调用自己的参数、局部变量和返回位置。同一个方法的多层调用，各有各的 `n`，互不影响。

```java
static long factorial(int n) {
    if (n <= 1) return 1;
    return n * factorial(n - 1);
}
```

<figure class="fig">
<svg viewBox="0 0 760 212" class="dg" role="img" aria-label="图 1：factorial(4) 的调用栈：先压到四帧，再依次返回 1、2、6、24">
<text class="ts" x="80" y="20" text-anchor="middle">刚进入</text>
<rect class="b3" x="15" y="142" width="130" height="32"/>
<text class="tm" x="80" y="158" text-anchor="middle" dominant-baseline="middle">factorial(4)</text>
<text class="ts" x="80" y="200" text-anchor="middle">等 factorial(3)</text>
<line class="l" x1="147" y1="158" x2="162" y2="158" marker-end="url(#arr)"/>
<text class="ts" x="230" y="20" text-anchor="middle">最深处</text>
<rect class="b1" x="165" y="142" width="130" height="32"/>
<text class="tm" x="230" y="158" text-anchor="middle" dominant-baseline="middle">factorial(4)</text>
<rect class="b1" x="165" y="106" width="130" height="32"/>
<text class="tm" x="230" y="122" text-anchor="middle" dominant-baseline="middle">factorial(3)</text>
<rect class="b1" x="165" y="70" width="130" height="32"/>
<text class="tm" x="230" y="86" text-anchor="middle" dominant-baseline="middle">factorial(2)</text>
<rect class="b3" x="165" y="34" width="130" height="32"/>
<text class="tm" x="230" y="50" text-anchor="middle" dominant-baseline="middle">factorial(1)</text>
<text class="ta" x="230" y="200" text-anchor="middle">返回 1</text>
<line class="l" x1="297" y1="158" x2="312" y2="158" marker-end="url(#arr)"/>
<text class="ts" x="380" y="20" text-anchor="middle">n = 1 已弹出</text>
<rect class="b1" x="315" y="142" width="130" height="32"/>
<text class="tm" x="380" y="158" text-anchor="middle" dominant-baseline="middle">factorial(4)</text>
<rect class="b1" x="315" y="106" width="130" height="32"/>
<text class="tm" x="380" y="122" text-anchor="middle" dominant-baseline="middle">factorial(3)</text>
<rect class="b3" x="315" y="70" width="130" height="32"/>
<text class="tm" x="380" y="86" text-anchor="middle" dominant-baseline="middle">factorial(2)</text>
<text class="ta" x="380" y="200" text-anchor="middle">2 × 1 = 2</text>
<line class="l" x1="447" y1="158" x2="462" y2="158" marker-end="url(#arr)"/>
<text class="ts" x="530" y="20" text-anchor="middle">n = 2 已弹出</text>
<rect class="b1" x="465" y="142" width="130" height="32"/>
<text class="tm" x="530" y="158" text-anchor="middle" dominant-baseline="middle">factorial(4)</text>
<rect class="b3" x="465" y="106" width="130" height="32"/>
<text class="tm" x="530" y="122" text-anchor="middle" dominant-baseline="middle">factorial(3)</text>
<text class="ta" x="530" y="200" text-anchor="middle">3 × 2 = 6</text>
<line class="l" x1="597" y1="158" x2="612" y2="158" marker-end="url(#arr)"/>
<text class="ts" x="680" y="20" text-anchor="middle">n = 3 已弹出</text>
<rect class="b3" x="615" y="142" width="130" height="32"/>
<text class="tm" x="680" y="158" text-anchor="middle" dominant-baseline="middle">factorial(4)</text>
<text class="ta" x="680" y="200" text-anchor="middle">4 × 6 = 24</text>
</svg>
<figcaption>图 1：factorial(4) 的五个时刻。栈最高 4 帧，返回时每一帧用自己保存的 n 乘上刚拿到的结果</figcaption>
</figure>

在 `factorial(1)` 返回之前，前面三帧都停在「等结果」的状态，乘法一次都没做。乘法全部发生在**返回的路上**：1 → 2 → 6 → 24。所以 `factorial(n)` 时间 O(n)，空间也是 O(n)，因为最深处同时有 n 帧。

把打印语句写在递归调用**之前**，按进入顺序输出（4 3 2 1）；写在**之后**，按返回顺序输出（1 2 3 4）。二叉树的前序和后序遍历，差别就在这里。

## 二、写递归：约定、终止、拼接

别从「它会怎么一层层执行」开始想，按下面三步写：

1. **用一句话写下约定**：参数是什么，返回什么。例如「`power(x, n)` 返回 x 的 n 次方，n ≥ 0」。
2. **终止条件**：不用再拆就能回答的最小输入。这里是 n = 0，返回 1。
3. **假设更小的调用一定正确**，只考虑怎么拼。已知 `half` 是 x 的 ⌊n/2⌋ 次方，那么 n 为偶数时答案是 half²，为奇数时再多乘一个 x。

```java
static long power(long x, int n) {
    calls++;
    if (n == 0) return 1;
    long half = power(x, n / 2);        // 相信它：half 就是 x^(n/2)
    return n % 2 == 0 ? half * half : half * half * x;
}
```

「相信」并不是偷懒，它就是数学归纳法：最小情况正确，且「小的正确能推出大的正确」，那么全部正确。唯一要检查的是**每次调用都严格变小，并且一定会落到终止条件上**。

`power(2, 10)` 的调用链是 10 → 5 → 2 → 1 → 0，共 5 次。如果把 `half * half` 写成调用两遍：

```java
long r = powerWrong(x, n / 2) * powerWrong(x, n / 2);
```

结果仍然正确，但 n = 10 要调用 31 次；n = 100 万时要 2 097 151 次，而上面的写法只要 21 次。一行之差，O(log n) 退化成了 O(n)。

同样的思路用在链表上。约定是「反转以 head 开头的链表，返回新的头节点」：

```java
static Node reverse(Node head) {
    if (head == null || head.next == null) return head;
    Node newHead = reverse(head.next);  // 相信它：head.next 之后已经反转好
    head.next.next = head;              // 原来的第二个节点现在是尾巴，接上 head
    head.next = null;
    return newHead;
}
```

以 1→2→3→4 为例，站在 head = 1 这一层：递归返回后，后半段已经是 4→3→2，而 `head.next` 仍指着 2，也就是新的尾巴，把 1 接到 2 后面就完成了。只需要想这一层。更多链表题见[链表](#/linear/linked-list)。

## 三、递归树：看清重复计算

```java
static long fib(int n) {
    calls++;
    callsOf[n]++;
    if (n < 2) return n;
    return fib(n - 1) + fib(n - 2);
}
```

两行计数代码是为了统计次数，去掉不影响结果。`fib(5)` 只是求出 5，却一共调用了 15 次：

<figure class="fig">
<svg viewBox="0 0 760 276" class="dg" role="img" aria-label="图 2：fib(5) 的递归树共 15 个节点，加记忆化后只剩 9 次调用，其中 2 次直接命中缓存">
<line class="l" x1="477.5" y1="42" x2="279.5" y2="64"/>
<line class="l" x1="477.5" y1="42" x2="675.5" y2="64"/>
<line class="l" x1="279.5" y1="92" x2="180.5" y2="114"/>
<line class="l" x1="279.5" y1="92" x2="378.5" y2="114"/>
<line class="l" x1="180.5" y1="142" x2="81.5" y2="164"/>
<line class="l" x1="180.5" y1="142" x2="230" y2="164"/>
<line class="l" x1="81.5" y1="192" x2="32" y2="214"/>
<line class="l" x1="81.5" y1="192" x2="131" y2="214"/>
<line class="ld" x1="378.5" y1="142" x2="329" y2="164"/>
<line class="ld" x1="378.5" y1="142" x2="428" y2="164"/>
<line class="ld" x1="675.5" y1="92" x2="576.5" y2="114"/>
<line class="ld" x1="675.5" y1="92" x2="725" y2="114"/>
<line class="ld" x1="576.5" y1="142" x2="527" y2="164"/>
<line class="ld" x1="576.5" y1="142" x2="626" y2="164"/>
<rect class="b1" x="454.5" y="14" width="46" height="28"/>
<text class="tm" x="477.5" y="28" text-anchor="middle" dominant-baseline="middle">fib(5)</text>
<rect class="b1" x="256.5" y="64" width="46" height="28"/>
<text class="tm" x="279.5" y="78" text-anchor="middle" dominant-baseline="middle">fib(4)</text>
<rect class="b1" x="157.5" y="114" width="46" height="28"/>
<text class="tm" x="180.5" y="128" text-anchor="middle" dominant-baseline="middle">fib(3)</text>
<rect class="b1" x="58.5" y="164" width="46" height="28"/>
<text class="tm" x="81.5" y="178" text-anchor="middle" dominant-baseline="middle">fib(2)</text>
<rect class="b1" x="9" y="214" width="46" height="28"/>
<text class="tm" x="32" y="228" text-anchor="middle" dominant-baseline="middle">fib(1)</text>
<rect class="b1" x="108" y="214" width="46" height="28"/>
<text class="tm" x="131" y="228" text-anchor="middle" dominant-baseline="middle">fib(0)</text>
<rect class="b1" x="207" y="164" width="46" height="28"/>
<text class="tm" x="230" y="178" text-anchor="middle" dominant-baseline="middle">fib(1)</text>
<rect class="b3" x="355.5" y="114" width="46" height="28"/>
<text class="tm" x="378.5" y="128" text-anchor="middle" dominant-baseline="middle">fib(2)</text>
<rect class="bg" x="306" y="164" width="46" height="28"/>
<text class="tm" x="329" y="178" text-anchor="middle" dominant-baseline="middle">fib(1)</text>
<rect class="bg" x="405" y="164" width="46" height="28"/>
<text class="tm" x="428" y="178" text-anchor="middle" dominant-baseline="middle">fib(0)</text>
<rect class="b3" x="652.5" y="64" width="46" height="28"/>
<text class="tm" x="675.5" y="78" text-anchor="middle" dominant-baseline="middle">fib(3)</text>
<rect class="bg" x="553.5" y="114" width="46" height="28"/>
<text class="tm" x="576.5" y="128" text-anchor="middle" dominant-baseline="middle">fib(2)</text>
<rect class="bg" x="504" y="164" width="46" height="28"/>
<text class="tm" x="527" y="178" text-anchor="middle" dominant-baseline="middle">fib(1)</text>
<rect class="bg" x="603" y="164" width="46" height="28"/>
<text class="tm" x="626" y="178" text-anchor="middle" dominant-baseline="middle">fib(0)</text>
<rect class="bg" x="702" y="114" width="46" height="28"/>
<text class="tm" x="725" y="128" text-anchor="middle" dominant-baseline="middle">fib(1)</text>
<text class="ts" x="20" y="30">fib(1) 5 次，fib(0) 3 次</text>
<text class="ts" x="20" y="48">fib(2) 3 次，fib(3) 2 次</text>
<text class="ts" x="380" y="268" text-anchor="middle">不加缓存 15 次；加缓存 7 + 2 = 9 次</text>
</svg>
<figcaption>图 2：fib(5) 的 15 次调用。蓝色是加缓存后仍真正执行的 7 次，橙色是直接命中缓存的 2 次，虚线的 6 次不会再发生</figcaption>
</figure>

`fib(n)` 的总调用次数恰好是 `2·fib(n+1) − 1`：n = 5 时为 2×8 − 1 = 15，n = 30 时已经是 2 692 537 次。它随 n 约按 1.618ⁿ 增长。常说的 O(2ⁿ) 是一个偏松的上界，因为右子树比左子树矮一层。

但空间只有 O(n)：任意时刻，栈里只有从根到当前节点的一条路径，左边的子树算完就全部弹出了。

**记忆化**把算过的结果存下来，第二次遇到直接返回：

```java
static long fibMemo(int n, long[] memo) {
    calls++;
    if (n < 2) return n;
    if (memo[n] != 0) return memo[n];
    return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
}
```

| | 朴素递归 | 记忆化 |
| --- | --- | --- |
| fib(5) 调用次数 | 15 | 9 |
| fib(30) 调用次数 | 2 692 537 | 59 |
| 调用次数公式（n ≥ 1） | 2·fib(n+1) − 1 | 2n − 1 |
| 时间 / 空间 | 指数级 / O(n) | O(n) / O(n) |

前提是**子问题会重复出现，并且答案只由参数决定**。归并排序的每个子区间都不同，加缓存没有意义。把记忆化反过来从小往大填表，就是[动态规划](#/paradigm/dp-basics)。

> [!WARNING] 用 0 当「没算过」的标记要当心
> 这里 n ≥ 2 时 fib(n) 不会是 0，所以可行。如果答案可能是 0，例如「方案数」，算出 0 的状态会被反复重算，缓存形同虚设。应当用 −1 填充，或用 `Long[]` 的 `null` 判断。

## 四、栈溢出：能递归多深

每个线程的栈大小有限，由 `-Xss` 或创建线程时指定的大小决定。递归太深，会抛出 `StackOverflowError`。

**没有一个固定的安全层数**。它取决于：

- 栈有多大：默认值因平台和 JDK 版本而异；
- 每帧多大：参数和局部变量越多，帧越大，能容纳的层数越少；
- 是否已被 JIT 编译：编译后的帧通常比解释执行时小，所以同一段代码两次测出的深度也可能不同。

想知道自己环境里的数量级，就实测：

```java
Thread t = new Thread(null, () -> {
    try {
        dive();
    } catch (StackOverflowError expected) {
        // depth 停在溢出的那一层
    }
}, "deep", stackBytes);
```

`dive()` 只做 `depth++` 再调用自己。分别传入 256 KB 和 8 MB，后者的深度明显更大，但不会正好是 32 倍，而且栈大小参数只是对 JVM 的建议，部分平台可能忽略它。

写代码时更有用的是**估算最大深度**：对半分的递归，n = 10⁹ 也只有约 30 层，不用担心；每次只减 1 的递归，n = 10⁵ 就有风险，例如递归遍历长链表，或在 10⁵ 个节点连成一条链的图上做 DFS。

## 五、尾递归：在 JVM 上没有好处

递归调用是整个方法的最后一步，返回后不再运算，叫尾递归：

```java
static long sumTail(int n, long acc) {
    if (n == 0) return acc;
    return sumTail(n - 1, acc + n);
}
```

理论上当前帧已经没用，可以复用，空间从 O(n) 降到 O(1)。Scheme 等语言保证这样做，但 **javac 和 HotSpot 都不做尾调用消除**：`sumTail(10_000_000, 0)` 在 1 MB 栈的线程里照样溢出。

好在尾递归改循环是机械操作：参数变成变量，递归调用变成重新赋值。

```java
static long sumLoop(int n) {
    long acc = 0;
    while (n != 0) {
        acc += n;
        n--;
    }
    return acc;
}
```

`factorial` 不是尾递归，因为返回后还要乘 n。判断标准是「调用返回后还有没有事要做」，而不是「调用是不是写在最后一行」。

## 例子：汉诺塔 hanoi(3)

三根柱子 A、B、C，把 A 上的盘子全移到 C，每次移一个，大盘不能压小盘。约定是「把最上面 n 个盘子从 from 移到 to，借助 via」：

```java
static void hanoi(int n, char from, char to, char via, List<String> out) {
    if (n == 0) return;
    hanoi(n - 1, from, via, to, out);
    out.add(n + ":" + from + ">" + to);
    hanoi(n - 1, via, to, from, out);
}
```

最大的盘子只移动一次。在那之前，上面 n−1 个必须都在 B；在那之后，再把它们从 B 移到 C。

<figure class="fig">
<svg viewBox="0 0 760 170" class="dg" role="img" aria-label="图 3：三个盘子的汉诺塔在第 0、3、4、7 步之后的状态">
<text class="ts" x="98" y="20" text-anchor="middle">开始</text>
<line class="l" x1="10" y1="126" x2="186" y2="126"/>
<line class="l" x1="40" y1="46" x2="40" y2="126"/>
<text class="tm" x="40" y="146" text-anchor="middle">A</text>
<rect class="b2" x="13" y="104" width="54" height="22"/>
<text class="tm" x="40" y="115" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b3" x="20" y="82" width="40" height="22"/>
<text class="tm" x="40" y="93" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="27" y="60" width="26" height="22"/>
<text class="tm" x="40" y="71" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="98" y1="46" x2="98" y2="126"/>
<text class="tm" x="98" y="146" text-anchor="middle">B</text>
<line class="l" x1="156" y1="46" x2="156" y2="126"/>
<text class="tm" x="156" y="146" text-anchor="middle">C</text>
<text class="ts" x="286" y="20" text-anchor="middle">第 3 步之后</text>
<line class="l" x1="198" y1="126" x2="374" y2="126"/>
<line class="l" x1="228" y1="46" x2="228" y2="126"/>
<text class="tm" x="228" y="146" text-anchor="middle">A</text>
<rect class="b2" x="201" y="104" width="54" height="22"/>
<text class="tm" x="228" y="115" text-anchor="middle" dominant-baseline="middle">3</text>
<line class="l" x1="286" y1="46" x2="286" y2="126"/>
<text class="tm" x="286" y="146" text-anchor="middle">B</text>
<rect class="b3" x="266" y="104" width="40" height="22"/>
<text class="tm" x="286" y="115" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="273" y="82" width="26" height="22"/>
<text class="tm" x="286" y="93" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="344" y1="46" x2="344" y2="126"/>
<text class="tm" x="344" y="146" text-anchor="middle">C</text>
<text class="ts" x="474" y="20" text-anchor="middle">第 4 步之后</text>
<line class="l" x1="386" y1="126" x2="562" y2="126"/>
<line class="l" x1="416" y1="46" x2="416" y2="126"/>
<text class="tm" x="416" y="146" text-anchor="middle">A</text>
<line class="l" x1="474" y1="46" x2="474" y2="126"/>
<text class="tm" x="474" y="146" text-anchor="middle">B</text>
<rect class="b3" x="454" y="104" width="40" height="22"/>
<text class="tm" x="474" y="115" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="461" y="82" width="26" height="22"/>
<text class="tm" x="474" y="93" text-anchor="middle" dominant-baseline="middle">1</text>
<line class="l" x1="532" y1="46" x2="532" y2="126"/>
<text class="tm" x="532" y="146" text-anchor="middle">C</text>
<rect class="b2" x="505" y="104" width="54" height="22"/>
<text class="tm" x="532" y="115" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="ts" x="662" y="20" text-anchor="middle">第 7 步之后</text>
<line class="l" x1="574" y1="126" x2="750" y2="126"/>
<line class="l" x1="604" y1="46" x2="604" y2="126"/>
<text class="tm" x="604" y="146" text-anchor="middle">A</text>
<line class="l" x1="662" y1="46" x2="662" y2="126"/>
<text class="tm" x="662" y="146" text-anchor="middle">B</text>
<line class="l" x1="720" y1="46" x2="720" y2="126"/>
<text class="tm" x="720" y="146" text-anchor="middle">C</text>
<rect class="b2" x="693" y="104" width="54" height="22"/>
<text class="tm" x="720" y="115" text-anchor="middle" dominant-baseline="middle">3</text>
<rect class="b3" x="700" y="82" width="40" height="22"/>
<text class="tm" x="720" y="93" text-anchor="middle" dominant-baseline="middle">2</text>
<rect class="b1" x="707" y="60" width="26" height="22"/>
<text class="tm" x="720" y="71" text-anchor="middle" dominant-baseline="middle">1</text>
</svg>
<figcaption>图 3：hanoi(3, A→C) 的四个关键时刻：先把上面 2 个挪到 B（3 步），再挪最大的（1 步），最后把 2 个挪到 C（3 步）</figcaption>
</figure>

完整的 7 步（柱子上的盘子从下往上写）：

| 步 | 移动 | A | B | C |
| --- | --- | --- | --- | --- |
| 0 | 初始 | 3 2 1 | — | — |
| 1 | 1 号 A→C | 3 2 | — | 1 |
| 2 | 2 号 A→B | 3 | 2 | 1 |
| 3 | 1 号 C→B | 3 | 2 1 | — |
| 4 | 3 号 A→C | — | 2 1 | 3 |
| 5 | 1 号 B→A | 1 | 2 | 3 |
| 6 | 2 号 B→C | 1 | — | 3 2 |
| 7 | 1 号 A→C | — | — | 3 2 1 |

移动次数满足 T(n) = 2T(n−1) + 1，T(0) = 0，解得 **2ⁿ − 1**：3 个盘子 7 步，10 个 1023 步，64 个约 1.8×10¹⁹ 步。这也是最少步数，因为移动最大盘前后，各需要完整搬一次 n−1 个盘子。

## 深化：把任意递归改成显式栈

尾递归可以直接改循环，但汉诺塔有两个递归调用，中间还夹着一步操作。通用办法是**自己模拟栈帧**：除了参数，再存一个 `state`，表示这一帧执行到哪里了。

```java
Deque<Frame> stack = new ArrayDeque<>();
stack.push(new Frame(n, 'A', 'C', 'B'));
while (!stack.isEmpty()) {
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
```

n = 2 时栈的变化如下。帧写成「盘数 起点→终点 / state」，右边是栈顶，略去 n = 0 的帧一进一出：

| 处理的栈顶 | 动作 | 处理后的栈 | 输出 |
| --- | --- | --- | --- |
| 2 A→C / 0 | 压入左侧子问题 | 2 A→C / 1，1 A→B / 0 | |
| 1 A→B / 0 | 改 state，左侧为空 | 2 A→C / 1，1 A→B / 1 | |
| 1 A→B / 1 | 输出，弹出，右侧为空 | 2 A→C / 1 | 1 号 A→B |
| 2 A→C / 1 | 输出，弹出，压入右侧 | 1 B→C / 0 | 2 号 A→C |
| 1 B→C / 0 | 改 state，左侧为空 | 1 B→C / 1 | |
| 1 B→C / 1 | 输出，弹出 | 空 | 1 号 B→C |

`state` 相当于 JVM 栈帧里的返回地址。改写后空间复杂度不变，仍与深度成正比，但数据放在堆上，不再受线程栈大小限制。else 分支里的「先弹出再压入」，就是手工做了一次尾调用消除。

只有一个分叉点的递归，例如图的 DFS、二叉树的前序遍历，不需要 `state`，直接压节点即可，见[二叉树与遍历](#/tree/binary-tree)。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 终止条件写成 `n == 1`，却可能传入 0 | 跳过终止条件，一直递归到负数，栈溢出 | 覆盖所有最小输入，用 `n <= 1` |
| 二分递归时传 `(lo, mid)` 和 `(mid, hi)`，终止条件是 `lo == hi` | 剩两个元素时 mid = lo，右半仍是原区间，不会变小 | 右半用 `(mid + 1, hi)` |
| 同一个子问题在一行里调用两次 | O(log n) 变 O(n)，或 O(n) 变指数级 | 先存进局部变量 |
| 忽略递归的返回值，如只写 `reverse(head.next)` | 丢了新头节点 | 对照约定检查返回值有没有用上 |
| 用成员变量累积结果，第二次调用前没清空 | 结果带着上次的残留 | 用参数传递，或在入口方法里重新创建 |
| 捕获 `StackOverflowError` 当作正常流程 | 可能停在任意位置，数据只改了一半 | 估算深度，深了就改循环或显式栈 |

## 自测题

> [!QUESTION] fib(5) 的递归树里，fib(1) 和 fib(0) 各出现几次？
> fib(1) 出现 5 次，fib(0) 出现 3 次，合计 8 个叶子，正好是 fib(6)。另有 7 个内部节点（fib(5)、fib(4) 各 1 次，fib(3) 2 次，fib(2) 3 次），总共 15 次调用。

> [!QUESTION] 朴素的 fib(n) 时间是指数级，为什么空间只有 O(n)？
> 空间只算同时存在的栈帧。计算是深度优先的，先完整算完 fib(n−1) 并弹出它的所有帧，再开始算 fib(n−2)。任意时刻栈里最多是一条从根到叶的路径，长度不超过 n。

> [!QUESTION] 记忆化后的 fib(5) 为什么是 9 次调用而不是 5 次？
> 真正计算的是 fib(5)～fib(2) 共 4 次，加上终止条件 fib(1) 两次、fib(0) 一次，另外 fib(2)、fib(3) 各有一次进入函数后命中缓存直接返回，总共 4 + 3 + 2 = 9，即 2n − 1。

> [!QUESTION] 面试官问「你的递归最多能跑多深」，怎么回答？
> 说明没有固定数字：取决于 `-Xss`、每帧大小和是否 JIT 编译。然后给出自己算法的深度，例如快排平均 O(log n)、最坏 O(n)，可以先递归较短的一半、另一半改循环，把最坏深度压到 O(log n)。

> [!QUESTION] 把递归改成尾递归，在 Java 里能避免栈溢出吗？
> 不能。JVM 仍为每次调用创建新帧，累加到 1000 万照样溢出。需要手工改成循环，或用 `ArrayDeque` 模拟栈，把数据放到堆上。

> [!QUESTION] hanoi(10) 要移动几次？最深同时有几帧？
> 移动 2¹⁰ − 1 = 1023 次。最大深度为 11 帧，从 n = 10 到 n = 0。次数是指数级，深度却是线性的，所以瓶颈是时间，而不是栈。
