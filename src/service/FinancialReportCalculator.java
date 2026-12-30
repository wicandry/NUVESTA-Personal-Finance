
package service;

import model.FinancialReport;
import model.Transaction;

import java.util.List;

public class FinancialReportCalculator {

    public FinancialReport calculate(
            List<Transaction> transactions,
            double initialBalance
    ) {
        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction transaction : transactions) {
            double effect = transaction.getBalanceEffect();

            if (effect > 0) {
                totalIncome += effect;
            } else {
                totalExpense += Math.abs(effect);
            }
        }

        double balance = initialBalance + totalIncome - totalExpense;

        return new FinancialReport(
                totalIncome,
                totalExpense,
                balance
        );
    }
}
