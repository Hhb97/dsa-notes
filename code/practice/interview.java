import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class InterviewDemo {

    /** 暴力：枚举买入日和卖出日，O(n²) */
    static int maxProfitBrute(int[] prices) {
        int best = 0;
        for (int buy = 0; buy < prices.length; buy++)
            for (int sell = buy + 1; sell < prices.length; sell++)
                best = Math.max(best, prices[sell] - prices[buy]);
        return best;
    }

    /** 优化：固定卖出日，只需要知道它之前的最低价，O(n) */
    static int maxProfit(int[] prices) {
        int lowest = Integer.MAX_VALUE, best = 0;
        for (int p : prices) {
            lowest = Math.min(lowest, p);
            best = Math.max(best, p - lowest);
        }
        return best;
    }

    /** 反例：直接用「最高价 − 最低价」，没管先后顺序 */
    static int maxProfitWrong(int[] prices) {
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int p : prices) {
            lo = Math.min(lo, p);
            hi = Math.max(hi, p);
        }
        return hi - lo;
    }

    /** 追问一：可以交易任意多次（同时最多持有一股） */
    static int maxProfitMany(int[] prices) {
        int sum = 0;
        for (int i = 1; i < prices.length; i++) sum += Math.max(0, prices[i] - prices[i - 1]);
        return sum;
    }

    /** 追问二：最多交易 k 次。hold / cash：第 j 次交易持有 / 已卖出时的最大收益 */
    static int maxProfitK(int[] prices, int k) {
        int[] hold = new int[k + 1], cash = new int[k + 1];
        Arrays.fill(hold, Integer.MIN_VALUE / 2);
        for (int p : prices) {
            for (int j = 1; j <= k; j++) {
                hold[j] = Math.max(hold[j], cash[j - 1] - p);
                cash[j] = Math.max(cash[j], hold[j] + p);
            }
        }
        return cash[k];
    }

    /** 最大的 k 个数：小顶堆里只留 k 个，堆顶是门槛 */
    static int[] topK(int[] a, int k) {
        if (k <= 0) return new int[0];
        PriorityQueue<Integer> heap = new PriorityQueue<>();
        for (int x : a) {
            if (heap.size() < k) heap.offer(x);
            else if (x > heap.peek()) {
                heap.poll();
                heap.offer(x);
            }
        }
        return heap.stream().mapToInt(Integer::intValue).sorted().toArray();
    }

    /** 合并区间：按左端点排序后，只需和结果里的最后一段比较 */
    static int[][] merge(int[][] intervals) {
        int[][] in = intervals.clone();
        Arrays.sort(in, (x, y) -> Integer.compare(x[0], y[0]));
        List<int[]> out = new ArrayList<>();
        for (int[] cur : in) {
            if (out.isEmpty() || out.get(out.size() - 1)[1] < cur[0]) {
                out.add(cur.clone());
            } else {
                int[] last = out.get(out.size() - 1);
                last[1] = Math.max(last[1], cur[1]);
            }
        }
        return out.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        int[] prices = {5, 2, 6, 1, 4, 3};
        assert maxProfitBrute(prices) == 4 && maxProfit(prices) == 4 && maxProfitMany(prices) == 7;
        assert maxProfitK(prices, 1) == 4 && maxProfitK(prices, 2) == 7 && maxProfitK(prices, 0) == 0;
        assert maxProfit(new int[0]) == 0 && maxProfit(new int[]{7}) == 0 && maxProfit(new int[]{9, 5, 1}) == 0;
        assert maxProfitWrong(prices) == 5 && maxProfitWrong(new int[]{9, 5, 1}) == 8;

        assert Arrays.equals(topK(new int[]{4, 9, 1, 7, 3, 8}, 3), new int[]{7, 8, 9});
        assert topK(new int[]{4}, 0).length == 0 && topK(new int[]{4, 2}, 5).length == 2;

        int[][] merged = merge(new int[][]{{8, 10}, {1, 4}, {3, 6}, {9, 12}, {14, 15}});
        assert Arrays.deepEquals(merged, new int[][]{{1, 6}, {8, 12}, {14, 15}});
        assert merge(new int[0][]).length == 0;
        assert Arrays.deepEquals(merge(new int[][]{{1, 9}, {2, 3}}), new int[][]{{1, 9}});

        Random r = new Random(42);
        for (int t = 0; t < 20_000; t++) {
            int[] a = r.ints(r.nextInt(9), 0, 10).toArray();
            assert maxProfit(a) == maxProfitBrute(a);      // 对拍：快解法与暴力比对
            assert maxProfitK(a, 1) == maxProfit(a) && maxProfitK(a, 9) == maxProfitMany(a);
            assert maxProfitK(a, 2) == bruteK(a, 0, 2);
            int k = r.nextInt(6);
            int[] s = a.clone();
            Arrays.sort(s);
            assert Arrays.equals(topK(a, k), Arrays.copyOfRange(s, Math.max(0, s.length - k), s.length));

            int[][] in = new int[r.nextInt(6)][];
            boolean[] covered = new boolean[60];           // 半格表示，区分相邻与重叠
            for (int i = 0; i < in.length; i++) {
                int l = r.nextInt(20), e = l + r.nextInt(6);
                in[i] = new int[]{l, e};
                for (int x = 2 * l; x <= 2 * e; x++) covered[x] = true;
            }
            int segments = 0, total = 0, mergedTotal = 0;
            for (int x = 0; x < 60; x++) {
                if (covered[x]) total++;
                if (covered[x] && (x == 0 || !covered[x - 1])) segments++;
            }
            int[][] out = merge(in);
            for (int[] o : out) mergedTotal += 2 * (o[1] - o[0]) + 1;
            assert out.length == segments && mergedTotal == total;
        }
    }

    static int bruteK(int[] a, int from, int k) {
        if (k == 0) return 0;
        int best = 0;
        for (int i = from; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                best = Math.max(best, a[j] - a[i] + bruteK(a, j, k - 1));
        return best;
    }
}
