import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Predicate;
class hw1{

static class DiscountRule {
    private final String name;
    private final int priority;
    private final Predicate<Double> condition;
    private final DoubleUnaryOperator transform;

    public DiscountRule(String name, int priority, Predicate<Double> condition, DoubleUnaryOperator transform) {
        this.name = name;
        this.priority = priority;
        this.condition = condition;
        this.transform = transform;
    }

    public String getName() {return name;}

    public int getPriority() {return priority;}

    public boolean isApplicable(double amount) {return condition.test(amount);}

    public double tryApply(double amount) {
        if (condition.test(amount)) {
            return transform.applyAsDouble(amount);
        }
        return amount;
    }
}

    public static double applyRules(double amount, List<DiscountRule> rules) {
        List<DiscountRule> sortedRules = new ArrayList<>(rules);
        sortedRules.sort(Comparator.comparingInt(DiscountRule::getPriority));

        double currentAmount = amount;
        for (DiscountRule rule : sortedRules) {
            if (rule.isApplicable(currentAmount)) {
                double prev = currentAmount;
                double next = rule.tryApply(currentAmount);

                if (next < 0) {
                    System.out.printf("%-9s%s%n", "[REJECT]", rule.getName());
                    currentAmount = prev; 
                } else {
                    currentAmount = next;
                    System.out.printf("%-9s%-20s -> %.2f%n", "[OK]", rule.getName(), currentAmount);
                }
            }
        }
        
        System.out.printf("Итог: %.2f%n", currentAmount);
        return currentAmount;
    }

    public static void main(String[] args) {
        double orderAmount = 1200.0;
        List<DiscountRule> rules = List.of(
                new DiscountRule("Black Friday -15%", 1,
                        a -> a > 1000, a -> a * 0.85),
                new DiscountRule("Купон -50", 2,
                        a -> a > 500, a -> a - 50),
                new DiscountRule("Комиссия +5%", 3,
                        a -> true, a -> a * 1.05),
                new DiscountRule("Вагонные -2000", 4,
                        a -> true, a -> a - 2000)
        );  
        applyRules(orderAmount, rules);
    }

}