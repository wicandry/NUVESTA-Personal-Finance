package model;

import java.time.LocalDate;

public class Expense extends Transaction {
    public Expense(String id, LocalDate date, String description, double amount, Category category) {
        super(id, date, description, amount, category);
    }

    @Override
    public double getBalanceEffect() { return -getAmount(); }

    @Override
    public String getType() { return "Pengeluaran"; }
}
