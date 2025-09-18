package inferencia_dados_fuzzy.demo;

import java.util.HashSet;
import java.util.Set;

public class InferenceService {
        // -------------------------------
        // Levenshtein Distance
        // -------------------------------
        public static int levenshteinDistance(String s1, String s2) {
            int[][] dp = new int[s1.length() + 1][s2.length() + 1];

            for (int i = 0; i <= s1.length(); i++) {
                for (int j = 0; j <= s2.length(); j++) {
                    if (i == 0) {
                        dp[i][j] = j;
                    } else if (j == 0) {
                        dp[i][j] = i;
                    } else {
                        int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                        dp[i][j] = Math.min(
                                Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                                dp[i - 1][j - 1] + cost
                        );
                    }
                }
            }
            return dp[s1.length()][s2.length()];
        }

        public static double levenshteinSimilarity(String s1, String s2) {
            int distance = levenshteinDistance(s1, s2);
            int maxLen = Math.max(s1.length(), s2.length());
            if (maxLen == 0) return 1.0;
            return 1.0 - ((double) distance / maxLen);
        }

        // -------------------------------
        // Jaro-Winkler Similarity
        // -------------------------------
        public static double jaroWinklerSimilarity(String s1, String s2) {
            if (s1.equals(s2)) return 1.0;

            int maxDist = Math.max(s1.length(), s2.length()) / 2 - 1;
            boolean[] s1Matches = new boolean[s1.length()];
            boolean[] s2Matches = new boolean[s2.length()];

            int matches = 0;
            for (int i = 0; i < s1.length(); i++) {
                int start = Math.max(0, i - maxDist);
                int end = Math.min(i + maxDist + 1, s2.length());
                for (int j = start; j < end; j++) {
                    if (s2Matches[j]) continue;
                    if (s1.charAt(i) != s2.charAt(j)) continue;
                    s1Matches[i] = true;
                    s2Matches[j] = true;
                    matches++;
                    break;
                }
            }

            if (matches == 0) return 0.0;

            double t = 0;
            int k = 0;
            for (int i = 0; i < s1.length(); i++) {
                if (!s1Matches[i]) continue;
                while (!s2Matches[k]) k++;
                if (s1.charAt(i) != s2.charAt(k)) t++;
                k++;
            }
            t /= 2.0;

            double jaro = ((matches / (double) s1.length()) +
                    (matches / (double) s2.length()) +
                    ((matches - t) / matches)) / 3.0;

            // Winkler adjustment (prefix scaling)
            int prefix = 0;
            for (int i = 0; i < Math.min(4, Math.min(s1.length(), s2.length())); i++) {
                if (s1.charAt(i) == s2.charAt(i)) prefix++;
                else break;
            }

            return jaro + (prefix * 0.1 * (1.0 - jaro));
        }

        // -------------------------------
        // N-gram Jaccard Similarity
        // -------------------------------
        public static Set<String> getNGrams(String s, int n) {
            Set<String> ngrams = new HashSet<>();
            if (s.length() < n) {
                ngrams.add(s);
                return ngrams;
            }
            for (int i = 0; i <= s.length() - n; i++) {
                ngrams.add(s.substring(i, i + n));
            }
            return ngrams;
        }

        public static double ngramJaccard(String s1, String s2, int n) {
            Set<String> ngrams1 = getNGrams(s1, n);
            Set<String> ngrams2 = getNGrams(s2, n);

            Set<String> intersection = new HashSet<>(ngrams1);
            intersection.retainAll(ngrams2);

            Set<String> union = new HashSet<>(ngrams1);
            union.addAll(ngrams2);

            if (union.isEmpty()) return 0.0;
            return (double) intersection.size() / union.size();
        }

        // -------------------------------
        // Score combinado
        // -------------------------------
        public static double combinedScore(String s1, String s2,
                                           double wLev, double wJW, double wNgram) {
            double lev = levenshteinSimilarity(s1, s2);
            double jw = jaroWinklerSimilarity(s1, s2);
            double ngram = ngramJaccard(s1, s2, 2); // bigramas

            return (wLev * lev) + (wJW * jw) + (wNgram * ngram);
        }

        // -------------------------------
        // Exemplo de uso
        // -------------------------------
        public static void main(String[] args) {
            String a = "2740934534";
            String b = "2740934";  // faltando caracteres

            System.out.println("Levenshtein Similarity: " + levenshteinSimilarity(a, b));
            System.out.println("Jaro-Winkler Similarity: " + jaroWinklerSimilarity(a, b));
            System.out.println("N-gram Jaccard (bigramas): " + ngramJaccard(a, b, 2));

            double combined = combinedScore(a, b, 0.4, 0.4, 0.2);
            System.out.println("Combined Score: " + combined);
        }
}
