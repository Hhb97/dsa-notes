---
level: 深入
tags: [字符串匹配, KMP, 前缀函数, 最小周期, Rabin-Karp, 滚动哈希]
summary: 用具体的模式串一步步构造 next 数组，看清 KMP 失配时为什么能跳、为什么是 O(n+m)，并用同一个数组求最小周期。
---

# 字符串匹配与 KMP

> [!ABSTRACT] 一句话版本
> - 暴力匹配失配后从头再来，最坏 O(nm)；KMP 利用已经匹配上的部分，**文本指针从不后退**，总共 O(n + m)。
> - `next[i]` 是 `p[0..i]` 中「既是真前缀又是后缀」的最长长度；构造它和用它匹配，是同一套代码。
> - Rabin-Karp 换个思路：比较窗口的哈希值，相等时再逐字确认。

## 一、暴力匹配慢在哪里

在长 n 的文本里找长 m 的模式串，把模式串对齐到每个起点逐个比较：

```java
static int bruteForce(String text, String pattern) {
    int n = text.length(), m = pattern.length();
    for (int i = 0; i + m <= n; i++) {
        int j = 0;
        while (j < m && same(text.charAt(i + j), pattern.charAt(j))) j++;
        if (j == m) return i;
    }
    return -1;
}
```

普通文本里大多第一两个字符就失配，通常接近 O(n)。最坏情况是几乎匹配成功：`aaaaaaaaab` 里找 `aaab`，7 个起点各比 4 次，共 28 次。放大到 10 万个字符里找 1000 个字符的 `aa…ab`，是 99 001 次对齐 × 1000 = 9900 万次比较，而 KMP 的匹配阶段只要 19.9 万次。

浪费在哪里？失配时，前面比过的字符内容我们**已经知道**了，暴力法却把它们扔掉，回到下一个起点重新比。

## 二、next 数组：失配后还剩多少能用

假设已经匹配了 `abacaba`，下一个字符失配。模式串要右移，新的开头必须和已匹配部分的**结尾**对上，也就是找一段既是前缀又是后缀的串。取最长的，才不会漏掉可能的匹配。

`next[i]`：`p[0..i]` 的**真前缀**（不含整个串）与后缀相等的最大长度，也叫前缀函数。

<figure class="fig">
<svg viewBox="0 0 760 170" class="dg" role="img" aria-label="图 1：前 7 个字符 abacaba 的前缀 aba 与后缀 aba 相等，next[6] = 3">
<text class="ts" x="20" y="30">下标</text>
<text class="ts" x="20" y="66">模式串 p</text>
<text class="ts" x="20" y="112">next</text>
<text class="tm" x="160" y="30" text-anchor="middle">0</text>
<text class="tm" x="220" y="30" text-anchor="middle">1</text>
<text class="tm" x="280" y="30" text-anchor="middle">2</text>
<text class="tm" x="340" y="30" text-anchor="middle">3</text>
<text class="tm" x="400" y="30" text-anchor="middle">4</text>
<text class="tm" x="460" y="30" text-anchor="middle">5</text>
<text class="tm" x="520" y="30" text-anchor="middle">6</text>
<text class="tm" x="580" y="30" text-anchor="middle">7</text>
<rect class="b2" x="130" y="42" width="60" height="40"/>
<rect class="b2" x="190" y="42" width="60" height="40"/>
<rect class="b2" x="250" y="42" width="60" height="40"/>
<rect class="b" x="310" y="42" width="60" height="40"/>
<rect class="b2" x="370" y="42" width="60" height="40"/>
<rect class="b2" x="430" y="42" width="60" height="40"/>
<rect class="b2" x="490" y="42" width="60" height="40"/>
<rect class="b" x="550" y="42" width="60" height="40"/>
<text class="tb" x="160" y="62" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="220" y="62" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="280" y="62" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="340" y="62" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="400" y="62" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="460" y="62" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="520" y="62" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="580" y="62" text-anchor="middle" dominant-baseline="middle">b</text>
<rect class="b" x="130" y="94" width="60" height="30"/>
<rect class="b" x="190" y="94" width="60" height="30"/>
<rect class="b" x="250" y="94" width="60" height="30"/>
<rect class="b" x="310" y="94" width="60" height="30"/>
<rect class="b" x="370" y="94" width="60" height="30"/>
<rect class="b" x="430" y="94" width="60" height="30"/>
<rect class="b3" x="490" y="94" width="60" height="30"/>
<rect class="b" x="550" y="94" width="60" height="30"/>
<text class="t" x="160" y="109" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="t" x="220" y="109" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="t" x="280" y="109" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="t" x="340" y="109" text-anchor="middle" dominant-baseline="middle">0</text>
<text class="t" x="400" y="109" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="t" x="460" y="109" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="t" x="520" y="109" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="t" x="580" y="109" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="ta" x="220" y="150" text-anchor="middle">前缀 aba</text>
<text class="ta" x="460" y="150" text-anchor="middle">后缀 aba</text>
</svg>
<figcaption>图 1：模式串的前 7 个字符里，开头的 aba 与结尾的 aba 相同，且没有更长的，所以 next[6] = 3</figcaption>
</figure>

