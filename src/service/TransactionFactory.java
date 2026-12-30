
package service;

import model.Category;
import model.Income;
import model.Expense;
import model.Transaction;

import java.time.LocalDate;

public class TransactionFactory {

    public Transaction createTransaction(
            String type,
            String id,
            LocalDate date,
            String description,
            double amount,
            String categoryName
    ) {
        Category category = new Category(categoryName);

        if ("Pemasukan".equalsIgnoreCase(type)) {
            return new Income(id, date, description, amount, category);
        }

        if ("Pengeluaran".equalsIgnoreCase(type)) {
            return new Expense(id, date, description, amount, category);
        }

        throw new IllegalArgumentException(
                "Jenis transaksi tidak valid."
        );
    }
}
