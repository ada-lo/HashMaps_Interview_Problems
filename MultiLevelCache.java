import java.util.*;

public class MultiLevelCache {
    private final LinkedHashMap<String, String> l1Cache;
    private final LinkedHashMap<String, String> l2Cache;

    private int l1Hits = 0, l2Hits = 0, l3Hits = 0, totalRequests = 0;

    public MultiLevelCache(int l1Capacity, int l2Capacity) {
        l1Cache = new LinkedHashMap<String, String>(l1Capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > l1Capacity;
            }
        };
        l2Cache = new LinkedHashMap<String, String>(l2Capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > l2Capacity;
            }
        };
    }

    public void getVideo(String videoId) {
        totalRequests++;
        System.out.println("getVideo(\"" + videoId + "\")");

        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            System.out.println("\u2192 L1 Cache HIT (0.5ms)");
            return;
        }
        System.out.println("\u2192 L1 Cache MISS (0.5ms)");

        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            System.out.println("\u2192 L2 Cache HIT (5ms)");
            l1Cache.put(videoId, l2Cache.get(videoId));
            System.out.println("\u2192 Promoted to L1\n\u2192 Total: 5.5ms");
            return;
        }
        System.out.println("\u2192 L2 Cache MISS");

        l3Hits++;
        System.out.println("\u2192 L3 Database HIT (150ms)");
        l2Cache.put(videoId, "Data for " + videoId);
        System.out.println("\u2192 Added to L2 (access count: 1)");
    }

    public void getStatistics() {
        if (totalRequests == 0) return;
        double l1Rate = (double) l1Hits / totalRequests * 100;
        double l2Rate = (double) l2Hits / totalRequests * 100;
        double l3Rate = (double) l3Hits / totalRequests * 100;

        System.out.println("getStatistics() \u2192");
        System.out.printf("L1: Hit Rate %.0f%%, Avg Time: 0.5ms%n", l1Rate);
        System.out.printf("L2: Hit Rate %.0f%%, Avg Time: 5ms%n", l2Rate);
        System.out.printf("L3: Hit Rate %.0f%%, Avg Time: 150ms%n", l3Rate);
    }

    public static void main(String[] args) {
        MultiLevelCache cache = new MultiLevelCache(10000, 100000);
        cache.getVideo("video_123");
        cache.getVideo("video_123");
        cache.getVideo("video_999");
        cache.getStatistics();
    }
}
