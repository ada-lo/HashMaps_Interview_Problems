import java.util.*;

public class AutocompleteSystem {
    private final Map<String, Integer> queryFrequency = new HashMap<>();

    public void updateFrequency(String query) {
        int oldFreq = queryFrequency.getOrDefault(query, 0);
        int newFreq = oldFreq + 1;
        queryFrequency.put(query, newFreq);
        System.out.println("updateFrequency(\"" + query + "\") \u2192 Frequency: " + oldFreq + " \u2192 " + newFreq);
    }

    public void search(String prefix) {
        System.out.println("search(\"" + prefix + "\") \u2192");
        PriorityQueue<Map.Entry<String, Integer>> minHeap = new PriorityQueue<>(
            Comparator.comparingInt(Map.Entry::getValue)
        );

        for (Map.Entry<String, Integer> entry : queryFrequency.entrySet()) {
            if (entry.getKey().startsWith(prefix)) {
                minHeap.offer(entry);
                if (minHeap.size() > 10) {
                    minHeap.poll();
                }
            }
        }

        List<Map.Entry<String, Integer>> results = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            results.add(minHeap.poll());
        }
        Collections.reverse(results);

        int rank = 1;
        for (Map.Entry<String, Integer> res : results) {
            System.out.println(rank + ". \"" + res.getKey() + "\" (" + res.getValue() + " searches)");
            rank++;
        }
    }

    public static void main(String[] args) {
        AutocompleteSystem system = new AutocompleteSystem();
        system.queryFrequency.put("java tutorial", 1234567);
        system.queryFrequency.put("javascript", 987654);
        system.queryFrequency.put("java download", 456789);
        system.queryFrequency.put("java 21 features", 0);

        system.search("java");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
    }
}
