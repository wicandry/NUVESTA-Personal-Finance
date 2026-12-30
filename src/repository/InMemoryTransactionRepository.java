package repository;

import java.util.ArrayList;
import java.util.List;
import model.Transaction;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public void add(Transaction transaction) {
        transactions.add(transaction);
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    @Override
    public void deleteById(String id) {
        transactions.removeIf(transaction -> transaction.getId().equals(id));
    }

    @Override
    public void update(Transaction updatedTransaction) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId().equals(updatedTransaction.getId())) {
                transactions.set(i, updatedTransaction);
                return;
            }
        }

        throw new IllegalArgumentException("Transaksi tidak ditemukan.");
    }
}