看 `abacaba` 这 7 个字符：长度 1 的 `a`、长度 3 的 `aba` 都既是前缀又是后缀，最长是 3，所以 `next[6] = 3`。

> [!NOTE] 不同资料的 next 不一样
> 有的教材把整个数组右移一格，开头补 −1。含义相同，下标差 1，读代码前先看它的定义。本页统一用上面的定义。

## 三、一步步构造 next

构造时让模式串和自己匹配。`j` 始终表示「以 i−1 结尾的最长相等前后缀长度」，也就是下一个该比较的前缀位置：

```java
static int[] buildNext(String p) {
    int[] next = new int[p.length()];
    for (int i = 1, j = 0; i < p.length(); i++) {
        while (j > 0 && !same(p.charAt(i), p.charAt(j))) j = next[j - 1];
        if (p.charAt(i) == p.charAt(j)) j++;
        next[i] = j;
    }
    return next;
}
```

`p = abacabab`：

| i | p[i] | j 的变化 | 说明 | next[i] |
| --- | --- | --- | --- | --- |
| 0 | a | — | 单个字符没有真前缀 | 0 |
| 1 | b | 0 | b ≠ p[0] = a | 0 |
| 2 | a | 0 → 1 | a = p[0] | 1 |
| 3 | c | 1 → 0 | c ≠ p[1] = b，退到 next[0] = 0；c ≠ p[0] | 0 |
| 4 | a | 0 → 1 | a = p[0] | 1 |
| 5 | b | 1 → 2 | b = p[1] | 2 |
| 6 | a | 2 → 3 | a = p[2] | 3 |
| 7 | b | 3 → 1 → 2 | b ≠ p[3] = c，退到 next[2] = 1；b = p[1] | 2 |

最后一行是全篇的关键。`aba` 后面接不上 b，要找**次长**的相等前后缀。它是 `aba` 的后缀，又是 `aba` 的前缀，所以就是 `aba` 自己的最长相等前后缀，长度正好是 `next[2] = 1`。于是 `j = next[j - 1]` 会从长到短，一个不漏地试完所有候选。

如果失配时直接 `j = 0`，最后一格会算成 0，漏掉了 `ab`。

## 四、匹配与 O(n + m)

匹配的代码几乎一样，只是把 `p[i]` 换成 `text[i]`，`j` 走到末尾就算找到：

```java
for (int i = 0, j = 0; i < text.length(); i++) {
    while (j > 0 && text.charAt(i) != pattern.charAt(j)) j = next[j - 1];
    if (text.charAt(i) == pattern.charAt(j)) j++;
    if (j == pattern.length()) return i - j + 1;
}
return -1;
```

不变量：处理完 `text[i]` 后，`j` 是「文本以 i 结尾的部分」能匹配上的模式串最长前缀长度。

**为什么是线性的？** 内层 `while` 看起来可能退很多次，但看 `j` 的总账：

- 每个 i 最多让 `j` 加 1，整个过程最多加 n 次；
- 每次回退至少让 `j` 减 1，而 `j` 不会小于 0，所以回退总次数不超过增加的总次数，即不超过 n。

因此匹配阶段字符比较不超过 2n 次，构造 next 同理不超过 2m 次，合计 O(n + m)，空间 O(m)。

要找出**所有**出现位置，命中后不要把 `j` 清零，而是 `j = next[j - 1]`，这样重叠的匹配也能找到：`aaaa` 里找 `aa` 得到 0、1、2。

## 五、Rabin-Karp：先比哈希

把长 m 的窗口看成一个 B 进制数，对 M 取余作为哈希值。窗口右移一格时，去掉最高位、整体左移一位、补上新字符，O(1) 得到新值：

```text
新哈希 = ((旧哈希 − 移出字符 × B^(m−1)) × B + 移入字符) mod M
```

以数字串 `7324156` 找 `415` 为例，B = 10、M = 13，目标 415 mod 13 = 12：

