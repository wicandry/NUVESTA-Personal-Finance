package model;

public class Category {
    private final String name;

    public Category(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama kategori tidak boleh kosong.");
        this.name = name.trim();
    }

    public String getName() { return name; }

    @Override
    public String toString() { return name; }
}
