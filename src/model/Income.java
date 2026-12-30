package model;

import java.time.LocalDate;

public class Income extends Transaction {
    public Income(String id, LocalDate date, String description, double amount, Category category) {
        super(id, date, description, amount, category);
    }

    @Override
    public double getBalanceEffect() { return getAmount(); }

    @Override
    public String getType() { return "Pemasukan"; }
}
