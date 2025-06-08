# Tugas Besar 2: O.W.C.A Logistics

Repositori ini berisi implementasi sistem manajemen logistik OWCA

O.W.C.A Logistics Management System adalah sebuah perangkat lunak desktop berbasis JavaFX yang dirancang untuk mendukung sistem manajemen logistik modern di lingkungan fiktif organisasi OWCA. Sistem ini dikembangkan sebagai solusi terhadap permasalahan distribusi peralatan dan barang-barang penting dalam operasi rahasia OWCA yang sebelumnya masih bersifat manual dan tidak efisien.

O.W.C.A Logistics Management System menawarkan fitur-fitur utama seperti manajemen pengiriman, pelacakan paket secara real-time, manajemen kurir dan parsel, serta dukungan sistem plugin untuk memperluas fungsionalitas seperti analitik, laporan PDF, dan simulasi pengiriman. Sistem ini dirancang dengan pendekatan Pemrograman Berorientasi Objek (OOP), Design Pattern, serta pemisahan tanggung jawab antar modul (SOLID principles) guna menjaga skalabilitas dan maintainability.

# Fitur Utama

- GUI interaktif
- Manajemen Pengiriman
- Tracking Pengiriman
- Manajemen Kurir
- Manajemen Parsel
- Ganti Akun
- Halaman Kurir
- Halaman Setting
- Plugin Analytics


## Prerequisites

- Java Development Kit (JDK) 8 or higher
- JavaFX SDK
- Apache Maven

## Tech Stack yang digunakan
- Java
- JavaFX
- CSS
- Maven

## Installation needed dan Compile (WSL/Linux)

1. Install Java Development Kit (JDK)
   jika belum memiliki download terlebih dahulu jika versi java tidak memenuhi
      ```bash
      sudo apt install openjdk-17-jdk
      ```
2. Install Apache maven
   ```bash
   sudo apt install maven
   ```
3. Jalankan program
   ```bash
   wsl
   cd app
   make all
   ```
   Ketika menjalankan make all atau make run maka akan otomatis menginstall JavaFX
   
## Common Problems

1. Rendering Issue untuk MacOS Apple Silicon (Development)

   Seharusnya ini tidak terjadi karena seharusnya menggunakan lingkungan Linux, tetapi jika kalian ada yang memakai MacOS untuk development (tidak disarankan), ini beberapa fix yang bisa dilakukan, download JavaFX SDK dengan `arch64`.

   **Cek arsitektur sistem:**

   ```bash
   <!-- Cek apakah sistem menggunakan ARM architecture (Apple Silicon) -->
   uname -m
   ```

   ```bash
   <!-- Download JavaFX SDK untuk Apple Silicon (M1/M2/M3) -->
   curl -L "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_osx-aarch64_bin-sdk.zip" -o javafx-sdk.zip

   <!-- Unzip file -->
   unzip javafx-sdk.zip

   <!-- Set path -->
   export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"

   <!-- Jalankan aplikasi dengan tambahan flag berikut -->
   java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -jar target/courier-app-1.0-SNAPSHOT.jar
   ```

Authors

```bash
- 13523134 / Sebastian Enrico Nathanael
- 13523139 / Jonathan Kenan Budianto
- 13523140 / Mahesa Fadhillah Andre
- 13523153 / Muhammad Farrel Wibowo
- 13523157 / Natalia Desiany Nursimin
```
