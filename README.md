# Diet and Workout Tracker

Aplikasi web untuk melacak **diet**, **workout**, serta **lari dan jalan**, lengkap dengan target, pengingat,
dan laporan progres harian, mingguan, atau bulanan. Dibangun dengan Java 25, Spring Boot, Vaadin, JDBC, dan
PostgreSQL menggunakan Clean Architecture.

## Fitur

| Bagian | Isi |
|---|---|
| Workout | Target latihan per minggu, panduan latihan harian (misalnya jumping jacks 100x, push up 50x), tandai selesai, catat latihan lain |
| Lari dan jalan | Jarak, durasi, langkah, pace, dan kalori terbakar; ringkasan mingguan dan riwayat 30 hari |
| Diet | Foto makanan lalu dipindai menjadi item dan perkiraan kalori, sisa kalori hari ini, panduan clean eating terjadwal, aturan camilan, cheat day |
| Pengingat | Minum vitamin atau suplemen setelah sarapan, tampil di Beranda |
| Laporan | Beranda memuat laporan yang bisa dipilih harian, mingguan, atau bulanan |
| Akun | Daftar, masuk, keluar, profil dan foto, role ADMIN dan USER |

## Menjalankan

1. Buat database: `CREATE DATABASE pbo2026_diet_workout;`
2. Salin `.env.example` menjadi `.env`, lalu isi `DB_PASSWORD`, `ROOT_PASSWORD`, dan `APP_SECRET`.
3. Jalankan `.\mvnw.cmd spring-boot:run`, lalu buka `http://localhost:8080`.
4. Login admin memakai `ROOT_USERNAME` dan `ROOT_PASSWORD` dari `.env`, atau daftar akun baru.

## Pemindaian foto makanan

Fitur ini memanggil Claude API dan hanya aktif bila `ANTHROPIC_API_KEY` diisi di `.env`. Tanpa kunci itu,
pencatatan makanan manual tetap berfungsi. Hasil pindai adalah perkiraan dan bisa diedit sebelum disimpan.
Panggilan API berbayar sesuai pemakaian.

## Struktur

```
domain/      entity, panduan (workout, clean eating, camilan), kalkulator, port, exception
usecase/     HealthProfile, Workout, Activity, Diet, Reminder, Report, Auth, User
adapter/     presenter, repository (JDBC dan in-memory), storage, ai (pemindai), security
framework/   view Vaadin dan AuthSession
config/      AppConfig (composition root)
```

## Pengujian dan kualitas

- `.\mvnw.cmd -B clean verify -Pproduction` menjalankan test (H2 untuk JDBC) dan memeriksa cakupan Jacoco.
- SonarQube: properti cakupan sudah ada di `pom.xml`; tambahkan stage Sonar di `Jenkinsfile` saat server siap.
- Tema dan font: `src/main/resources/META-INF/resources/styles.css`. Ganti ilustrasi hero dengan berkasmu
  lewat `images/hero.svg` (atau ubah konstanta `HERO_IMAGE` di `LandingView`).
