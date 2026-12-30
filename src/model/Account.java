package model;

public class Account {
    private final String name;
    private double initialBalance;

    public Account(String name, double initialBalance) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama akun wajib diisi.");
        if (initialBalance < 0) throw new IllegalArgumentException("Saldo awal tidak boleh negatif.");
        this.name = name;
        this.initialBalance = initialBalance;
    }

    public String getName() { return name; }
    public double getInitialBalance() { return initialBalance; }

    public void setInitialBalance(double initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("Saldo awal tidak boleh negatif.");
        this.initialBalance = initialBalance;
    }
}
