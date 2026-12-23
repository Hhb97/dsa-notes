---
level: 基础
tags: [数组, 动态数组, 扩容, 均摊, 缓存局部性, 原地算法]
summary: 从地址公式讲清数组为什么能 O(1) 访问、插入删除要搬几个元素，算清 1.5 倍与 2 倍扩容的真实代价，并写对几种原地技巧。
---

# 数组与动态数组

> [!ABSTRACT] 一句话版本
> - 数组 = 一段**连续内存** + 等长的格子，`a[i]` 的地址一次乘法加一次加法就能算出，所以随机访问是 O(1)。
> - 连续的代价是增删要搬家：在下标 i 插入搬 `n - i` 个，删除搬 `n - 1 - i` 个，平均都约 n/2。
> - 动态数组按**倍数**扩容，均摊每次追加 O(1)；按固定长度扩容，n 次追加总共要 O(n²)。

## 一、连续内存与地址公式

要存 100 万个数，还要能立刻取出第 73 万个。如果元素散落在内存各处，只能一个个找过去；数组的办法是让它们紧挨着、每格一样大，于是位置可以**算**出来：

```text
address(a[i]) = 首元素地址 + i × 元素大小
```

<figure class="fig">
<svg viewBox="0 0 760 150" class="dg" role="img" aria-label="图 1：int 数组 3 7 1 8 5 9 连续存放，每格 4 字节，a[5] 的地址是 0x1014">
<text class="ts" x="20" y="30">下标</text>
<text class="ts" x="20" y="72">a[i]</text>
<text class="ts" x="20" y="114">地址</text>
<text class="tm" x="140" y="30" text-anchor="middle">0</text>
<text class="tm" x="240" y="30" text-anchor="middle">1</text>
<text class="tm" x="340" y="30" text-anchor="middle">2</text>
<text class="tm" x="440" y="30" text-anchor="middle">3</text>
<text class="tm" x="540" y="30" text-anchor="middle">4</text>
<text class="tm" x="640" y="30" text-anchor="middle">5</text>
<rect class="b1" x="90" y="46" width="100" height="44"/>
<rect class="b1" x="190" y="46" width="100" height="44"/>
<rect class="b1" x="290" y="46" width="100" height="44"/>
<rect class="b1" x="390" y="46" width="100" height="44"/>
<rect class="b1" x="490" y="46" width="100" height="44"/>
<rect class="b3" x="590" y="46" width="100" height="44"/>
<text class="tb" x="140" y="68" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="240" y="68" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tb" x="340" y="68" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="440" y="68" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="tb" x="540" y="68" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="640" y="68" text-anchor="middle" dominant-baseline="middle">9</text>
<text class="tm" x="140" y="114" text-anchor="middle">0x1000</text>
<text class="tm" x="240" y="114" text-anchor="middle">0x1004</text>
<text class="tm" x="340" y="114" text-anchor="middle">0x1008</text>
<text class="tm" x="440" y="114" text-anchor="middle">0x100C</text>
<text class="tm" x="540" y="114" text-anchor="middle">0x1010</text>
<text class="tm" x="640" y="114" text-anchor="middle">0x1014</text>
<text class="ta" x="380" y="142" text-anchor="middle">a[5] 的地址 = 0x1000 + 5 × 4 = 0x1014（十进制 4096 + 20 = 4116）</text>
</svg>
<figcaption>图 1：每格 4 字节且紧挨着，下标乘 4 就是到首元素的距离，算一次就能定位 a[5]</figcaption>
</figure>

计算量与 i、与数组长度都无关，这就是 O(1) 的来源。下标从 0 开始也由此而来：下标的含义是「距首元素多少格」，首元素的距离是 0。

两个 Java 细节：

- `int[]` 的格子里是数值本身；`Integer[]` 的格子里是**引用**（64 位 HotSpot 默认开启压缩指针，每个 4 字节），对象在堆的别处。引用等长，公式仍成立，只是取值要多跳一次。
- 每次访问都会检查 `0 <= i < length`，越界抛 `ArrayIndexOutOfBoundsException`，而不是像 C 那样读到别人的内存。

## 二、插入与删除：到底搬多少个

