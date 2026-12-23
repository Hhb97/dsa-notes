---
level: 进阶
tags: [动态规划, 状态转移, LIS, LCS, 编辑距离, 滚动数组]
summary: 用四步法写出第一批动态规划：爬楼梯、打家劫舍、零钱兑换、LIS、LCS 与编辑距离，并学会还原方案和压缩空间。
---

# 动态规划入门：状态、转移与空间优化

> [!ABSTRACT] 一句话版本
> - 动态规划 = 递归 + 不重复算。前提是子问题会**重复出现**，且大问题的最优解由子问题的最优解组成。
> - 四步：定义状态、写转移、定初值、定顺序。九成的错误出在第一步没把状态说成一句完整的话。
> - 滚动数组省空间的代价是丢掉历史，要还原方案就得留住整张表或记下前驱。

## 一、它解决什么问题

爬 n 级楼梯，每次 1 级或 2 级，有几种走法？最后一步要么从 n−1 上来，要么从 n−2 上来，所以 f(n) = f(n−1) + f(n−2)，f(0) = f(1) = 1。直接写成递归是对的，但很慢：

<figure class="fig">
<svg viewBox="0 0 760 290" class="dg" role="img" aria-label="图 1：爬 5 级楼梯的递归树共 15 次调用，f(3) 算了 2 次，f(2) 算了 3 次">
<line class="l" x1="87" y1="216" x2="40" y2="242"/>
<line class="l" x1="87" y1="216" x2="134" y2="242"/>
<line class="l" x1="157" y1="160" x2="87" y2="186"/>
<line class="l" x1="157" y1="160" x2="228" y2="186"/>
<line class="l" x1="369" y1="160" x2="322" y2="186"/>
<line class="l" x1="369" y1="160" x2="416" y2="186"/>
<line class="l" x1="263" y1="104" x2="157" y2="130"/>
<line class="l" x1="263" y1="104" x2="369" y2="130"/>
<line class="l" x1="557" y1="160" x2="510" y2="186"/>
<line class="l" x1="557" y1="160" x2="604" y2="186"/>
<line class="l" x1="627" y1="104" x2="557" y2="130"/>
<line class="l" x1="627" y1="104" x2="698" y2="130"/>
<line class="l" x1="445" y1="48" x2="263" y2="74"/>
<line class="l" x1="445" y1="48" x2="627" y2="74"/>
<rect class="b1" x="419" y="18" width="52" height="30"/>
<text class="tb" x="445" y="33" text-anchor="middle" dominant-baseline="middle">f(5)</text>
<rect class="b1" x="237" y="74" width="52" height="30"/>
<text class="tb" x="263" y="89" text-anchor="middle" dominant-baseline="middle">f(4)</text>
<rect class="b3" x="131" y="130" width="52" height="30"/>
<text class="tb" x="157" y="145" text-anchor="middle" dominant-baseline="middle">f(3)</text>
<rect class="b3" x="61" y="186" width="52" height="30"/>
<text class="tb" x="87" y="201" text-anchor="middle" dominant-baseline="middle">f(2)</text>
<rect class="b2" x="14" y="242" width="52" height="30"/>
<text class="tb" x="40" y="257" text-anchor="middle" dominant-baseline="middle">f(1)</text>
<rect class="b2" x="108" y="242" width="52" height="30"/>
<text class="tb" x="134" y="257" text-anchor="middle" dominant-baseline="middle">f(0)</text>
<rect class="b2" x="202" y="186" width="52" height="30"/>
<text class="tb" x="228" y="201" text-anchor="middle" dominant-baseline="middle">f(1)</text>
<rect class="b3" x="343" y="130" width="52" height="30"/>
<text class="tb" x="369" y="145" text-anchor="middle" dominant-baseline="middle">f(2)</text>
<rect class="b2" x="296" y="186" width="52" height="30"/>
<text class="tb" x="322" y="201" text-anchor="middle" dominant-baseline="middle">f(1)</text>
<rect class="b2" x="390" y="186" width="52" height="30"/>
<text class="tb" x="416" y="201" text-anchor="middle" dominant-baseline="middle">f(0)</text>
<rect class="b3" x="601" y="74" width="52" height="30"/>
<text class="tb" x="627" y="89" text-anchor="middle" dominant-baseline="middle">f(3)</text>
<rect class="b3" x="531" y="130" width="52" height="30"/>
<text class="tb" x="557" y="145" text-anchor="middle" dominant-baseline="middle">f(2)</text>
<rect class="b2" x="484" y="186" width="52" height="30"/>
<text class="tb" x="510" y="201" text-anchor="middle" dominant-baseline="middle">f(1)</text>
<rect class="b2" x="578" y="186" width="52" height="30"/>
<text class="tb" x="604" y="201" text-anchor="middle" dominant-baseline="middle">f(0)</text>
<rect class="b2" x="672" y="130" width="52" height="30"/>
<text class="tb" x="698" y="145" text-anchor="middle" dominant-baseline="middle">f(1)</text>
</svg>
<figcaption>图 1：朴素递归算 f(5) 要 15 次调用。橙色是重复计算的 f(3)、f(2)：同色同名的子树一模一样</figcaption>
</figure>

