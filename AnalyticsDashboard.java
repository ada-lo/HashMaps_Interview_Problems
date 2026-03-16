import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class AnalyticsDashboard {
    private final Map<String, AtomicInteger> pageViews = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> pageVisitors = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> trafficSources = new ConcurrentHashMap<>();
    private final AtomicInteger totalTraffic = new AtomicInteger(0);

    public void processEvent(String url, String userId, String source) {
        pageViews.computeIfAbsent(url, k -> new AtomicInteger(0)).incrementAndGet();
        Set<String> visitors = pageVisitors.computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet());
        visitors.add(userId);
        trafficSources.computeIfAbsent(source, k -> new AtomicInteger(0)).incrementAndGet();
        totalTraffic.incrementAndGet();
    }

    public void getDashboard() {
        System.out.println("Top Pages:");
        List<Map.Entry<String, AtomicInteger>> sortedPages = new ArrayList<>(pageViews.entrySet());
        sortedPages.sort((a, b) -> Integer.compare(b.getValue().get(), a.getValue().get()));
        
        int rank = 1;
        for (int i = 0; i < Math.min(10, sortedPages.size()); i++) {
            Map.Entry<String, AtomicInteger> entry = sortedPages.get(i);
            String url = entry.getKey();
            int views = entry.getValue().get();
            int unique = pageVisitors.get(url).size();
            System.out.println(rank + ". " + url + " - " + views + " views (" + unique + " unique)");
            rank++;
        }

        System.out.println("\nTraffic Sources:");
        int total = totalTraffic.get();
        if (total == 0) return;

        List<String> sourceStats = new ArrayList<>();
        for (Map.Entry<String, AtomicInteger> entry : trafficSources.entrySet()) {
            double pct = (entry.getValue().get() * 100.0) / total;
            sourceStats.add(String.format("%s: %.1f%%", entry.getKey(), pct));
        }
        System.out.println(String.join(", ", sourceStats));
    }

    public static void main(String[] args) {
        AnalyticsDashboard dashboard = new AnalyticsDashboard();
        dashboard.processEvent("/article/breaking-news", "user_123", "google");
        dashboard.processEvent("/article/breaking-news", "user_456", "facebook");
        dashboard.processEvent("/article/breaking-news", "user_123", "google"); 
        dashboard.processEvent("/sports/championship", "user_789", "direct");
        dashboard.processEvent("/sports/championship", "user_999", "direct");
        
        System.out.println("getDashboard() \u2192");
        dashboard.getDashboard();
    }
}
