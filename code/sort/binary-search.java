import java.util.Arrays;
import java.util.Random;

public class BinarySearchDemo {

    /** 等值查找：找不到返回 -1 */
    static int search(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) return mid;
            if (a[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    /** 第一个 >= target 的下标；全都小于 target 时返回 a.length */
    static int lowerBound(int[] a, int target) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= target) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    /** 等于 target 的区间 [首, 尾]，不存在返回 {-1, -1} */
    static int[] range(int[] a, int target) {
        int first = lowerBound(a, target);
        if (first == a.length || a[first] != target) return new int[]{-1, -1};
        int last = upperBound(a, target) - 1;
        return new int[]{first, last};
    }

    /** 第一个 > target 的下标 */
    static int upperBound(int[] a, int target) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > target) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    /** 旋转过的升序数组（无重复元素）里找 target */
    static int searchRotated(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) return mid;
            if (a[lo] <= a[mid]) {
                if (a[lo] <= target && target < a[mid]) hi = mid - 1;
                else lo = mid + 1;
            } else {
                if (a[mid] < target && target <= a[hi]) lo = mid + 1;
                else hi = mid - 1;
            }
        }
        return -1;
    }

    /** 答案二分：运完所有货物（顺序不能变）在 days 天内需要的最小载重 */
    static int minCapacity(int[] weights, int days) {
        int lo = 0, hi = 0;
        for (int w : weights) {
            lo = Math.max(lo, w);
            hi += w;
        }
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (daysNeeded(weights, mid) <= days) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static int daysNeeded(int[] weights, int capacity) {
        int days = 1, load = 0;
        for (int w : weights) {
            if (load + w > capacity) {
                days++;
                load = 0;
            }
            load += w;
        }
        return days;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 5, 5, 5, 8, 11, 14};
        assert lowerBound(a, 5) == 2 && upperBound(a, 5) == 5;
        assert Arrays.equals(range(a, 5), new int[]{2, 4});
        assert Arrays.equals(range(a, 6), new int[]{-1, -1});
        assert lowerBound(a, 100) == 8 && lowerBound(a, 0) == 0;
        assert search(a, 11) == 6 && search(a, 7) == -1 && search(new int[0], 1) == -1;
        assert lowerBound(new int[0], 1) == 0;

        // (lo + hi) / 2 溢出
        int lo = 1_500_000_000, hi = 2_000_000_000;
        assert (lo + hi) / 2 == -397_483_648;
        assert lo + (hi - lo) / 2 == 1_750_000_000;

        assert searchRotated(new int[]{8, 11, 14, 1, 3, 5}, 3) == 4;
        assert searchRotated(new int[]{8, 11, 14, 1, 3, 5}, 9) == -1;

        int[] w = {3, 2, 2, 4, 1, 4};
        assert minCapacity(w, 3) == 6;
        assert daysNeeded(w, 6) == 3 && daysNeeded(w, 5) == 4;
        assert daysNeeded(w, 10) == 2 && daysNeeded(w, 7) == 3;

        Random r = new Random(42);
        for (int t = 0; t < 20_000; t++) {
            int[] b = r.ints(r.nextInt(12), 0, 10).sorted().toArray();
            int x = r.nextInt(12) - 1;
            int lb = 0;
            while (lb < b.length && b[lb] < x) lb++;
            int ub = lb;
            while (ub < b.length && b[ub] == x) ub++;
            assert lowerBound(b, x) == lb && upperBound(b, x) == ub;
            int s = search(b, x);
            assert lb == ub ? s == -1 : b[s] == x;
        }
    }
}
