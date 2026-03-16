import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class FlashSaleInventoryManager {
    private final Map<String, AtomicInteger> inventory = new ConcurrentHashMap<>();
    private final Map<String, Queue<Integer>> waitingLists = new ConcurrentHashMap<>();

    public void addProduct(String productId, int initialStock) {
        inventory.put(productId, new AtomicInteger(initialStock));
        waitingLists.put(productId, new ConcurrentLinkedQueue<>());
    }

    public int checkStock(String productId) {
        AtomicInteger stock = inventory.get(productId);
        return stock != null ? stock.get() : 0;
    }

    public String purchaseItem(String productId, int userId) {
        AtomicInteger stock = inventory.get(productId);
        if (stock == null) return "Product not found";

        while (true) {
            int currentStock = stock.get();
            if (currentStock <= 0) {
                Queue<Integer> waitList = waitingLists.get(productId);
                waitList.add(userId);
                int position = waitList.size(); 
                return "Added to waiting list, position #" + position;
            }
            if (stock.compareAndSet(currentStock, currentStock - 1)) {
                return "Success, " + (currentStock - 1) + " units remaining";
            }
        }
    }

    public static void main(String[] args) {
        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();
        manager.addProduct("IPHONE15_256GB", 100);
        System.out.println("checkStock(\"IPHONE15_256GB\") -> " + manager.checkStock("IPHONE15_256GB") + " units available");
        System.out.println("purchaseItem(\"IPHONE15_256GB\", 12345) -> " + manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println("purchaseItem(\"IPHONE15_256GB\", 67890) -> " + manager.purchaseItem("IPHONE15_256GB", 67890));
        
        for (int i = 0; i < 98; i++) {
            manager.purchaseItem("IPHONE15_256GB", i);
        }
        System.out.println("purchaseItem(\"IPHONE15_256GB\", 99999) -> " + manager.purchaseItem("IPHONE15_256GB", 99999));
    }
}
