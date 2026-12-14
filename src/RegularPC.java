public class RegularPC extends ComputerStation {
    private final String gpuSpec;

    public RegularPC(String stationCode, double baseHourlyRate, String gpuSpec) {
        super(stationCode, baseHourlyRate);
        this.gpuSpec = gpuSpec;
    }

    @Override
    public double calculateHourlyRate() {
        return baseHourlyRate;
    }

    @Override
    public String getSpecs() {
        return "Regular PC (" + gpuSpec + ")";
    }
}
