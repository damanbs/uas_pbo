public class HourlyBillingStrategy implements BillingStrategy {
    @Override
    public double calculateCost(int minutes, double hourlyRate) {
        return Math.round((minutes / 60.0) * hourlyRate);
    }

    @Override
    public String getStrategyName() {
        return "Tarif Reguler Per Jam";
    }
}