<figure class="fig">
<svg viewBox="0 0 760 196" class="dg" role="img" aria-label="图 2：在 3 7 1 8 5 的下标 2 插入 9，5、8、1 依次后移一格">
<text class="ts" x="20" y="58">插入前</text>
<text class="ts" x="20" y="154">插入后</text>
<text class="tm" x="155" y="24" text-anchor="middle">0</text>
<text class="tm" x="245" y="24" text-anchor="middle">1</text>
<text class="tm" x="335" y="24" text-anchor="middle">2</text>
<text class="tm" x="425" y="24" text-anchor="middle">3</text>
<text class="tm" x="515" y="24" text-anchor="middle">4</text>
<text class="tm" x="605" y="24" text-anchor="middle">5</text>
<rect class="b" x="110" y="34" width="90" height="40"/>
<rect class="b" x="200" y="34" width="90" height="40"/>
<rect class="b3" x="290" y="34" width="90" height="40"/>
<rect class="b3" x="380" y="34" width="90" height="40"/>
<rect class="b3" x="470" y="34" width="90" height="40"/>
<rect class="b" x="560" y="34" width="90" height="40"/>
<text class="tb" x="155" y="54" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="245" y="54" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tb" x="335" y="54" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="425" y="54" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="tb" x="515" y="54" text-anchor="middle" dominant-baseline="middle">5</text>
<rect class="b" x="110" y="130" width="90" height="40"/>
<rect class="b" x="200" y="130" width="90" height="40"/>
<rect class="b2" x="290" y="130" width="90" height="40"/>
<rect class="b3" x="380" y="130" width="90" height="40"/>
<rect class="b3" x="470" y="130" width="90" height="40"/>
<rect class="b3" x="560" y="130" width="90" height="40"/>
<text class="tb" x="155" y="150" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="245" y="150" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tb" x="335" y="150" text-anchor="middle" dominant-baseline="middle">9</text>
<text class="tb" x="425" y="150" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="515" y="150" text-anchor="middle" dominant-baseline="middle">8</text>
<text class="tb" x="605" y="150" text-anchor="middle" dominant-baseline="middle">5</text>
<line class="la" x1="335" y1="76" x2="425" y2="126" marker-end="url(#arr-a)"/>
<line class="la" x1="425" y1="76" x2="515" y2="126" marker-end="url(#arr-a)"/>
<line class="la" x1="515" y1="76" x2="605" y2="126" marker-end="url(#arr-a)"/>
<text class="ta" x="352" y="114" text-anchor="end">③</text>
<text class="ta" x="442" y="114" text-anchor="end">②</text>
<text class="ta" x="532" y="114" text-anchor="end">①</text>
<text class="ts" x="335" y="190" text-anchor="middle">腾出的空位写入 9</text>
</svg>
<figcaption>图 2：5 个元素、插在下标 2：从末尾开始搬 5 - 2 = 3 个，先搬 5，最后搬 1</figcaption>
</figure>

搬动方向不能反。插入必须**从后往前**搬，每个元素都落到已经空出来的格子：

```java
static int insert(int[] a, int size, int index, int value) {
    int moved = 0;
    for (int j = size; j > index; j--) {   // 从末尾开始，先搬最后一个
        a[j] = a[j - 1];
        moved++;
    }
    a[index] = value;
    return moved;
}
```

如果从前往后写 `a[j + 1] = a[j]`，图 2 的数组会变成 `[3, 7, 9, 1, 1, 1]`：1 覆盖了 8，再把自己一路复制下去，8 和 5 丢了。删除正好相反，后面的元素往前补，要从前往后搬。

| 操作（有效元素 n 个） | 搬动个数 | n = 5 时所有位置的平均 |
| --- | --- | --- |
| 在下标 i 插入 | n − i | (5+4+3+2+1+0) / 6 = 2.5 |
| 删除下标 i | n − 1 − i | (4+3+2+1+0) / 5 = 2 |
| 末尾追加 / 删除末尾 | 0 | — |

如果不要求保持顺序，删除可以 O(1)：用最后一个元素覆盖被删位置，再让 `size--`。

## 三、动态数组：扩容与均摊

数组长度一旦创建就固定。`ArrayList` 的做法是底层数组留有余量，满了就申请更大的数组、整体复制。JDK 17 中 `new ArrayList<>()` 第一次添加时分配 10 格，之后按 1.5 倍增长：

```java
void add(int value) {
    if (size == data.length) {
        copied += size;                    // 统计用：这次扩容复制了多少个
        data = Arrays.copyOf(data, data.length + (data.length >> 1));
    }
    data[size++] = value;
}
```

