public class MemberDiscountStrategy implements BillingStrategy {
    private final double discountPercent;

    public MemberDiscountStrategy(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateCost(int minutes, double hourlyRate) {
        double baseCost = (minutes / 60.0) * hourlyRate;
        return Math.round(baseCost * (1.0 - discountPercent / 100.0));
    }

    @Override
    public String getStrategyName() {
        return "Diskon Member (" + (int) discountPercent + "%)";
    }
}
