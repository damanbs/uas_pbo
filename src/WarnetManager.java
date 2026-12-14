import java.util.ArrayList;
import java.util.List;

public class WarnetManager {
    private static WarnetManager instance;

    private final List<ComputerStation> stations = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<BillingSession> sessions = new ArrayList<>();
    private int sessionCounter = 1;
    private int invoiceCounter = 1;

    private WarnetManager() {}

    public static WarnetManager getInstance() {
        if (instance == null) {
            instance = new WarnetManager();
        }
        return instance;
    }

    public void addStation(ComputerStation station) {
        for (ComputerStation s : stations) {
            if (s.getStationCode().equalsIgnoreCase(station.getStationCode())) {
                throw new IllegalArgumentException("Kode PC " + station.getStationCode() + " sudah terdaftar.");
            }
        }
        stations.add(station);
    }

    public void addMember(Member member) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                throw new IllegalArgumentException("ID Member " + member.getMemberId() + " sudah terdaftar.");
            }
        }
        members.add(member);
    }

    public ComputerStation findStation(String code) {
        for (ComputerStation s : stations) {
            if (s.getStationCode().equalsIgnoreCase(code)) {
                return s;
            }
        }
        throw new IllegalArgumentException("PC " + code + " tidak ditemukan.");
    }

    public Member findMember(String memberId) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(memberId)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Member " + memberId + " tidak ditemukan.");
    }

    public BillingSession startSession(String memberId, String stationCode, BillingStrategy strategy) {
        Member member = findMember(memberId);
        ComputerStation station = findStation(stationCode);
        String id = String.valueOf(sessionCounter++);
        BillingSession session = new BillingSession(id, member, station, strategy);
        sessions.add(session);
        return session;
    }

    public void switchSessionStation(String sessionId, String newStationCode) {
        BillingSession session = findSession(sessionId);
        ComputerStation newStation = findStation(newStationCode);
        session.switchStation(newStation);
    }

    public Invoice checkoutSession(String sessionId, int minutes, String paymentMethod) {
        BillingSession session = findSession(sessionId);
        String invId = String.valueOf(invoiceCounter++);
        return session.finishSession(invId, minutes, paymentMethod);
    }

    public void reportIssue(String stationCode, String issue) {
        findStation(stationCode).reportIssue(issue);
    }

    public void repairStation(String stationCode) {
        findStation(stationCode).repair();
    }

    public List<ComputerStation> getAllStations() {
        return stations;
    }

    public List<Member> getAllMembers() {
        return members;
    }

    public List<BillingSession> getActiveSessions() {
        List<BillingSession> activeList = new ArrayList<>();
        for (BillingSession s : sessions) {
            if (s.isActive()) {
                activeList.add(s);
            }
        }
        return activeList;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (BillingSession s : sessions) {
            if (!s.isActive() && s.getInvoice() != null) {
                total += s.getInvoice().getTotalAmount();
            }
        }
        return total;
    }

    private BillingSession findSession(String sessionId) {
        for (BillingSession s : sessions) {
            if (s.getSessionId().equalsIgnoreCase(sessionId)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Sesi " + sessionId + " tidak ditemukan.");
    }
}
