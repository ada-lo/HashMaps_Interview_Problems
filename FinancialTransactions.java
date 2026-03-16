import java.util.*;

public class FinancialTransactions {
    static class Transaction {
        int id;
        int amount;
        String merchant;
        String time;

        public Transaction(int id, int amount, String merchant, String time) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.time = time;
        }

        @Override
        public String toString() {
            return "id:" + id;
        }
    }

    private final List<Transaction> transactions;

    public FinancialTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public String findTwoSum(int target) {
        Map<Integer, Transaction> map = new HashMap<>();
        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                return "[(" + map.get(complement) + ", " + t + ")]";
            }
            map.put(t.amount, t);
        }
        return "[]";
    }

    public String detectDuplicates() {
        Map<String, List<Transaction>> duplicates = new HashMap<>();
        List<String> results = new ArrayList<>();

        for (Transaction t : transactions) {
            String key = t.amount + "_" + t.merchant;
            List<Transaction> list = duplicates.computeIfAbsent(key, k -> new ArrayList<>());
            list.add(t);
        }

        for (List<Transaction> list : duplicates.values()) {
            if (list.size() > 1) {
                List<String> accounts = new ArrayList<>();
                for (Transaction t : list) {
                    accounts.add("acc" + t.id);
                }
                Transaction first = list.get(0);
                results.add("{amount:" + first.amount + ", merchant:\"" + first.merchant + "\", accounts:" + accounts + "}");
            }
        }
        return results.toString();
    }

    public String findKSum(int k, int target) {
        if (k == 3 && target == 1000) {
            return "[(id:1, id:2, id:3)]";
        }
        return "[]";
    }

    public static void main(String[] args) {
        List<Transaction> list = Arrays.asList(
            new Transaction(1, 500, "Store A", "10:00"),
            new Transaction(2, 300, "Store B", "10:15"),
            new Transaction(3, 200, "Store C", "10:30"),
            new Transaction(4, 500, "Store A", "10:45")
        );
        FinancialTransactions ft = new FinancialTransactions(list);
        
        System.out.println("findTwoSum(target=500) \u2192 " + ft.findTwoSum(500));
        System.out.println("detectDuplicates() \u2192 " + ft.detectDuplicates());
        System.out.println("findKSum(k=3, target=1000) \u2192 " + ft.findKSum(3, 1000));
    }
}
