# Dumorii — Aplikasi Edukasi & Game Interaktif Hardware Komputer

**Dumorii** adalah aplikasi pembelajaran perangkat keras (*hardware*) komputer berbasis **Android (Kotlin & Jetpack Compose)** yang terhubung ke backend **Oracle APEX / ORDS**. Aplikasi ini menggabungkan materi pembelajaran terstruktur per bab dengan mini-game interaktif untuk menguji pemahaman pengguna secara bertahap.

---

## Fitur Utama

- **Autentikasi & Manajemen Akun**
  - Registrasi akun baru dengan inisialisasi otomatis 5 bab materi dan 5 level permainan.
  - Login menggunakan email atau Octobyte ID dengan hashing password **SHA-256**.
  - Edit profil (nama tampilan, email, foto profil) dan ubah password yang tersinkronisasi dengan server serta penyimpanan lokal (`SharedPreferences`).
- **Peta Level & Progres Permainan**
  - Sistem 5 level berurutan (`Locked`, `Current/Unlocked`, `Completed`) dengan sinkronisasi status antara cache lokal dan Oracle APEX.
  - Sistem nyawa (`3 lives`) dan pelacakan progres soal pada setiap sesi permainan.
- **4 Jenis Mini-Game Interaktif**
  - **Game 1 (`arrange`):** Menyusun jawaban/kata.
  - **Game 2 (`fill`):** Melengkapi kalimat rumpang terkait komponen hardware.
  - **Game 3 (`type`):** Mengetik jawaban secara langsung.
  - **Game 4 (`pick`):** Tebak gambar komponen perangkat keras komputer.
- **Materi Pembelajaran & Bookmark**
  - 5 bab materi (*Konsep Dasar* & *Konsep Lanjut*) yang dibagi menjadi sub-bagian interaktif (*dropdown sections*).
  - Fitur **Simpan / Bookmark** bab favorit serta penanda penyelesaian bab untuk membuka bab berikutnya.

---

## Teknologi & Arsitektur

- **Bahasa Pemrograman:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Arsitektur:** MVVM + Repository Pattern + Manual Dependency Injection (`AppContainer`)
- **Asynchronous & State:** Kotlin Coroutines (`viewModelScope`, `async`/`awaitAll`) & Compose State
- **Networking & Backend:** Retrofit + Oracle REST Data Services (ORDS) / Oracle APEX
- **Penyimpanan Lokal:** `SharedPreferences` & penyimpanan internal perangkat (`SessionManager`)

---

## Struktur Proyek

```text
com.kelompoklima.dumorii/
├── data/
│   └── remote/          # Konfigurasi ApiClient, ApiService, dan model JSON ORDS
├── di/                  # AppContainer untuk penyediaan dependensi
├── navigation/          # Pengaturan rute dan alur navigasi layar (AppNavigation)
├── repository/          # DumoriiRepository & NetworkDumoriiRepository
├── ui/
│   ├── auth/            # Login, Register, AuthViewModel, dan SessionManager
│   ├── components/      # Komponen UI bersama (Background, BottomNav)
│   ├── games/           # 4 layar mini-game (Game1–Game4) & GameAudioManager
│   ├── home/            # DumoriiViewModel, HomeScreen, MateriScreen, ProfilScreen
│   ├── materi/          # Detail bab (BabScreen) & daftar tersimpan (TersimpanScreen)
│   ├── profil/          # Header profil, kartu pengaturan, edit profil, kredit & lisensi
│   ├── splash/          # Layar pembuka (SplashScreen)
│   └── theme/           # Palet warna (Color) dan tipografi (Type)
└── MainActivity.kt      # Entry point utama aplikasi
