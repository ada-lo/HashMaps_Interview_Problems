import java.util.*;

public class PlagiarismDetector {
    private final Map<String, Set<String>> nGramsMap = new HashMap<>();
    private final Map<String, Integer> documentSizeMap = new HashMap<>();

    public void addDocument(String docId, String text) {
        List<String> nGrams = extractNGrams(text, 5);
        documentSizeMap.put(docId, nGrams.size());

        for (String nGram : nGrams) {
            nGramsMap.computeIfAbsent(nGram, k -> new HashSet<>()).add(docId);
        }
    }

    public void analyzeDocument(String newDocId, String newText) {
        List<String> newNGrams = extractNGrams(newText, 5);
        System.out.println("analyzeDocument(\"" + newDocId + "\")");
        System.out.println("\u2192 Extracted " + newNGrams.size() + " n-grams");

        Map<String, Integer> matchCounts = new HashMap<>();
        for (String nGram : newNGrams) {
            Set<String> docs = nGramsMap.getOrDefault(nGram, Collections.emptySet());
            for (String docId : docs) {
                matchCounts.put(docId, matchCounts.getOrDefault(docId, 0) + 1);
            }
        }

        for (Map.Entry<String, Integer> entry : matchCounts.entrySet()) {
            String docId = entry.getKey();
            int matches = entry.getValue();
            double similarity = (double) matches / newNGrams.size() * 100;

            System.out.println("\u2192 Found " + matches + " matching n-grams with \"" + docId + "\"");
            String status = similarity > 50 ? "(PLAGIARISM DETECTED)" : "(suspicious)";
            System.out.printf("\u2192 Similarity: %.1f%% %s%n", similarity, status);
        }
    }

    private List<String> extractNGrams(String text, int n) {
        String[] words = text.toLowerCase().replaceAll("[^a-z\\s]", "").split("\\s+");
        List<String> nGrams = new ArrayList<>();
        if (words.length < n) return nGrams;

        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]).append(" ");
            }
            nGrams.add(sb.toString().trim());
        }
        return nGrams;
    }

    public static void main(String[] args) {
        PlagiarismDetector detector = new PlagiarismDetector();
        String essay089 = "The quick brown fox jumps over the lazy dog. This is a common test sentence used to demonstrate font faces. It contains all the letters of the English alphabet.";
        String essay092 = "In computer science, artificial intelligence, sometimes called machine intelligence, is intelligence demonstrated by machines, in contrast to the natural intelligence displayed by humans and animals. This is a very common definition.";
        detector.addDocument("essay_089.txt", essay089);
        detector.addDocument("essay_092.txt", essay092);

        String testEssay = "In computer science, artificial intelligence, sometimes called machine intelligence, is intelligence demonstrated by machines. The quick brown fox jumps over the lazy dog.";
        detector.analyzeDocument("essay_123.txt", testEssay);
    }
}
