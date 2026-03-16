import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class RateLimiter {
    private static class TokenBucket {
        AtomicInteger tokens;
        AtomicLong lastRefillTime;
        int maxTokens;
        long resetIntervalMillis;

        public TokenBucket(int maxTokens, long resetIntervalMillis) {
            this.maxTokens = maxTokens;
            this.tokens = new AtomicInteger(maxTokens);
            this.lastRefillTime = new AtomicLong(System.currentTimeMillis());
            this.resetIntervalMillis = resetIntervalMillis;
        }

        public void refill() {
            long now = System.currentTimeMillis();
            long last = lastRefillTime.get();
            if (now - last > resetIntervalMillis) {
                if (lastRefillTime.compareAndSet(last, now)) {
                    tokens.set(maxTokens);
                }
            }
        }
    }

    private final Map<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();

    public String checkRateLimit(String clientId) {
        TokenBucket bucket = clientBuckets.computeIfAbsent(clientId, k -> new TokenBucket(1000, 3600 * 1000));
        bucket.refill();

        while (true) {
            int currentTokens = bucket.tokens.get();
            if (currentTokens > 0) {
                if (bucket.tokens.compareAndSet(currentTokens, currentTokens - 1)) {
                    return "Allowed (" + (currentTokens - 1) + " requests remaining)";
                }
            } else {
                long retryAfter = (bucket.resetIntervalMillis - (System.currentTimeMillis() - bucket.lastRefillTime.get())) / 1000;
                return "Denied (0 requests remaining, retry after " + retryAfter + "s)";
            }
        }
    }

    public String getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        if (bucket == null) return "No data";
        bucket.refill();
        int used = bucket.maxTokens - bucket.tokens.get();
        long resetTime = (bucket.lastRefillTime.get() + bucket.resetIntervalMillis) / 1000;
        return String.format("{used: %d, limit: %d, reset: %d}", used, bucket.maxTokens, resetTime);
    }

    public static void main(String[] args) {
        RateLimiter limiter = new RateLimiter();
        System.out.println("checkRateLimit(\"abc123\") \u2192 " + limiter.checkRateLimit("abc123"));
        System.out.println("checkRateLimit(\"abc123\") \u2192 " + limiter.checkRateLimit("abc123"));
        
        System.out.println("getRateLimitStatus(\"abc123\") \u2192 " + limiter.getRateLimitStatus("abc123"));
    }
}
