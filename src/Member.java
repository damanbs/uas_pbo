public class Member {
    private final String memberId;
    private final String name;
    private double balance;

    public Member(String memberId, String name, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Saldo awal tidak boleh negatif.");
        }
        this.memberId = memberId;
        this.name = name;
        this.balance = initialBalance;
    }

    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Nominal top-up harus lebih dari 0.");
        }
        this.balance += amount;
    }

    public void deductBalance(double amount) {
        if (this.balance < amount) {
            throw new IllegalStateException("Saldo " + name + " tidak cukup!");
        }
        this.balance -= amount;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public String toString() {
        return "[" + memberId + "] " + name + " | Saldo: Rp" + (long) balance;
    }
}
