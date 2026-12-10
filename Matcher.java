import java.util.HashSet;
import java.util.Set;

public class Matcher {

    private static final Set<String> STOP_WORDS = new HashSet<>();

    static {
        String[] words = {"a", "an", "the", "in", "on", "at", "with", "of", "and", "or", "for", "near", "by", "from", "to", "my", "i", "was"};
        for (String w : words) {
            STOP_WORDS.add(w);
        }
    }

    /**
     * Calculates a matching score (0.0 to 100.0) between a LOST item and a FOUND item.
     * Returns 0.0 if both items are of the same type.
     */
    public static double calculateMatchScore(Item item1, Item item2) {
        if (item1.getType().equalsIgnoreCase(item2.getType())) {
            return 0.0; // Can't match lost-to-lost or found-to-found
        }

        double score = 0.0;

        // 1. Category check (Weight: 30%)
        boolean categoryMatch = item1.getCategory().equalsIgnoreCase(item2.getCategory());
        if (categoryMatch) {
            score += 30.0;
        }

        // 2. Title matching (Weight: 40%)
        double titleOverlap = getWordOverlapRatio(item1.getTitle(), item2.getTitle());
        score += titleOverlap * 40.0;

        // 3. Location matching (Weight: 15%)
        double locationOverlap = getWordOverlapRatio(item1.getLocation(), item2.getLocation());
        score += locationOverlap * 15.0;

        // 4. Description matching (Weight: 15%)
        double descOverlap = getWordOverlapRatio(item1.getDescription(), item2.getDescription());
        score += descOverlap * 15.0;

        // If the category doesn't match, we penalize the overall score to avoid false positives.
        if (!categoryMatch) {
            score *= 0.3; // Reduce score by 70% if the category is different.
        }

        // Ensure score does not exceed 100.0
        return Math.min(100.0, Math.max(0.0, score));
    }

    private static double getWordOverlapRatio(String str1, String str2) {
        if (str1 == null || str2 == null) return 0.0;

        Set<String> words1 = tokenize(str1);
        Set<String> words2 = tokenize(str2);

        if (words1.isEmpty() || words2.isEmpty()) {
            return 0.0;
        }

        int intersectionCount = 0;
        for (String w : words1) {
            if (words2.contains(w)) {
                intersectionCount++;
            }
        }

        // Use standard Jaccard Index or Overlap Coefficient. Let's use overlap coefficient.
        int minSize = Math.min(words1.size(), words2.size());
        return (double) intersectionCount / minSize;
    }

    private static Set<String> tokenize(String input) {
        Set<String> tokens = new HashSet<>();
        if (input == null) return tokens;

        // Split by non-alphanumeric characters
        String[] words = input.toLowerCase().split("[^a-zA-Z0-9]+");
        for (String w : words) {
            if (w.length() > 1 && !STOP_WORDS.contains(w)) {
                tokens.add(w);
            }
        }
        return tokens;
    }
}
