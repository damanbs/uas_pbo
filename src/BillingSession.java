public class BillingSession {
    private final String sessionId;
    private final Member member;
    private ComputerStation station;
    private final BillingStrategy strategy;
    private boolean active;
    private Invoice invoice;

    public BillingSession(String sessionId, Member member, ComputerStation station, BillingStrategy strategy) {
        if (!station.getStatus().equals("AVAILABLE")) {
            throw new IllegalStateException("PC " + station.getStationCode() + " tidak tersedia!");
        }
        this.sessionId = sessionId;
        this.member = member;
        this.station = station;
        this.strategy = strategy;
        this.active = true;
        this.station.setStatus("IN_USE");
    }

    public void switchStation(ComputerStation newStation) {
        if (!newStation.getStatus().equals("AVAILABLE")) {
            throw new IllegalStateException("PC tujuan " + newStation.getStationCode() + " tidak tersedia!");
        }
        if (this.station.getStatus().equals("IN_USE")) {
            this.station.setStatus("AVAILABLE");
        }
        newStation.setStatus("IN_USE");
        this.station = newStation;
    }

    public Invoice finishSession(String invoiceId, int minutes, String paymentMethod) {
        if (!active) {
            throw new IllegalStateException("Sesi sudah berakhir.");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("Durasi bermain harus lebih dari 0 menit.");
        }
        String method = paymentMethod.trim().toUpperCase();
        if (!method.equals("BALANCE") && !method.equals("CASH") && !method.equals("QRIS")) {
            throw new IllegalArgumentException("Metode bayar harus BALANCE, CASH, atau QRIS.");
        }
        // Dynamic Dispatch 1 (tipe PC) & Dynamic Dispatch 2 (strategi tarif)
        double hourlyRate = station.calculateHourlyRate();
        double totalCost = strategy.calculateCost(minutes, hourlyRate);

        if (method.equals("BALANCE")) {
            member.deductBalance(totalCost);
        }

        this.active = false;
        if (this.station.getStatus().equals("IN_USE")) {
            this.station.setStatus("AVAILABLE");
        }

        this.invoice = new Invoice(
                invoiceId, sessionId, member.getName(),
                station.getStationCode(), strategy.getStrategyName(),
                minutes, totalCost, method);
        return this.invoice;
    }

    public String getSessionId() {
        return sessionId;
    }

    public ComputerStation getStation() {
        return station;
    }

    public boolean isActive() {
        return active;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    @Override
    public String toString() {
        return "[" + sessionId + "] Member: " + member.getName()
                + " | PC: " + station.getStationCode()
                + " | Paket: " + strategy.getStrategyName()
                + " | Status: " + (active ? "ACTIVE" : "COMPLETED");
    }
}
