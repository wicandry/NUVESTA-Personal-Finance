package model;

public class FinancialReport {
    private final double totalIncome;
    private final double totalExpense;
    private final double balance;

    public FinancialReport(double totalIncome, double totalExpense, double balance) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
    }

    public double getTotalIncome() { return totalIncome; }
    public double getTotalExpense() { return totalExpense; }
    public double getBalance() { return balance; }
}
