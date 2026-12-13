import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
class hw2{
static class Order {
    private final String customerId;
    private final String city;
    private final double amount;
    private final String status;

    public Order(String customerId, String city, double amount, String status) {
        this.customerId = customerId;
        this.city = city;
        this.amount = amount;
        this.status = status;
    }

    public String getCustomerId() { return customerId; }
    public String getCity() { return city; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
}

    public static void analyze(List<Order> orders) {
        System.out.println("Выручка по городам (PAID):");

        Map<String, Double> cityRevenue = orders.stream()
                .filter(o -> "PAID".equals(o.getStatus()))
                .collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)));

        Map<String, Double> sortedCityRevenue = cityRevenue.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        sortedCityRevenue.forEach((city, sum) -> 
                System.out.printf("%s: %.2f%n", city, sum));

        System.out.println("\nTop-3 клиента (PAID):");
        
        Map<String, Double> customerSums = orders.stream()
                .filter(o -> "PAID".equals(o.getStatus()))
                .collect(Collectors.groupingBy(Order::getCustomerId, Collectors.summingDouble(Order::getAmount)));

        List<String> topCustomers = customerSums.entrySet().stream()
                .sorted((e1, e2) -> {
                    int cmp = Double.compare(e2.getValue(), e1.getValue()); 
                    if (cmp == 0) {
                        return e1.getKey().compareTo(e2.getKey()); 
                    }
                    return cmp;
                })
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int index = 1;
        for (String customerId : topCustomers) {
            System.out.printf("%d. %s - %.2f%n", index++, customerId, customerSums.get(customerId));
        }

        System.out.println("\nЗаказы по статусам:");
        
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        statusCounts.put("PAID", 0L);
        statusCounts.put("REFUNDED", 0L);
        statusCounts.put("PENDING", 0L);

        orders.forEach(order -> statusCounts.merge(order.getStatus(), 1L, Long::sum));

        statusCounts.forEach((status, count) -> 
                System.out.println(status + ": " + count));
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("c1", "Москва", 1500.0, "PAID"),
                new Order("c3", "Москва", 700.0, "PAID"),
                new Order("c1", "Москва", 300.0, "PAID"),
                new Order("c3", "SPb", 900.0, "PAID"),
                new Order("c3", "SPb", 1000.0, "REFUNDED"),
                new Order("c4", "Казань", 2000.0, "PAID"),
                new Order("c2", "Казань", 500.0, "PENDING")
        );
        analyze(orders);
    }


}