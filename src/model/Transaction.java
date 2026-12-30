package model;

import java.time.LocalDate;

public abstract class Transaction {
    private final String id;
    private final LocalDate date;
    private final String description;
    private final double amount;
    private final Category category;

    protected Transaction(String id, LocalDate date, String description,
                          double amount, Category category) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID transaksi wajib diisi.");
        if (date == null) throw new IllegalArgumentException("Tanggal wajib diisi.");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Keterangan wajib diisi.");
        if (amount <= 0) throw new IllegalArgumentException("Nominal harus lebih dari 0.");
        if (category == null) throw new IllegalArgumentException("Kategori wajib dipilih.");

        this.id = id;
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.category = category;
    }

    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public Category getCategory() { return category; }

    public abstract double getBalanceEffect();
    public abstract String getType();
}
