package model;

public class User {
    private final String name;
    private final Account account;

    public User(String name, Account account) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        if (account == null) throw new IllegalArgumentException("Akun wajib tersedia.");
        this.name = name;
        this.account = account;
    }

    public String getName() { return name; }
    public Account getAccount() { return account; }
}
