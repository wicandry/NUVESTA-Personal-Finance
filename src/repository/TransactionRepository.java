package repository;

import java.util.List;
import model.Transaction;

public interface TransactionRepository {
    void add(Transaction transaction);
    List<Transaction> findAll();
    void deleteById(String id);
    void update(Transaction transaction);
}