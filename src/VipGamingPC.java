public class VipGamingPC extends ComputerStation {
    private final double gearFee;
    private final String monitorSpec;

    public VipGamingPC(String stationCode, double baseHourlyRate, double gearFee, String monitorSpec) {
        super(stationCode, baseHourlyRate);
        this.gearFee = gearFee;
        this.monitorSpec = monitorSpec;
    }

    @Override
    public double calculateHourlyRate() {
        return baseHourlyRate + gearFee;
    }

    @Override
    public String getSpecs() {
        return "VIP Gaming PC (" + monitorSpec + ", +Rp" + (long) gearFee + " gear)";
    }
}
