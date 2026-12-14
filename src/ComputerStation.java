public abstract class ComputerStation implements Maintainable {
    protected String stationCode;
    protected double baseHourlyRate;
    protected String status; // AVAILABLE, IN_USE, MAINTENANCE
    protected String issueNote;

    public ComputerStation(String stationCode, double baseHourlyRate) {
        this.stationCode = stationCode;
        this.baseHourlyRate = baseHourlyRate;
        this.status = "AVAILABLE";
        this.issueNote = "";
    }

    public String getStationCode() {
        return stationCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!status.equals("AVAILABLE") && !status.equals("IN_USE") && !status.equals("MAINTENANCE")) {
            throw new IllegalArgumentException("Status PC tidak valid: " + status);
        }
        this.status = status;
    }

    public String getIssueNote() {
        return issueNote;
    }

    @Override
    public void reportIssue(String issue) {
        this.issueNote = issue;
        this.status = "MAINTENANCE";
    }

    @Override
    public void repair() {
        this.issueNote = "";
        this.status = "AVAILABLE";
    }

    @Override
    public boolean isOperational() {
        return !status.equals("MAINTENANCE");
    }

    public abstract double calculateHourlyRate();

    public abstract String getSpecs();

    @Override
    public String toString() {
        return "[" + stationCode + "] " + getSpecs()
                + " | Rp" + (long) calculateHourlyRate() + "/jam"
                + " | Status: " + status
                + (issueNote.isEmpty() ? "" : " (Kendala: " + issueNote + ")");
    }
}