n = 5 时调用 15 次，n = 30 时是 2 692 537 次。把算过的结果存下来（记忆化），n = 30 只要 59 次。两个前提：

- **重叠子问题**：f(3) 在不同分支里反复出现，存下来才有意义。归并排序的左右两半不重叠，记忆化没有用。
- **最优子结构**：大问题的最优解里，包含的子问题解也是最优的。凑 6 元的最优方案去掉一枚 3，剩下的一定是凑 3 元的最优方案，否则换成更好的就矛盾了。

自底向上按 n 从小到大填，只依赖前两个值，两个变量就够：

```java
static long climb(int n) {
    long prev = 1, cur = 1;                 // f(0), f(1)
    for (int i = 2; i <= n; i++) {
        long next = prev + cur;
        prev = cur;
        cur = next;
    }
    return cur;
}
```

## 二、四步法：打家劫舍与零钱兑换

**打家劫舍**：一排房子，不能偷相邻的两间，求最大金额。

| 步骤 | 内容 |
| --- | --- |
| 状态 | f(i) = 只考虑前 i 间时的最大金额 |
| 转移 | 不偷第 i 间：f(i−1)；偷：f(i−2) + 金额。取较大值 |
| 初值 | f(0) = 0，再往前也当作 0 |
| 顺序 | i 从小到大 |

```java
static int rob(int[] a) {
    int skip = 0, best = 0;                 // f(i-2), f(i-1)
    for (int v : a) {
        int now = Math.max(best, skip + v); // 不偷 / 偷
        skip = best;
        best = now;
    }
    return best;
}
```

`[2, 7, 9, 3, 1]` 依次得到 2、7、11、11、12。注意答案不是「奇数位之和与偶数位之和取大」：`[2, 1, 1, 2]` 要隔两间偷，得 4，而那两个和都是 3。

**零钱兑换**：每种硬币不限数量，凑出 amount 最少要几枚？

- 状态：dp[x] = 凑出 x 的最少枚数。
- 转移：枚举最后一枚 c，dp[x] = min(dp[x − c]) + 1。
- 初值：dp[0] = 0，其余填「凑不出」。用 amount + 1 当无穷大，因为最多只会用 amount 枚。
- 顺序：x 从小到大，算 dp[x] 时比它小的都已算好。

```java
static int[] coinTable(int[] coins, int amount) {
    int inf = amount + 1;                   // 最多用 amount 枚，inf 不可能是真答案
    int[] dp = new int[amount + 1];
    Arrays.fill(dp, inf);
    dp[0] = 0;
    for (int x = 1; x <= amount; x++) {
        for (int c : coins) {
            if (c <= x) dp[x] = Math.min(dp[x], dp[x - c] + 1);
        }
    }
    return dp;
}
```

金额有 amount 个，每个试 k 种硬币，时间 O(amount · k)，空间 O(amount)。

## 三、最长递增子序列：两种状态定义

`[10, 9, 2, 5, 3, 7, 101, 18]`，子序列不要求连续。

**O(n²)**：f[i] = **以 a[i] 结尾**的最长长度，在前面找比它小的里面 f 最大的接上去。必须带上「以 a[i] 结尾」，否则不知道能不能接。

```java
static int[] lisTable(int[] a) {
    int[] f = new int[a.length];            // f[i]：以 a[i] 结尾的 LIS 长度
    for (int i = 0; i < a.length; i++) {
        f[i] = 1;
        for (int j = 0; j < i; j++) {
            if (a[j] < a[i]) f[i] = Math.max(f[i], f[j] + 1);
        }
    }
    return f;
}
```