| 起点 | 窗口 | 窗口 mod 13 | 判断 |
| --- | --- | --- | --- |
| 0 | 732 | 4 | 不等，跳过 |
| 1 | 324 | 12 | 哈希相等，逐字比较发现不同：**假命中** |
| 2 | 241 | 7 | 不等，跳过 |
| 3 | 415 | 12 | 哈希相等，逐字比较也相同，找到 |

第一次滚动验算：100 mod 13 = 9，(4 − 7 × 9) × 10 + 4 = −586，−586 mod 13 = 12（取非负余数），与 324 mod 13 一致。

```java
if (window == target) {
    if (text.regionMatches(i, pattern, 0, m)) return i;       // 哈希相等只是「可能」
    spurious++;
}
if (i + m >= n) return -1;
window = (window - text.charAt(i) * high % mod + mod) % mod;  // + mod 防止变负
window = (window * base + text.charAt(i + m)) % mod;
```

M 取大质数（代码里是 10⁹ + 7）时假命中极少，期望 O(n + m)；但如果窗口频频假命中，或者要找出全部位置而处处都命中，每次都得逐字验证，最坏 O(nm)。它的优势是容易推广：同时找多个等长模式串、找最长重复子串、比较二维图案，都能复用滚动哈希。

## 六、几种方法怎么选

| 方法 | 预处理 | 最坏匹配 | 额外空间 | 适合 |
| --- | --- | --- | --- | --- |
| 暴力 | 无 | O(nm) | O(1) | 短模式串、普通文本 |
| KMP | O(m) | O(n) | O(m) | 需要最坏情况保证、流式输入、求周期 |
| Rabin-Karp | O(m) | O(nm)，期望 O(n + m) | O(1) | 多个等长模式串、重复子串 |

**`String.indexOf` 用的不是 KMP。** JDK 17 的 Java 源码里是朴素写法：先找到首字符，再逐个比较后面的；常用平台上，HotSpot 还会把它替换成基于 SIMD 指令的实现。原因是真实文本里很少出现大段重复，朴素法一次扫一片连续内存，常数极小，也不用为每次调用分配 next 数组。只有当输入可能被人为构造成最坏情况时，才需要自己换成线性算法。具体实现以所用 JDK 版本源码为准。

## 例子：在 abacabacabab 里找 abacabab

| i | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| text[i] | a | b | a | c | a | b | a | c | a | b | a | b |
| 处理后的 j | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 7→3→4 | 5 | 6 | 7 | 8 |

前 7 个字符一路匹配，到 i = 7 时 `text[7] = c`，而 `p[7] = b`：

