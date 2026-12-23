import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class StringMatchDemo {

    static long comparisons;      // 统计字符比较次数

    static boolean same(char a, char b) {
        comparisons++;
        return a == b;
    }

    static int bruteForce(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        for (int i = 0; i + m <= n; i++) {
            int j = 0;
            while (j < m && same(text.charAt(i + j), pattern.charAt(j))) j++;
            if (j == m) return i;
        }
        return -1;
    }

    /** next[i]：p[0..i] 中「既是真前缀又是后缀」的最长长度 */
    static int[] buildNext(String p) {
        int[] next = new int[p.length()];
        for (int i = 1, j = 0; i < p.length(); i++) {
            while (j > 0 && !same(p.charAt(i), p.charAt(j))) j = next[j - 1];
            if (p.charAt(i) == p.charAt(j)) j++;
            next[i] = j;
        }
        return next;
    }

    /** 反例：失配时直接 j = 0，漏掉较短的候选 */
    static int[] buildNextWrong(String p) {
        int[] next = new int[p.length()];
        for (int i = 1, j = 0; i < p.length(); i++) {
            if (j > 0 && p.charAt(i) != p.charAt(j)) j = 0;
            if (p.charAt(i) == p.charAt(j)) j++;
            next[i] = j;
        }
        return next;
    }

    static int kmp(String text, String pattern) {
        if (pattern.isEmpty()) return 0;
        int[] next = buildNext(pattern);
        for (int i = 0, j = 0; i < text.length(); i++) {
            while (j > 0 && text.charAt(i) != pattern.charAt(j)) j = next[j - 1];
            if (text.charAt(i) == pattern.charAt(j)) j++;
            if (j == pattern.length()) return i - j + 1;
        }
        return -1;
    }

    /** 反例：匹配时失配直接 j = 0 */
    static int kmpWrong(String text, String pattern) {
        for (int i = 0, j = 0; i < text.length(); i++) {
            if (text.charAt(i) != pattern.charAt(j)) j = 0;
            if (text.charAt(i) == pattern.charAt(j)) j++;
            if (j == pattern.length()) return i - j + 1;
        }
        return -1;
    }

    /** 找出所有出现位置，允许重叠 */
    static List<Integer> kmpAll(String text, String pattern) {
        List<Integer> found = new ArrayList<>();
        int[] next = buildNext(pattern);
        for (int i = 0, j = 0; i < text.length(); i++) {
            while (j > 0 && text.charAt(i) != pattern.charAt(j)) j = next[j - 1];
            if (text.charAt(i) == pattern.charAt(j)) j++;
            if (j == pattern.length()) {
                found.add(i - j + 1);
                j = next[j - 1];
            }
        }
        return found;
    }

    /** 与 kmp 流程一致，返回匹配阶段的字符比较次数（每个 i 的最后一次判断只计一次） */
    static int kmpComparisons(String text, String pattern) {
        int[] next = buildNext(pattern);
        int count = 0;
        for (int i = 0, j = 0; i < text.length(); i++) {
            while (true) {
                count++;
                if (text.charAt(i) == pattern.charAt(j)) {
                    j++;
                    break;
                }
                if (j == 0) break;
                j = next[j - 1];
            }
            if (j == pattern.length()) return count;
        }
        return count;
    }

    static int smallestPeriod(String s) {
        int n = s.length();
        return n - buildNext(s)[n - 1];
    }

    /** s 能否由一个更短的串重复若干次得到 */
    static boolean isRepeated(String s) {
        int n = s.length();
        if (n < 2) return false;
        int p = smallestPeriod(s);
        return p < n && n % p == 0;
    }

    static final long BASE = 131, MOD = 1_000_000_007L;

    static int rabinKarp(String text, String pattern) {
        return rabinKarp(text, pattern, BASE, MOD);
    }

    static int spurious;          // 哈希相等但内容不同的次数

    static int rabinKarp(String text, String pattern, long base, long mod) {
        int n = text.length(), m = pattern.length();
        if (m > n) return -1;
        long high = 1, target = 0, window = 0;
        for (int i = 1; i < m; i++) high = high * base % mod;
        for (int i = 0; i < m; i++) {
            target = (target * base + pattern.charAt(i)) % mod;
            window = (window * base + text.charAt(i)) % mod;
        }
        for (int i = 0; ; i++) {
            if (window == target) {
                if (text.regionMatches(i, pattern, 0, m)) return i;
                spurious++;
            }
            if (i + m >= n) return -1;
            window = (window - text.charAt(i) * high % mod + mod) % mod;
            window = (window * base + text.charAt(i + m)) % mod;
        }
    }

    public static void main(String[] args) {
        // 暴力最坏情况
        String worst = "a".repeat(9) + "b";
        comparisons = 0;
        assert bruteForce(worst, "aaab") == 6 && comparisons == 28;
        assert kmp(worst, "aaab") == 6 && kmpComparisons(worst, "aaab") == 16;
        String big = "a".repeat(99_999) + "b", bigP = "a".repeat(999) + "b";
        comparisons = 0;
        assert bruteForce(big, bigP) == 99_000 && comparisons == 99_001_000L;
        assert kmp(big, bigP) == 99_000;
        assert kmpComparisons(big, bigP) == 199_000;

        // next 数组
        assert Arrays.equals(buildNext("abacabab"), new int[]{0, 0, 1, 0, 1, 2, 3, 2});
        assert Arrays.equals(buildNextWrong("abacabab"), new int[]{0, 0, 1, 0, 1, 2, 3, 0});
        assert kmpWrong("aaab", "aab") == -1 && kmp("aaab", "aab") == 1;
        assert Arrays.equals(buildNext("aabaaab"), new int[]{0, 1, 0, 1, 2, 2, 3});
        assert smallestPeriod("abacabacab") == 4 && buildNext("abacabacab")[9] == 6 && !isRepeated("abacabacab");
        assert Arrays.equals(buildNext("aaaa"), new int[]{0, 1, 2, 3});
        String text = "abacabacabab";
        assert kmp(text, "abacabab") == 4;
        assert traceMatch(text, "abacabab").equals("1 2 3 4 5 6 7 7->3->4 5 6 7 8");
        assert kmpComparisons(text, "abacabab") == 13;
        comparisons = 0;
        bruteForce(text, "abacabab");
        assert comparisons == 20;
        assert kmpAll("aaaa", "aa").equals(List.of(0, 1, 2));
        assert kmpAll("ababababa", "aba").equals(List.of(0, 2, 4, 6));

        // 最小周期
        assert smallestPeriod("abcabcabcab") == 3 && !isRepeated("abcabcabcab");
        assert buildNext("abcabcabcab")[10] == 8 && buildNext("abcabcabcabc")[11] == 9;
        assert smallestPeriod("abcabcabcabc") == 3 && isRepeated("abcabcabcabc");
        assert smallestPeriod("abacabab") == 6 && !isRepeated("abacabab") && !isRepeated("a");

        // Rabin-Karp：数字串，base 10 mod 13
        int[] windowHash = {4, 12, 7, 12, 0};
        String digits = "7324156";
        assert 415 % 13 == 12 && digits.indexOf("415") == 3;
        for (int i = 0; i < 5; i++) {
            assert Integer.parseInt(digits.substring(i, i + 3)) % 13 == windowHash[i];
            if (i == 0) continue;
            int out = digits.charAt(i - 1) - '0', in = digits.charAt(i + 2) - '0';
            assert Math.floorMod((windowHash[i - 1] - out * (100 % 13)) * 10 + in, 13) == windowHash[i];
        }

        // 随机对拍
        Random r = new Random(42);
        for (int t = 0; t < 50_000; t++) {
            String s = random(r, r.nextInt(16)), p = random(r, 1 + r.nextInt(4));
            int expect = s.indexOf(p);
            assert bruteForce(s, p) == expect && kmp(s, p) == expect && rabinKarp(s, p) == expect;
            assert rabinKarp(s, p, 10, 13) == expect;
            List<Integer> all = new ArrayList<>();
            for (int i = s.indexOf(p); i >= 0; i = s.indexOf(p, i + 1)) all.add(i);
            assert kmpAll(s, p).equals(all);
            assert kmpComparisons(s, p) <= 2 * s.length();
            if (!s.isEmpty()) {
                int[] naive = new int[s.length()];
                for (int i = 0; i < s.length(); i++)
                    for (int len = i; len > 0 && naive[i] == 0; len--)
                        if (s.substring(0, len).equals(s.substring(i + 1 - len, i + 1))) naive[i] = len;
                assert Arrays.equals(buildNext(s), naive);
                int period = 1;
                while (!periodic(s, period)) period++;
                assert smallestPeriod(s) == period;
                boolean rep = false;
                for (int d = 1; d < s.length(); d++)
                    if (s.length() % d == 0 && s.substring(0, d).repeat(s.length() / d).equals(s)) rep = true;
                assert isRepeated(s) == rep;
            }
        }
        assert spurious > 0;
        assert kmp("abc", "") == 0 && kmp("", "a") == -1 && rabinKarp("a", "ab") == -1;
    }

    static boolean periodic(String s, int p) {
        for (int i = p; i < s.length(); i++) if (s.charAt(i) != s.charAt(i - p)) return false;
        return true;
    }

    static String random(Random r, int len) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append((char) ('a' + r.nextInt(2)));
        return sb.toString();
    }

    /** 依次记录处理完每个文本字符后的 j，发生回退时写出路径 */
    static String traceMatch(String text, String p) {
        List<String> steps = new ArrayList<>();
        int[] next = buildNext(p);
        for (int i = 0, j = 0; i < text.length() && j < p.length(); i++) {
            String path = "";
            while (j > 0 && text.charAt(i) != p.charAt(j)) {
                path += j + "->";
                j = next[j - 1];
                path += j + "->";
            }
            if (text.charAt(i) == p.charAt(j)) j++;
            steps.add(path + j);
        }
        return String.join(" ", steps);
    }
}