追加 100 个元素，容量依次为 10 → 15 → 22 → 33 → 49 → 73 → 109，共复制 10+15+22+33+49+73 = 202 次。单次 `add` 最坏 O(n)，但 100 次追加总共才多花 202 次复制，摊到每次约 2 次，这就是**均摊 O(1)**。更系统的均摊分析见 [复杂度分析](#/basic/complexity)。

能提前知道数量时，用 `new ArrayList<>(n)` 可以把这些复制全部省掉。

## 四、缓存局部性与二维数组

CPU 从内存取数不是一次一个，而是按**缓存行**整块搬，常见大小 64 字节，能放 16 个 `int`。顺序扫描 `int[]` 时，每次未命中会顺带把后面 15 个也带进来。

二维数组因此有了「正确的」遍历方向：按行走是连续的，按列走每步都跨过一整行。

```java
static long sumByRow(int[][] m) {
    long sum = 0;
    for (int r = 0; r < m.length; r++)
        for (int c = 0; c < m[r].length; c++) sum += m[r][c];
    return sum;
}
```

用一个模拟缓存（32 KB、64 字节一行、LRU 淘汰）遍历 1024 × 1024 的 `int` 矩阵，统计未命中次数：

| 遍历方式 | 访问次数 | 未命中次数 | 原因 |
| --- | --- | --- | --- |
| 按行 | 1 048 576 | 65 536 | 每 16 次访问未命中 1 次 |
| 按列 | 1 048 576 | 1 048 576 | 一列跨 1024 个缓存行，缓存只装得下 512 行，等走到下一列，之前的都被淘汰了 |

两者都是 O(n²)，差别全在大 O 看不见的常数里。真实 CPU 有多级缓存和预取，实际差距以测量为准。另外，Java 的 `int[][]` 是「数组的数组」：每一行内部连续，行与行之间不保证相邻。把矩阵压成一维时，`(r, c)` 的下标是 `r * 列数 + c`。

## 五、原地技巧：读写指针与三次反转

**删除所有等于 val 的元素。** 每遇到一个就搬一次后面的元素，最坏 O(n²)。换成读写指针只需一趟：`[0, write)` 始终是已确定保留的元素。

```java
static int removeElement(int[] a, int val) {
    int write = 0;
    for (int read = 0; read < a.length; read++) {
        if (a[read] != val) a[write++] = a[read];
    }
    return write;
}
```

`write <= read` 恒成立，所以写入不会覆盖还没读的数据。`[3, 2, 2, 3, 4]` 删 3 后返回 3，前三格是 `[2, 2, 4]`。同类技巧见 [双指针](#/paradigm/two-pointers)。

**右移 k 位。** 用三次反转，时间 O(n)、空间 O(1)：

<figure class="fig">
<svg viewBox="0 0 760 222" class="dg" role="img" aria-label="图 3：数组 1 到 7 右移 3 位，经过三次反转得到 5 6 7 1 2 3 4">
<text class="ts" x="20" y="34">原数组</text>
<rect class="b1" x="200" y="12" width="60" height="34"/>
<rect class="b1" x="260" y="12" width="60" height="34"/>
<rect class="b1" x="320" y="12" width="60" height="34"/>
<rect class="b1" x="380" y="12" width="60" height="34"/>
<rect class="b3" x="440" y="12" width="60" height="34"/>
<rect class="b3" x="500" y="12" width="60" height="34"/>
<rect class="b3" x="560" y="12" width="60" height="34"/>
<text class="tb" x="230" y="29" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="290" y="29" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="350" y="29" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="410" y="29" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="tb" x="470" y="29" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="530" y="29" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tb" x="590" y="29" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="ts" x="636" y="34"></text>
<text class="ts" x="20" y="88">① 反转 [0, 6]</text>
<rect class="b3" x="200" y="66" width="60" height="34"/>
<rect class="b3" x="260" y="66" width="60" height="34"/>
<rect class="b3" x="320" y="66" width="60" height="34"/>
<rect class="b1" x="380" y="66" width="60" height="34"/>
<rect class="b1" x="440" y="66" width="60" height="34"/>
<rect class="b1" x="500" y="66" width="60" height="34"/>
<rect class="b1" x="560" y="66" width="60" height="34"/>
<text class="tb" x="230" y="83" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tb" x="290" y="83" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tb" x="350" y="83" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="410" y="83" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="tb" x="470" y="83" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="530" y="83" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="590" y="83" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="636" y="88">两段换位</text>
<text class="ts" x="20" y="142">② 反转 [0, 2]</text>
<rect class="b3" x="200" y="120" width="60" height="34"/>
<rect class="b3" x="260" y="120" width="60" height="34"/>
<rect class="b3" x="320" y="120" width="60" height="34"/>
<rect class="b1" x="380" y="120" width="60" height="34"/>
<rect class="b1" x="440" y="120" width="60" height="34"/>
<rect class="b1" x="500" y="120" width="60" height="34"/>
<rect class="b1" x="560" y="120" width="60" height="34"/>
<text class="tb" x="230" y="137" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="290" y="137" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tb" x="350" y="137" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tb" x="410" y="137" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="tb" x="470" y="137" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="530" y="137" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="590" y="137" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="ts" x="636" y="142">前段翻正</text>
<text class="ts" x="20" y="196">③ 反转 [3, 6]</text>
<rect class="b3" x="200" y="174" width="60" height="34"/>
<rect class="b3" x="260" y="174" width="60" height="34"/>
<rect class="b3" x="320" y="174" width="60" height="34"/>
<rect class="b1" x="380" y="174" width="60" height="34"/>
<rect class="b1" x="440" y="174" width="60" height="34"/>
<rect class="b1" x="500" y="174" width="60" height="34"/>
<rect class="b1" x="560" y="174" width="60" height="34"/>
<text class="tb" x="230" y="191" text-anchor="middle" dominant-baseline="middle">5</text>
<text class="tb" x="290" y="191" text-anchor="middle" dominant-baseline="middle">6</text>
<text class="tb" x="350" y="191" text-anchor="middle" dominant-baseline="middle">7</text>
<text class="tb" x="410" y="191" text-anchor="middle" dominant-baseline="middle">1</text>
<text class="tb" x="470" y="191" text-anchor="middle" dominant-baseline="middle">2</text>
<text class="tb" x="530" y="191" text-anchor="middle" dominant-baseline="middle">3</text>
<text class="tb" x="590" y="191" text-anchor="middle" dominant-baseline="middle">4</text>
<text class="ts" x="636" y="196">后段翻正</text>
</svg>
<figcaption>图 3：三次反转实现右移 3 位：先整体反转让后 3 个到前面，再把两段各自翻正</figcaption>
</figure>

```java
static void rotate(int[] a, int k) {
    int n = a.length;
    if (n == 0) return;
    k %= n;                    // k 可能大于 n
    reverse(a, 0, n - 1);
    reverse(a, 0, k - 1);
    reverse(a, k, n - 1);
}
```

## 例子：荷兰国旗，一趟排好 0、1、2

数组里只有 0、1、2，要求一趟扫描原地排好。用三个指针把数组分成四段，循环中始终满足：

- `[0, lt)` 全是 0，`[lt, i)` 全是 1；
- `[i, gt]` 还没看；
- `(gt, 末尾]` 全是 2。

```java
static void sortColors(int[] a) {
    int lt = 0, i = 0, gt = a.length - 1;
    while (i <= gt) {                          // a[gt] 也还没看，所以带等号
        if (a[i] == 0) swap(a, lt++, i++);
        else if (a[i] == 2) swap(a, i, gt--);  // i 不动：换来的数还没看过
        else i++;
    }
}
```

`[2, 0, 2, 1, 1, 0]` 的完整过程：

| 步 | lt | i | gt | a[i] | 动作 | 处理后的数组 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 0 | 0 | 5 | 2 | 与 a[5] 交换，gt = 4 | 0 0 2 1 1 2 |
| 2 | 0 | 0 | 4 | 0 | 与 a[0] 交换，lt = i = 1 | 0 0 2 1 1 2 |
| 3 | 1 | 1 | 4 | 0 | 与 a[1] 交换，lt = i = 2 | 0 0 2 1 1 2 |
| 4 | 2 | 2 | 4 | 2 | 与 a[4] 交换，gt = 3 | 0 0 1 1 2 2 |
| 5 | 2 | 2 | 3 | 1 | i = 3 | 0 0 1 1 2 2 |
| 6 | 2 | 3 | 3 | 1 | i = 4，大于 gt，结束 | 0 0 1 1 2 2 |

和 0 交换后 `i` 可以前进，因为从 `lt` 换过来的只可能是 1（或者就是它自己）；和 2 交换后不能前进，因为从 `gt` 换来的数没检查过。这个三路划分也是快速排序处理大量重复元素的关键，见 [归并排序与快速排序](#/sort/merge-quick)。

## 深化：1.5 倍、2 倍和每次加 10 差在哪

从容量 10 开始追加 100 万个元素，精确统计复制次数：

| 扩容规则 | 扩容次数 | 复制总数 | 平均每个元素 | 刚扩容完的空闲比例 |
| --- | --- | --- | --- | --- |
| 2 倍 | 17 | 1 310 710 | 1.3 | 约 1/2 |
| 1.5 倍 | 29 | 2 430 972 | 2.4 | 约 1/3 |
| 每次 +10 | 99 999 | 49 999 500 000 | 约 5 万 | 趋近 0 |

倍数扩容时，把每次的复制量**从后往前**看是一个递减的等比数列。设最后一次复制了 C 个（C < n）：

- 2 倍：C + C/2 + C/4 + … < 2C < 2n；
- 1.5 倍：C + C/1.5 + C/1.5² + … < 3C < 3n。

都是 n 的常数倍，所以均摊 O(1)。每次 +10 时复制量是 10 + 20 + 30 + …，等差数列求和约 n²/20，均摊 O(n)。1.5 倍与 2 倍只是用复制次数换空闲内存，没有绝对优劣。

**缩容不能卡在同一个边界上。** 假设规则是「满了翻倍、用到一半就减半」，容量 1024 且正好满时，反复「加一个、删一个」：加触发翻倍复制 1024 个，删又触发减半复制 1024 个，1000 轮共复制 2 048 000 个。改成用到 1/4 才减半，同样的操作只复制 1024 个。`ArrayList` 则干脆不自动缩容，需要时手动调用 `trimToSize()`。

## 常见坑

| 错误 | 后果 | 正确做法 |
| --- | --- | --- |
| 正序 `for` 里直接 `list.remove(i)` | `[1, 2, 2, 3]` 删 2 得到 `[1, 2, 3]`：删除后下一个补到 i，却被 `i++` 跳过 | `removeIf`，或倒序遍历 |
| `List<Integer>` 上调用 `list.remove(1)` | 按**下标**删除，`[5, 1, 7]` 变成 `[5, 7]` | 按值删除写 `remove(Integer.valueOf(1))` |
| 荷兰国旗里换 2 之后也 `i++` | `[1, 2, 0]` 得到 `[1, 0, 2]` | 只有换 0 时才前进 |
| `Arrays.asList(new int[]{1, 2, 3})` | 得到长度为 1 的列表，元素是整个数组 | 用 `Integer[]`，或 `Arrays.stream(a).boxed()` |
| `Arrays.fill(grid, new int[3])` | 所有行指向同一个数组，改一行全变 | `new int[2][3]`，或循环里逐行 `new` |

## 自测题

> [!QUESTION] 一个 3 行 4 列的 `int` 矩阵按行压成一维，首元素地址 0x1000，`(2, 3)` 的地址是多少？
> 一维下标是 2 × 4 + 3 = 11，地址是 0x1000 + 11 × 4 = 0x1000 + 44 = 0x102C，正好是最后一个元素。

> [!QUESTION] 长度 5 的数组在下标 2 插入，要搬几个？为什么要从后往前？
> 搬 5 − 2 = 3 个。从前往后搬时，后一个元素还没挪走就被覆盖，`[3, 7, 1, 8, 5]` 会变成 `[3, 7, 9, 1, 1, 1]`。

> [!QUESTION] 单次 `add` 最坏 O(n)，为什么说 `ArrayList` 追加是 O(1)？
> 这是均摊。1.5 倍扩容下 n 次追加的复制总数小于 3n，摊到每次是常数。但某一次 `add` 仍可能很慢，延迟敏感时应预先指定容量。

> [!QUESTION] 按行和按列遍历同一个矩阵，复杂度一样，为什么速度不同？
> 一个 64 字节缓存行装 16 个 int。按行时每 16 次访问只未命中 1 次；矩阵比缓存大时，按列可能次次未命中，在 1024 × 1024 的模拟里是 65 536 对 1 048 576。

> [!QUESTION] 右移 k 位时，为什么先写 `k %= n`？
> 右移 n 位等于没动，k 大于 n 时只有余数有效。不取模的话，`reverse(a, 0, k - 1)` 会越界。例如 n = 7、k = 10 等价于右移 3 位。
