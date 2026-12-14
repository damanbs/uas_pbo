public class Invoice {
    private final String invoiceId;
    private final String sessionId;
    private final String memberName;
    private final String stationCode;
    private final String strategyName;
    private final int durationMinutes;
    private final double totalAmount;
    private final String paymentMethod;

    public Invoice(String invoiceId, String sessionId, String memberName,
                   String stationCode, String strategyName, int durationMinutes,
                   double totalAmount, String paymentMethod) {
        this.invoiceId = invoiceId;
        this.sessionId = sessionId;
        this.memberName = memberName;
        this.stationCode = stationCode;
        this.strategyName = strategyName;
        this.durationMinutes = durationMinutes;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void printReceipt() {
        System.out.println("==========================================");
        System.out.println("  SIBERIAN TIGER - GAMING WARNET MANAGER");
        System.out.println("==========================================");
        System.out.println("Invoice ID  : " + invoiceId);
        System.out.println("Session ID  : " + sessionId);
        System.out.println("Member      : " + memberName);
        System.out.println("Unit PC     : " + stationCode);
        System.out.println("Paket Tarif : " + strategyName);
        System.out.println("Durasi Main : " + durationMinutes + " menit");
        System.out.println("Metode Bayar: " + paymentMethod);
        System.out.println("------------------------------------------");
        System.out.println("TOTAL BAYAR : Rp" + (long) totalAmount);
        System.out.println("==========================================");
    }
}
