
package service;

import model.Category;
import java.util.List;

public class CategoryCatalog {

    private final List<Category> incomeCategories = List.of(
            new Category("Gaji"),
            new Category("Uang Saku"),
            new Category("Hadiah"),
            new Category("Lainnya")
    );

    private final List<Category> expenseCategories = List.of(
            new Category("Makanan"),
            new Category("Transportasi"),
            new Category("Pendidikan"),
            new Category("Hiburan"),
            new Category("Lainnya")
    );

    public List<Category> getCategories(String type) {
        if ("Pemasukan".equalsIgnoreCase(type)) {
            return incomeCategories;
        }

        if ("Pengeluaran".equalsIgnoreCase(type)) {
            return expenseCategories;
        }

        throw new IllegalArgumentException(
                "Jenis transaksi tidak valid."
        );
    }
}