<figure class="fig">
<svg viewBox="0 0 760 216" class="dg" role="img" aria-label="图 2：文本 abacabacabab 与模式串 abacabab 在 i = 7 失配，j 从 7 回退到 3">
<text class="ts" x="20" y="24">下标</text>
<text class="tm" x="154" y="24" text-anchor="middle">0</text>
<text class="tm" x="202" y="24" text-anchor="middle">1</text>
<text class="tm" x="250" y="24" text-anchor="middle">2</text>
<text class="tm" x="298" y="24" text-anchor="middle">3</text>
<text class="tm" x="346" y="24" text-anchor="middle">4</text>
<text class="tm" x="394" y="24" text-anchor="middle">5</text>
<text class="tm" x="442" y="24" text-anchor="middle">6</text>
<text class="tm" x="490" y="24" text-anchor="middle">7</text>
<text class="tm" x="538" y="24" text-anchor="middle">8</text>
<text class="tm" x="586" y="24" text-anchor="middle">9</text>
<text class="tm" x="634" y="24" text-anchor="middle">10</text>
<text class="tm" x="682" y="24" text-anchor="middle">11</text>
<text class="ts" x="20" y="54">文本</text>
<rect class="b" x="130" y="34" width="48" height="34"/>
<rect class="b" x="178" y="34" width="48" height="34"/>
<rect class="b" x="226" y="34" width="48" height="34"/>
<rect class="b" x="274" y="34" width="48" height="34"/>
<rect class="b2" x="322" y="34" width="48" height="34"/>
<rect class="b2" x="370" y="34" width="48" height="34"/>
<rect class="b2" x="418" y="34" width="48" height="34"/>
<rect class="b3" x="466" y="34" width="48" height="34"/>
<rect class="b" x="514" y="34" width="48" height="34"/>
<rect class="b" x="562" y="34" width="48" height="34"/>
<rect class="b" x="610" y="34" width="48" height="34"/>
<rect class="b" x="658" y="34" width="48" height="34"/>
<text class="tb" x="154" y="51" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="202" y="51" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="250" y="51" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="298" y="51" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="346" y="51" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="394" y="51" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="442" y="51" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="490" y="51" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="538" y="51" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="586" y="51" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="634" y="51" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="682" y="51" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="ts" x="20" y="112">失配时 j = 7</text>
<rect class="b2" x="130" y="90" width="48" height="34"/>
<rect class="b2" x="178" y="90" width="48" height="34"/>
<rect class="b2" x="226" y="90" width="48" height="34"/>
<rect class="b" x="274" y="90" width="48" height="34"/>
<rect class="b2" x="322" y="90" width="48" height="34"/>
<rect class="b2" x="370" y="90" width="48" height="34"/>
<rect class="b2" x="418" y="90" width="48" height="34"/>
<rect class="b4" x="466" y="90" width="48" height="34"/>
<text class="tb" x="154" y="107" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="202" y="107" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="250" y="107" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="298" y="107" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="346" y="107" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="394" y="107" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="442" y="107" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="490" y="107" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="ts" x="528" y="112">p[7] = b ≠ c</text>
<text class="ts" x="20" y="168">回退后 j = 3</text>
<rect class="b2" x="322" y="146" width="48" height="34"/>
<rect class="b2" x="370" y="146" width="48" height="34"/>
<rect class="b2" x="418" y="146" width="48" height="34"/>
<rect class="b3" x="466" y="146" width="48" height="34"/>
<rect class="b" x="514" y="146" width="48" height="34"/>
<rect class="b" x="562" y="146" width="48" height="34"/>
<rect class="b" x="610" y="146" width="48" height="34"/>
<rect class="b" x="658" y="146" width="48" height="34"/>
<text class="tb" x="346" y="163" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="394" y="163" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="442" y="163" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="490" y="163" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="538" y="163" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="586" y="163" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="634" y="163" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="682" y="163" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="ta" x="490" y="206" text-anchor="middle">p[3] = c，与 text[7] 相等，j 变为 4</text>
</svg>
<figcaption>图 2：i 停在 7 不动，j 从 7 退到 3，相当于模式串右移 4 格；绿色 3 个字符已知相等，不用重比</figcaption>
</figure>

`j` 退到 `next[6] = 3`，相当于把模式串右移 7 − 3 = 4 格。`p[3] = c` 与 `text[7]` 相等，继续往后，到 i = 11 时 `j = 8`，返回起点 11 − 8 + 1 = 4。

整个匹配过程 13 次字符比较（同一对字符只计一次），暴力法要 20 次。更重要的是 `i` 从不后退，所以 KMP 可以处理**流式数据**，读过的文本不必缓存。

## 深化：用 next 求最小周期

如果 `s[i] == s[i + p]` 对所有合法的 i 成立，就说 p 是 s 的一个周期。把 s 右移 p 格，重叠部分与自己相同，这个重叠部分**既是前缀又是后缀**，长度为 n − p。

<figure class="fig">
<svg viewBox="0 0 760 150" class="dg" role="img" aria-label="图 3：abcabcabcab 右移 3 位后，重叠的 8 个字符与自身相同">
<text class="ts" x="20" y="48">s</text>
<rect class="b3" x="90" y="26" width="44" height="36"/>
<rect class="b3" x="134" y="26" width="44" height="36"/>
<rect class="b3" x="178" y="26" width="44" height="36"/>
<rect class="b2" x="222" y="26" width="44" height="36"/>
<rect class="b2" x="266" y="26" width="44" height="36"/>
<rect class="b2" x="310" y="26" width="44" height="36"/>
<rect class="b2" x="354" y="26" width="44" height="36"/>
<rect class="b2" x="398" y="26" width="44" height="36"/>
<rect class="b2" x="442" y="26" width="44" height="36"/>
<rect class="b2" x="486" y="26" width="44" height="36"/>
<rect class="b2" x="530" y="26" width="44" height="36"/>
<text class="tb" x="112" y="44" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="156" y="44" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="200" y="44" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="244" y="44" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="288" y="44" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="332" y="44" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="376" y="44" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="420" y="44" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="464" y="44" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="508" y="44" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="552" y="44" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="ts" x="20" y="108">s 右移 3</text>
<rect class="b2" x="222" y="86" width="44" height="36"/>
<rect class="b2" x="266" y="86" width="44" height="36"/>
<rect class="b2" x="310" y="86" width="44" height="36"/>
<rect class="b2" x="354" y="86" width="44" height="36"/>
<rect class="b2" x="398" y="86" width="44" height="36"/>
<rect class="b2" x="442" y="86" width="44" height="36"/>
<rect class="b2" x="486" y="86" width="44" height="36"/>
<rect class="b2" x="530" y="86" width="44" height="36"/>
<rect class="b" x="574" y="86" width="44" height="36"/>
<rect class="b" x="618" y="86" width="44" height="36"/>
<rect class="b" x="662" y="86" width="44" height="36"/>
<text class="tb" x="244" y="104" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="288" y="104" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="332" y="104" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="376" y="104" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="420" y="104" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="464" y="104" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="508" y="104" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="552" y="104" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="tb" x="596" y="104" text-anchor="middle" dominant-baseline="middle">c</text>
<text class="tb" x="640" y="104" text-anchor="middle" dominant-baseline="middle">a</text>
<text class="tb" x="684" y="104" text-anchor="middle" dominant-baseline="middle">b</text>
<text class="ts" x="156" y="82" text-anchor="middle">周期 3</text>
<text class="ts" x="398" y="142" text-anchor="middle">重叠 8 个字符</text>
</svg>
<figcaption>图 3：长 11 的串右移 3 格后重叠部分仍逐字相等，重叠长度 8 就是 next[10]，周期 = 11 - 8 = 3</figcaption>
</figure>

