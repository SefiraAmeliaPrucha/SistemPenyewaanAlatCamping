# Sistem Penyewaan Alat Camping (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola alat camping (`Tenda`, `Kompor`, `Carrier`, `Matras`), data pelanggan, dan transaksi penyewaan.

Proyek ini menerapkan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data berbasis **File I/O** (Object Serialization `.dat` dan riwayat teks `.txt`).

## Fitur

- Login petugas dengan validasi input dan batas 3 kali percobaan gagal
- CRUD alat camping: tambah (form lengkap), cari/filter (live search), ubah stok, dan hapus
- Data pelanggan dengan validasi regex (ID, nama, email, telepon)
- Transaksi sewa: tanggal, durasi, total biaya, serta aturan stok dan status nonaktif
- Riwayat aktivitas (`riwayat_rental.txt`) dan penyimpanan data (`data_rental.dat`)

## Arsitektur Paket (MVC)

| Paket / Folder | Peran | Isi |
|---|---|---|
| `com.mycompany.sistempenyewaanalatcamping` | Bootstrapper | `Launcher`, `SistemPenyewaanAlatCamping` (memuat FXML, Dependency Injection, shortcut Ctrl+S) |
| `...model` | **Model** (100% bebas `javafx.*`) | `AlatCamping`, `Tenda`, `Kompor`, `Carrier`, `Matras`, `Pelanggan`, `Gudang`, `TransaksiPenyewaan`, `RentalAlatCamping` (aturan bisnis + File I/O), interface, dan exception |
| `...view` | Utilitas tampilan | `DialogHelper` (Alert, TextInputDialog, ChoiceDialog) |
| `...controller` | **Controller** | `LoginController`, `DashboardController` |
| `src/main/resources/fxml` | **View** (deklaratif) | `LoginView.fxml`, `DashboardView.fxml` |
| `src/test/java/.../test` | Pengujian | `ModelTest` |

**Alur:** `View (FXML)` → event → `Controller` → validasi format dan panggil `Model` → hasil/exception → `Controller` memperbarui `View` dan menampilkan Alert.

## Prasyarat

- JDK 26 (sesuai `maven.compiler.release` pada `pom.xml`)
- JavaFX 21.0.5 (`javafx-controls`, `javafx-fxml`) yang dikelola Maven
- Apache Maven atau IDE (NetBeans / IntelliJ IDEA / VS Code)

## Menjalankan Aplikasi

```
mvn clean javafx:run
```

Atau jalankan class `Launcher` langsung dari IDE.

**Login petugas:** `admin` / `admin123`

**Shortcut:**

| Tombol | Fungsi |
|---|---|
| `Ctrl+S` | Simpan data |
| `Esc` | Reset form |
| `Enter` | Simpan / Masuk |

> **Catatan:** Jika sebelumnya ada berkas `data_rental.dat` dari versi lama, hapus terlebih dahulu. Nama package class berubah sehingga berkas lama tidak dapat dibaca.

## Menjalankan Pengujian Model (tanpa GUI)

```
mvn clean test-compile
java -ea -cp target/classes:target/test-classes com.mycompany.sistempenyewaanalatcamping.test.ModelTest
```

- **Windows:** ganti `:` dengan `;` pada classpath.
- Opsi `-ea` wajib agar `assert` aktif.
- Seluruh test case harus berstatus `[PASS]`.
- **NetBeans:** Project Properties > Run > VM Options: `-ea`, lalu Run File pada `ModelTest.java`.

## Repository

https://github.com/SefiraAmeliaPrucha/SistemPenyewaanAlatCamping.git