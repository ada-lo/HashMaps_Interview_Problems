import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameChecker {
    private final Map<String, Integer> users = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> attempts = new ConcurrentHashMap<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(1);

    public boolean checkAvailability(String username) {
        attempts.computeIfAbsent(username, k -> new AtomicInteger(0)).incrementAndGet();
        return !users.containsKey(username);
    }
    
    public boolean register(String username) {
        if (checkAvailability(username)) {
            return users.putIfAbsent(username, userIdGenerator.getAndIncrement()) == null;
        }
        return false;
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int count = 1;
        while (suggestions.size() < 3) {
            String alt = username + count;
            if (!users.containsKey(alt)) {
                suggestions.add(alt);
            }
            count++;
        }
        return suggestions;
    }

    public String getMostAttempted() {
        String mostAttempted = null;
        int maxAttempts = -1;
        for (Map.Entry<String, AtomicInteger> entry : attempts.entrySet()) {
            if (entry.getValue().get() > maxAttempts) {
                maxAttempts = entry.getValue().get();
                mostAttempted = entry.getKey();
            }
        }
        return mostAttempted + " (" + maxAttempts + " attempts)";
    }

    public static void main(String[] args) {
        UsernameChecker checker = new UsernameChecker();
        checker.register("john_doe");
        System.out.println("checkAvailability(\"john_doe\") -> " + checker.checkAvailability("john_doe")); 
        System.out.println("checkAvailability(\"jane_smith\") -> " + checker.checkAvailability("jane_smith")); 
        System.out.println("suggestAlternatives(\"john_doe\") -> " + checker.suggestAlternatives("john_doe")); 
        
        for(int i=0; i<10543; i++) checker.checkAvailability("admin");
        
        System.out.println("getMostAttempted() -> \"" + checker.getMostAttempted() + "\"");
    }
}
