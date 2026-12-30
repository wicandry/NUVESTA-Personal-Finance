NUVESTA - tahap awal source code
================================

Persyaratan:
- JDK 21
- VS Code (opsional, bisa juga memakai terminal)

Cara menjalankan di Windows:
1. Ekstrak folder NUVESTA.
2. Buka folder NUVESTA di VS Code.
3. Buka Terminal pada folder proyek.
4. Kompilasi:
   javac -d out src\model\*.java src\repository\*.java src\service\*.java src\view\*.java src\app\Main.java
5. Jalankan:
   java -cp out app.Main

Catatan:
- Versi awal ini menyimpan transaksi di memori (ArrayList), jadi data akan hilang saat aplikasi ditutup.
- SQLite akan ditambahkan pada tahap berikutnya melalui implementasi TransactionRepository.
- Ada minimal 3 layar: Dashboard, Tambah Transaksi, dan Riwayat Transaksi.
- Kelas model/service/repository dipisahkan dari GUI agar logika bisnis tidak berada di event handler.