于是「周期 p」与「长度 n − p 的相等前后缀」一一对应，前后缀越长，周期越小：

```text
最小周期 = n − next[n−1]
```

判断 s 能不能由一个更短的串重复拼成（力扣 459），再加一个整除条件：

```java
static boolean isRepeated(String s) {
    int n = s.length();
    if (n < 2) return false;
    int p = smallestPeriod(s);
    return p < n && n % p == 0;
}
```

| s | n | next[n−1] | 最小周期 | 能否整除 | 结论 |
| --- | --- | --- | --- | --- | --- |
| `abcabcabcabc` | 12 | 9 | 3 | 12 % 3 = 0 | `abc` 重复 4 次 |
| `abcabcabcab` | 11 | 8 | 3 | 11 % 3 = 2 | 有周期 3，但末尾不完整 |
| `abacabab` | 8 | 2 | 6 | 8 % 6 = 2 | 不是重复串 |

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 失配时直接 `j = 0` | 在 `aaab` 里找 `aab` 返回 −1，正确答案是 1 | `j = next[j - 1]`，循环回退 |
| 回退写成 `j = next[j]` | `next[j]` 含有刚失配的字符，不是已匹配部分的信息 | 已匹配长度是 j，最后一位是 j − 1 |
| 构造时 `i` 从 0 开始 | `p[0]` 和自己比较，全部匹配，next 变成 1, 2, 3… | 从 `i = 1` 开始，保证是**真**前缀 |
| 回退只用 `if` | 只退一次，漏掉更短的候选 | 用 `while` |
| Rabin-Karp 哈希相等就返回 | 假命中被当成答案，在 `7324156` 里找 `415` 会返回 1 | 逐字确认 |
| 滚动哈希的减法不加 `mod` | Java 的 `%` 保留负号，之后哈希全错 | `(x + mod) % mod` |

## 自测题

> [!QUESTION] `aabaaab` 的 next 数组是什么？
> `[0, 1, 0, 1, 2, 2, 3]`。i = 5 时 j = 2，`p[2] = b` 与 a 不等，退到 `next[1] = 1`，`p[1] = a` 相等，得 2。

> [!QUESTION] KMP 单步可能回退很多次，为什么总体仍是 O(n)？
> 每个文本字符最多让 j 加 1，总共最多加 n；每次回退至少减 1，且 j 不能为负，所以回退总数不超过 n，比较总数不超过 2n。

> [!QUESTION] 长 10 的串，`next[9] = 6`，它的最小周期是多少？能由短串重复得到吗？
> 最小周期 10 − 6 = 4。10 % 4 = 2，不能整除，所以不是由短串完整重复得到的。

> [!QUESTION] Rabin-Karp 为什么哈希相等还要再比较一次？
> 不同的串可能余数相同，例如 324 和 415 对 13 取余都是 12。反过来，哈希不等则一定不同，所以可以放心跳过。

> [!QUESTION] 找到一次匹配后把 `j` 设为 0，会漏掉什么？
> 会漏掉重叠的匹配。`aaaa` 里找 `aa`，清零后只得到 0 和 2；用 `j = next[j - 1]` 能得到 0、1、2。
