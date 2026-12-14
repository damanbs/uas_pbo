public interface BillingStrategy {
    double calculateCost(int minutes, double hourlyRate);
    String getStrategyName();
}
