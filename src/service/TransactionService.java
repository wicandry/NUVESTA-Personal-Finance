package service;

import model.Account;
import model.FinancialReport;
import model.Transaction;
import repository.InMemoryTransactionRepository;
import repository.TransactionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class TransactionService {

    private final TransactionRepository repository;
    private final Account account;

    private final TransactionFactory transactionFactory;
    private final CategoryCatalog categoryCatalog;
    private final FinancialReportCalculator reportCalculator;

    // Constructor default
    public TransactionService() {
        this(
                new InMemoryTransactionRepository(),
                new Account("Dompet Utama", 0)
        );
    }

    // Constructor injection
    public TransactionService(
            TransactionRepository repository,
            Account account
    ) {
        this.repository = repository;
        this.account = account;

        this.transactionFactory = new TransactionFactory();
        this.categoryCatalog = new CategoryCatalog();
        this.reportCalculator = new FinancialReportCalculator();
    }

    // Menambahkan transaksi
    public void addTransaction(
            String type,
            LocalDate date,
            String description,
            double amount,
            String categoryName
    ) {
        Transaction transaction = transactionFactory.createTransaction(
                type,
                UUID.randomUUID().toString(),
                date,
                description,
                amount,
                categoryName
        );

        double newBalance = getBalance()
                + transaction.getBalanceEffect();

        if (newBalance < 0) {
            throw new IllegalArgumentException(
                    "Saldo tidak mencukupi untuk melakukan transaksi."
            );
        }

        repository.add(transaction);
    }

    // Mengambil seluruh transaksi
    public List<Transaction> getTransactions() {
        return repository.findAll();
    }

    // Menghapus transaksi
    public void deleteTransaction(String id) {
        repository.deleteById(id);
    }


    // Mengedit transaksi
    public void editTransaction(
            String id,
            String type,
            LocalDate date,
            String description,
            double amount,
            String categoryName
    ) {
        Transaction oldTransaction = repository.findAll()
                .stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transaksi tidak ditemukan."
                ));

        Transaction updatedTransaction = transactionFactory.createTransaction(
                type,
                id,
                date,
                description,
                amount,
                categoryName
        );

        double newBalance = getBalance()
                - oldTransaction.getBalanceEffect()
                + updatedTransaction.getBalanceEffect();

        if (newBalance < 0) {
            throw new IllegalArgumentException(
                    "Saldo tidak mencukupi untuk mengubah transaksi."
            );
        }

        repository.update(updatedTransaction);
    }

    // Mengambil laporan keuangan
    public FinancialReport getReport() {
        return reportCalculator.calculate(
                repository.findAll(),
                account.getInitialBalance()
        );
    }

    // Mengambil saldo saat ini
    public double getBalance() {
        return getReport().getBalance();
    }

    // Mengambil kategori berdasarkan jenis transaksi
    public List<model.Category> getCategories(String type) {
        return categoryCatalog.getCategories(type);
    }
}
