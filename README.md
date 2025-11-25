# Unalzheimer - Permainan Asah Otak & Memori

**Unalzheimer** adalah aplikasi permainan Android yang dirancang untuk melatih daya ingat dan fokus melalui tantangan urutan angka, terinspirasi dari *Chimp Test*. Aplikasi ini hadir dengan desain modern, fitur lengkap, dan tingkat kesulitan yang progresif.

---

## Fitur Utama

### 🧠 Gameplay Inti yang Menantang
Hafalkan posisi angka berurutan (1, 2, 3, ...). Setelah angka '1' ditekan, semua angka lain tersembunyi. Tekan angka berikutnya berdasarkan ingatan Anda!

### 📈 Tingkat Kesulitan Progresif
- Mulai dari **Level 1** dengan 3 angka.  
- Setelah berhasil, level naik dan jumlah angka bertambah.  
- Maksimal grid **5×5 (25 angka)**.

### ❤️ Sistem Nyawa
- Tersedia **3 nyawa** di setiap permainan.  
- Salah menekan mengurangi nyawa dan mengulang level dengan posisi angka baru.  
- Jika nyawa habis → *Game Over* (kembali ke Level 1).

### ⏱️ Mode Waktu
- **OFF:** Tanpa batas waktu.  
- **3s / 5s / 10s:** Angka muncul sesuai durasi dan kemudian tersembunyi otomatis.

### 🏆 High Score
Aplikasi mencatat level tertinggi pengguna.

### ⚙️ Kustomisasi & Feedback
- **Dark / Light Mode**  
- Efek suara dan getar (on/off)  
- Animasi flip dan konfetti untuk selebrasi

## 📱 Demo Aplikasi

https://github.com/user-attachments/assets/4918cbb8-cdf6-4800-8bad-969a908fa645

---

## Teknologi yang Digunakan

* **Bahasa:** 100% [Kotlin](https://kotlinlang.org/)
* **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (UI deklaratif modern Android)
* **Architecture:** [MVVM (Model-View-ViewModel)](https://developer.android.com/topic/architecture) dengan prinsip Clean Architecture.
* **State Management:** `StateFlow` dan Compose `State`.
* **Local Storage:** [Jetpack DataStore (Preferences)](https://developer.android.com/topic/libraries/architecture/datastore) untuk menyimpan pengaturan pengguna (tema, suara, high score) dengan aman dan efisien.
* **Audio:** `SoundPool` untuk pemutaran efek suara game dengan latensi rendah.
* **Animation:**
    * Compose Animation API (`animateFloatAsState`) untuk animasi balik kartu 3D.
    * Library Pihak Ketiga: [Konfetti Compose](https://github.com/DanielMartinus/Konfetti) untuk efek selebrasi kemenangan.

---

## Struktur Proyek

```
com.achmadichzan.unalzheimer/
├── data/
│   ├── SoundManager.kt
│   ├── UserPreferencesRepository.kt
│   └── VibrationManager.kt
├── domain/
│   └── model/
│       ├── MemoryCard.kt
│       ├── TimerMode.kt
│       └── VibrationMode.kt
├── presentation/
│   ├── components/
│   │   └── FlippableCard.kt
│   ├── screen/
│   │   └── UnalzheimerGame.kt
│   ├── state/
│   │   ├── GameState.kt
│   │   └── GameUiState.kt
│   └── ui.theme/
├── GameViewModel.kt
└── MainActivity.kt
```

---

## Cara Instalasi (Pengguna)

1. Unduh `app-release.apk`.  
2. Aktifkan *Unknown Sources* jika diminta.  
3. Instal dan jalankan aplikasi.

---

## Cara Build (Developer)

1. Clone repository.  
2. Buka di **Android Studio**.  
3. Biarkan Gradle sinkron.  
4. Jalankan emulator/perangkat fisik.  
5. Tekan **Run (▶️)**.  
6. Untuk rilis: **Build > Generate Signed Bundle / APK…**

---

**Dikembangkan dengan ❤️ oleh Achmad Ichzan.**
