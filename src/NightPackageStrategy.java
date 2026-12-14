public class NightPackageStrategy implements BillingStrategy {
    private final double flatRate;

    public NightPackageStrategy(double flatRate) {
        this.flatRate = flatRate;
    }

    @Override
    public double calculateCost(int minutes, double hourlyRate) {
        return flatRate;
    }

    @Override
    public String getStrategyName() {
        return "Paket Malam Flat (Rp" + (long) flatRate + ")";
    }
}