结果是 `[1, 1, 1, 2, 2, 3, 4, 4]`，答案取**全表最大值** 4，不是最后一个格子。

**O(n log n)**：换一个状态，tails[k] = 长度为 k+1 的递增子序列中，**末尾最小**是多少。末尾越小，后面越容易接。tails 一定严格递增，于是每个数可以用[二分](#/sort/binary-search)找位置：

```java
static int lis(int[] a) {
    int[] tails = new int[a.length];        // tails[k]：长度 k+1 的递增子序列，末尾最小是多少
    int size = 0;
    for (int v : a) {
        int lo = 0, hi = size;
        while (lo < hi) {                   // 第一个 >= v 的位置
            int mid = lo + (hi - lo) / 2;
            if (tails[mid] >= v) hi = mid;
            else lo = mid + 1;
        }
        tails[lo] = v;
        if (lo == size) size++;
    }
    return size;
}
```

| 读入 | 动作 | tails |
| --- | --- | --- |
| 10 | 追加 | [10] |
| 9 | 替换 10 | [9] |
| 2 | 替换 9 | [2] |
| 5 | 追加 | [2, 5] |
| 3 | 替换 5 | [2, 3] |
| 7 | 追加 | [2, 3, 7] |
| 101 | 追加 | [2, 3, 7, 101] |
| 18 | 替换 101 | [2, 3, 7, 18] |

tails 的长度是答案，**内容却不一定是一条真实的子序列**。`[3, 5, 6, 2]` 跑完 tails 是 `[2, 5, 6]`，而 2 排在 5、6 后面，真正的 LIS 是 `[3, 5, 6]`。

## 四、两个字符串：LCS 与编辑距离

涉及两个序列时，状态几乎总是 f[i][j] = 「s 的前 i 个字符与 t 的前 j 个字符」的答案，第 0 行、第 0 列对应空串。

**最长公共子序列**：末尾字符相等就一起收下，不等就丢掉其中一个的末尾。

```java
static int[][] lcsTable(String s, String t) {
    int m = s.length(), n = t.length();
    int[][] f = new int[m + 1][n + 1];      // 第 0 行、第 0 列对应空串，默认 0
    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (s.charAt(i - 1) == t.charAt(j - 1)) f[i][j] = f[i - 1][j - 1] + 1;
            else f[i][j] = Math.max(f[i - 1][j], f[i][j - 1]);
        }
    }
    return f;
}
```

<figure class="fig">
<svg viewBox="0 0 760 300" class="dg" role="img" aria-label="图 2：ABCBDAB 与 BDCABA 的 LCS 表格，右下角为 4，回溯路径收下 B C B A">
<text class="tb" x="95" y="32" text-anchor="middle">空</text>
<text class="tb" x="145" y="32" text-anchor="middle">B</text>
<text class="tb" x="195" y="32" text-anchor="middle">D</text>
<text class="tb" x="245" y="32" text-anchor="middle">C</text>
<text class="tb" x="295" y="32" text-anchor="middle">A</text>
<text class="tb" x="345" y="32" text-anchor="middle">B</text>
<text class="tb" x="395" y="32" text-anchor="middle">A</text>
<text class="tb" x="54" y="60" text-anchor="middle">空</text>
<text class="tb" x="54" y="91" text-anchor="middle">A</text>
<text class="tb" x="54" y="122" text-anchor="middle">B</text>
<text class="tb" x="54" y="153" text-anchor="middle">C</text>
<text class="tb" x="54" y="184" text-anchor="middle">B</text>
<text class="tb" x="54" y="215" text-anchor="middle">D</text>
<text class="tb" x="54" y="246" text-anchor="middle">A</text>
<text class="tb" x="54" y="277" text-anchor="middle">B</text>
<rect class="b1" x="70" y="71" width="50" height="31"/>
<rect class="b2" x="120" y="102" width="50" height="31"/>
<rect class="b1" x="170" y="102" width="50" height="31"/>
<rect class="b2" x="220" y="133" width="50" height="31"/>
<rect class="b1" x="270" y="133" width="50" height="31"/>
<rect class="b2" x="320" y="164" width="50" height="31"/>
<rect class="b1" x="320" y="195" width="50" height="31"/>
<rect class="b2" x="370" y="226" width="50" height="31"/>
<rect class="b1" x="370" y="257" width="50" height="31"/>
<line class="l" x1="70" y1="40" x2="420" y2="40"/>
<line class="l" x1="70" y1="71" x2="420" y2="71"/>
<line class="l" x1="70" y1="102" x2="420" y2="102"/>
<line class="l" x1="70" y1="133" x2="420" y2="133"/>
<line class="l" x1="70" y1="164" x2="420" y2="164"/>
<line class="l" x1="70" y1="195" x2="420" y2="195"/>
<line class="l" x1="70" y1="226" x2="420" y2="226"/>
<line class="l" x1="70" y1="257" x2="420" y2="257"/>
<line class="l" x1="70" y1="288" x2="420" y2="288"/>
<line class="l" x1="70" y1="40" x2="70" y2="288"/>
<line class="l" x1="120" y1="40" x2="120" y2="288"/>
<line class="l" x1="170" y1="40" x2="170" y2="288"/>
<line class="l" x1="220" y1="40" x2="220" y2="288"/>
<line class="l" x1="270" y1="40" x2="270" y2="288"/>
<line class="l" x1="320" y1="40" x2="320" y2="288"/>
<line class="l" x1="370" y1="40" x2="370" y2="288"/>
<line class="l" x1="420" y1="40" x2="420" y2="288"/>
<text class="t" x="95" y="60" text-anchor="middle">0</text>
<text class="t" x="145" y="60" text-anchor="middle">0</text>
<text class="t" x="195" y="60" text-anchor="middle">0</text>
<text class="t" x="245" y="60" text-anchor="middle">0</text>
<text class="t" x="295" y="60" text-anchor="middle">0</text>
<text class="t" x="345" y="60" text-anchor="middle">0</text>
<text class="t" x="395" y="60" text-anchor="middle">0</text>
<text class="t" x="95" y="91" text-anchor="middle">0</text>
<text class="t" x="145" y="91" text-anchor="middle">0</text>
<text class="t" x="195" y="91" text-anchor="middle">0</text>
<text class="t" x="245" y="91" text-anchor="middle">0</text>
<text class="t" x="295" y="91" text-anchor="middle">1</text>
<text class="t" x="345" y="91" text-anchor="middle">1</text>
<text class="t" x="395" y="91" text-anchor="middle">1</text>
<text class="t" x="95" y="122" text-anchor="middle">0</text>
<text class="t" x="145" y="122" text-anchor="middle">1</text>
<text class="t" x="195" y="122" text-anchor="middle">1</text>
<text class="t" x="245" y="122" text-anchor="middle">1</text>
<text class="t" x="295" y="122" text-anchor="middle">1</text>
<text class="t" x="345" y="122" text-anchor="middle">2</text>
<text class="t" x="395" y="122" text-anchor="middle">2</text>
<text class="t" x="95" y="153" text-anchor="middle">0</text>
<text class="t" x="145" y="153" text-anchor="middle">1</text>
<text class="t" x="195" y="153" text-anchor="middle">1</text>
<text class="t" x="245" y="153" text-anchor="middle">2</text>
<text class="t" x="295" y="153" text-anchor="middle">2</text>
<text class="t" x="345" y="153" text-anchor="middle">2</text>
<text class="t" x="395" y="153" text-anchor="middle">2</text>
<text class="t" x="95" y="184" text-anchor="middle">0</text>
<text class="t" x="145" y="184" text-anchor="middle">1</text>
<text class="t" x="195" y="184" text-anchor="middle">1</text>
<text class="t" x="245" y="184" text-anchor="middle">2</text>
<text class="t" x="295" y="184" text-anchor="middle">2</text>
<text class="t" x="345" y="184" text-anchor="middle">3</text>
<text class="t" x="395" y="184" text-anchor="middle">3</text>
<text class="t" x="95" y="215" text-anchor="middle">0</text>
<text class="t" x="145" y="215" text-anchor="middle">1</text>
<text class="t" x="195" y="215" text-anchor="middle">2</text>
<text class="t" x="245" y="215" text-anchor="middle">2</text>
<text class="t" x="295" y="215" text-anchor="middle">2</text>
<text class="t" x="345" y="215" text-anchor="middle">3</text>
<text class="t" x="395" y="215" text-anchor="middle">3</text>
<text class="t" x="95" y="246" text-anchor="middle">0</text>
<text class="t" x="145" y="246" text-anchor="middle">1</text>
<text class="t" x="195" y="246" text-anchor="middle">2</text>
<text class="t" x="245" y="246" text-anchor="middle">2</text>
<text class="t" x="295" y="246" text-anchor="middle">3</text>
<text class="t" x="345" y="246" text-anchor="middle">3</text>
<text class="t" x="395" y="246" text-anchor="middle">4</text>
<text class="t" x="95" y="277" text-anchor="middle">0</text>
<text class="t" x="145" y="277" text-anchor="middle">1</text>
<text class="t" x="195" y="277" text-anchor="middle">2</text>
<text class="t" x="245" y="277" text-anchor="middle">2</text>
<text class="t" x="295" y="277" text-anchor="middle">3</text>
<text class="t" x="345" y="277" text-anchor="middle">4</text>
<text class="t" x="395" y="277" text-anchor="middle">4</text>
<text class="tb" x="450" y="60">字符相等：左上角 + 1</text>
<text class="tb" x="450" y="86">不等：max(上, 左)</text>
<text class="t" x="450" y="138">回溯时：</text>
<text class="ts" x="450" y="164">相等 → 收下字符，走左上</text>
<text class="ts" x="450" y="188">不等 → 走上、左中较大的一个</text>
<text class="ts" x="450" y="212">（相同时约定往上走）</text>
<text class="ta" x="450" y="262">长度 4，结果 BCBA</text>
</svg>
<figcaption>图 2：LCS 填完的表。从右下角 4 往回走，绿色格子是两边字符相等、斜着走的位置，自下而上收下 A、B、C、B，反转后是 BCBA</figcaption>
</figure>

**编辑距离**：插入、删除、替换各算一步，s 变成 t 最少几步？

```java
static int[][] editTable(String s, String t) {
    int m = s.length(), n = t.length();
    int[][] f = new int[m + 1][n + 1];
    for (int i = 0; i <= m; i++) f[i][0] = i;         // 删光 s 的前 i 个
    for (int j = 0; j <= n; j++) f[0][j] = j;         // 插入 t 的前 j 个
    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (s.charAt(i - 1) == t.charAt(j - 1)) f[i][j] = f[i - 1][j - 1];
            else f[i][j] = 1 + Math.min(f[i - 1][j - 1], Math.min(f[i - 1][j], f[i][j - 1]));
        }
    }
    return f;
}
```

三个来源的含义：左上角是把末尾**替换**，上方是**删掉** s 的末尾，左方是**插入** t 的末尾。两者都要填 m · n 个格子，每格 O(1)，时间和空间都是 O(mn)。

<figure class="fig">
<svg viewBox="0 0 760 262" class="dg" role="img" aria-label="图 3：horse 变成 ros 的编辑距离表，右下角为 3，路径经过一次替换和两次删除">
<text class="tb" x="100" y="32" text-anchor="middle">空</text>
<text class="tb" x="160" y="32" text-anchor="middle">r</text>
<text class="tb" x="220" y="32" text-anchor="middle">o</text>
<text class="tb" x="280" y="32" text-anchor="middle">s</text>
<text class="tb" x="54" y="62" text-anchor="middle">空</text>
<text class="tb" x="54" y="96" text-anchor="middle">h</text>
<text class="tb" x="54" y="130" text-anchor="middle">o</text>
<text class="tb" x="54" y="164" text-anchor="middle">r</text>
<text class="tb" x="54" y="198" text-anchor="middle">s</text>
<text class="tb" x="54" y="232" text-anchor="middle">e</text>
<rect class="b1" x="70" y="40" width="60" height="34"/>
<rect class="b1" x="130" y="74" width="60" height="34"/>
<rect class="b2" x="190" y="108" width="60" height="34"/>
<rect class="b1" x="190" y="142" width="60" height="34"/>
<rect class="b2" x="250" y="176" width="60" height="34"/>
<rect class="b1" x="250" y="210" width="60" height="34"/>
<line class="l" x1="70" y1="40" x2="310" y2="40"/>
<line class="l" x1="70" y1="74" x2="310" y2="74"/>
<line class="l" x1="70" y1="108" x2="310" y2="108"/>
<line class="l" x1="70" y1="142" x2="310" y2="142"/>
<line class="l" x1="70" y1="176" x2="310" y2="176"/>
<line class="l" x1="70" y1="210" x2="310" y2="210"/>
<line class="l" x1="70" y1="244" x2="310" y2="244"/>
<line class="l" x1="70" y1="40" x2="70" y2="244"/>
<line class="l" x1="130" y1="40" x2="130" y2="244"/>
<line class="l" x1="190" y1="40" x2="190" y2="244"/>
<line class="l" x1="250" y1="40" x2="250" y2="244"/>
<line class="l" x1="310" y1="40" x2="310" y2="244"/>
<text class="t" x="100" y="62" text-anchor="middle">0</text>
<text class="t" x="160" y="62" text-anchor="middle">1</text>
<text class="t" x="220" y="62" text-anchor="middle">2</text>
<text class="t" x="280" y="62" text-anchor="middle">3</text>
<text class="t" x="100" y="96" text-anchor="middle">1</text>
<text class="t" x="160" y="96" text-anchor="middle">1</text>
<text class="t" x="220" y="96" text-anchor="middle">2</text>
<text class="t" x="280" y="96" text-anchor="middle">3</text>
<text class="t" x="100" y="130" text-anchor="middle">2</text>
<text class="t" x="160" y="130" text-anchor="middle">2</text>
<text class="t" x="220" y="130" text-anchor="middle">1</text>
<text class="t" x="280" y="130" text-anchor="middle">2</text>
<text class="t" x="100" y="164" text-anchor="middle">3</text>
<text class="t" x="160" y="164" text-anchor="middle">2</text>
<text class="t" x="220" y="164" text-anchor="middle">2</text>
<text class="t" x="280" y="164" text-anchor="middle">2</text>
<text class="t" x="100" y="198" text-anchor="middle">4</text>
<text class="t" x="160" y="198" text-anchor="middle">3</text>
<text class="t" x="220" y="198" text-anchor="middle">3</text>
<text class="t" x="280" y="198" text-anchor="middle">2</text>
<text class="t" x="100" y="232" text-anchor="middle">5</text>
<text class="t" x="160" y="232" text-anchor="middle">4</text>
<text class="t" x="220" y="232" text-anchor="middle">4</text>
<text class="t" x="280" y="232" text-anchor="middle">3</text>
<text class="tb" x="350" y="64">从右下角往回走：</text>
<text class="t" x="350" y="94">(5,3) = 3 → 上 (4,3) = 2：删掉第 5 位 e</text>
<text class="t" x="350" y="124">(4,3) = 2 → 左上 (3,2) = 2：s = s，不花钱</text>
<text class="t" x="350" y="154">(3,2) = 2 → 上 (2,2) = 1：删掉第 3 位 r</text>
<text class="t" x="350" y="184">(2,2) = 1 → 左上 (1,1) = 1：o = o</text>
<text class="t" x="350" y="214">(1,1) = 1 → 左上 (0,0) = 0：h 改成 r</text>
</svg>
<figcaption>图 3：horse → ros 的编辑距离表与还原路径。绿色是字符相等、不花代价的格子</figcaption>
</figure>

| 问题 | 初值 | 字符相等 | 字符不等 |
| --- | --- | --- | --- |
| LCS 长度 | 第 0 行、第 0 列为 0 | 左上 + 1 | max(上, 左) |
| 编辑距离 | f[i][0] = i，f[0][j] = j | 左上 | 1 + min(左上, 上, 左) |

## 例子：硬币 [1, 3, 4] 凑 6 的完整表格

| x | 最后一枚是 1 | 最后一枚是 3 | 最后一枚是 4 | dp[x] |
| --- | --- | --- | --- | --- |
| 0 | — | — | — | **0** |
| 1 | dp[0]+1 = 1 | — | — | **1** |
| 2 | dp[1]+1 = 2 | — | — | **2** |
| 3 | dp[2]+1 = 3 | dp[0]+1 = 1 | — | **1** |
| 4 | dp[3]+1 = 2 | dp[1]+1 = 2 | dp[0]+1 = 1 | **1** |
| 5 | dp[4]+1 = 2 | dp[2]+1 = 3 | dp[1]+1 = 2 | **2** |
| 6 | dp[5]+1 = 3 | dp[3]+1 = 2 | dp[2]+1 = 3 | **2** |

x = 6 时，贪心会选 4 那一列得到 3，DP 比较了全部三列，选中 3 那一列得到 2。这也是它比[贪心](#/paradigm/greedy-divide)慢但不会错的原因。

**还原方案**不需要额外数组，从 amount 往回看是哪一枚让等式成立：

```java
static List<Integer> coinPlan(int[] coins, int amount) {
    int[] dp = coinTable(coins, amount);
    List<Integer> plan = new ArrayList<>();
    if (dp[amount] > amount) return plan;
    for (int x = amount; x > 0; ) {
        for (int c : coins) {
            if (c <= x && dp[x - c] + 1 == dp[x]) {   // 这一步就是从 x - c 来的
                plan.add(c);
                x -= c;
                break;
            }
        }
    }
    return plan;
}
```

dp[6] = 2：dp[5] + 1 = 3 不等，dp[3] + 1 = 2 相等，收下 3；dp[3] = 1：dp[0] + 1 相等，再收下 3。结果 `[3, 3]`。

## 深化：滚动数组与左上角的值

编辑距离的第 i 行只依赖第 i−1 行，可以只留一行。难点是更新 f[j] 时需要三个旧值：

- 上方 f[i−1][j]：就是**还没覆盖**的 f[j]；
- 左方 f[i][j−1]：就是**刚更新过**的 f[j−1]；
- 左上 f[i−1][j−1]：已经在上一步被覆盖了，必须**提前存下来**。

```java
static int editDistance(String s, String t) {
    int n = t.length();
    int[] f = new int[n + 1];
    for (int j = 0; j <= n; j++) f[j] = j;
    for (int i = 1; i <= s.length(); i++) {
        int corner = f[0];                            // f[i-1][0]
        f[0] = i;
        for (int j = 1; j <= n; j++) {
            int up = f[j];                            // 覆盖之前是 f[i-1][j]
            if (s.charAt(i - 1) == t.charAt(j - 1)) f[j] = corner;
            else f[j] = 1 + Math.min(corner, Math.min(up, f[j - 1]));
            corner = up;                              // 对下一列来说，它就是左上角
        }
    }
    return f[n];
}
```

忘了保存 `corner`，直接拿 f[j−1] 当左上角，`"aa"` 变 `"a"` 会算出 2，正确答案是 1。空间从 O(mn) 降到 O(n)：两个长度 10 000 的字符串，整张 int 表约 400 MB，一行只要约 40 KB。代价是表没了，图 3 那样的回溯也做不了。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 用 `Integer.MAX_VALUE` 当无穷大再 +1 | 溢出成 −2 147 483 648，被 min 选中 | 用 amount + 1 之类够大但不溢出的值 |
| LIS 返回 f[n−1] | 最后一个元素很小时答案偏小 | 返回全表最大值 |
| 严格递增却用 upperBound | `[7, 7, 7]` 得到 3，应为 1 | 严格递增用第一个 ≥，非严格用第一个 > |
| 把 tails 当成 LIS 输出 | 顺序可能根本不存在于原数组 | 记录每个元素的前驱下标再回溯 |
| 爬楼梯用 int 且 n 较大 | n = 46 时超过 int 上限 | 用 `long` 或按题意取模 |

## 自测题

> [!QUESTION] 记忆化搜索和自底向上填表，怎么选？
> 复杂度相同。状态稀疏、顺序不好定时用记忆化，只算用得到的状态；状态几乎都要算、或想用滚动数组时用填表，没有递归栈溢出的风险。

> [!QUESTION] 为什么 LIS 的状态要写「以 a[i] 结尾」，而打家劫舍写「前 i 间」就行？
> LIS 能不能接上下一个数，取决于末尾的值，状态里必须带着它。打家劫舍的限制只有「不相邻」，f(i−2) 已经保证第 i−1 间没被偷，信息够了。

> [!QUESTION] 编辑距离表里，f[3][2] = 2 是什么意思？
> 把 `hor` 变成 `ro` 最少 2 步：h 改成 r，再删掉末尾的 r。

> [!QUESTION] LCS 的回溯路径唯一吗？
> 不唯一。图 2 约定相等时往上走，得到 BCBA；改成往左走可能得到另一条同样长度为 4 的结果，例如 BDAB。长度唯一，内容不唯一。

> [!QUESTION] n = 100 000 时求 LIS，两种写法分别要多少次基本操作？
> O(n²) 约 n²/2 = 5 × 10⁹ 次比较，要跑数秒；O(n log n) 约 10⁵ × 17 = 1.7 × 10⁶ 次，毫秒级。
