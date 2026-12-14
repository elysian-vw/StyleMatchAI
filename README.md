# StyleMatch AI — Klasifikasi Jenis Pakaian & Rekomendasi *Mix & Match* Outfit (CNN + Android)

Proyek Ujian Akhir Semester (UAS)  Mata Kuliah **Kecerdasan Buatan** (Prodi/Kelas: MI / 3).

## Identitas Kelompok

- **Judul:** StyleMatch AI: Rancang Bangun Aplikasi Android Klasifikasi Jenis Pakaian dan Rekomendasi *Mix & Match* Outfit Menggunakan Convolutional Neural Network (CNN)
- **Anggota:**
  1. `243107030100` — Noor Achmad Rozaq Ramdhani
  2. `243107030072` — Shofwan Ali Santosa
- **Dosen Pengampu:** Benni Agung Nugroho, S.Kom., M.Cs.

---

## 1. Latar Belakang & Inovasi

- **Permasalahan Nyata:** Banyak mahasiswa/pengguna sering kesulitan memadupadankan warna dan jenis pakaian yang ada di lemari agar serasi untuk acara tertentu (kuliah, *smart casual*, formal, maupun *outdoor*).
- **Inovasi & Pembeda:** Tidak berhenti pada klasifikasi objek pakaian semata, **StyleMatch AI** menggabungkan:
  1. **CNN MobileNetV2 (TFLite Lokal):** Mengenali 10 kategori pakaian langsung di perangkat Android (*offline-ready*, latensi rendah).
  2. **Deteksi Warna Dominan (K-Means Clustering):** Mengambil sampel 50% area tengah foto untuk meminimalkan gangguan latar belakang, lalu memetakan warna ke 10 palet warna fashion beserta kode HEX.
  3. **Mesin Rekomendasi *Mix & Match*:** Menyusun saran item pelengkap (atasan/bawahan/sepatu/luaran) dan 3 palet warna serasi sesuai teori harmoni warna serta acara pilihan pengguna.
- **Keterbatasan & Rencana Pengembangan:**
  - *Keterbatasan:* Akurasi deteksi jenis dan warna dapat menurun apabila dalam satu foto terdapat beberapa pakaian bertumpuk atau pencahayaan sangat redup/latar terlalu ramai.
  - *Rencana Pengembangan:* Penambahan segmentasi otomatis (*background removal*), pengenalan motif pakaian (polos/garis/kotak), serta fitur lemari digital pribadi untuk mencocokkan koleksi baju milik pengguna.

---

## 2. Dataset & Preprocessing

- **Sumber Dataset:** [Clothing Dataset (Small) — Alexey Grigorev](https://github.com/alexeygrigorev/clothing-dataset-small)
- **Karakteristik:** 3.381 citra nyata (non-studio) dalam 10 kelas (`dress`, `hat`, `longsleeve`, `outwear`, `pants`, `shirt`, `shoes`, `shorts`, `skirt`, `t-shirt`), terbagi menjadi:
  - **Training:** 2.668 citra (~78,9%)
  - **Validation:** 341 citra (~10,1%)
  - **Testing:** 372 citra (~11,0%)
- **Preprocessing & Augmentasi:**
  - *Resize* `224 × 224` dan normalisasi piksel ke `[-1, 1]` via lapisan `Rescaling(1./127.5, offset=-1.0)` di dalam model.
  - Augmentasi data latih (`RandomFlip("horizontal")`, `RandomRotation(0.12)`, `RandomZoom(0.15)`, `RandomContrast(0.15)`).
  - Penanganan *class imbalance* menggunakan `class_weight="balanced"`.

---

## 3. Arsitektur Model & Pelatihan

Notebook Google Colab [`colab/StyleMatch_CNN_Training.ipynb`](colab/StyleMatch_CNN_Training.ipynb) melatih dan membandingkan 2 arsitektur:

1. **Model A (Baseline):** Custom CNN 3 blok (`Conv2D + BatchNorm + MaxPooling2D`, 111.722 parameter) dari nol.
2. **Model B (Utama):** Transfer Learning **MobileNetV2** (pre-trained ImageNet, 2.423.242 parameter) dengan 2 tahap (*Feature Extraction* + *Fine-Tuning* lapisan atas). Dipilih untuk Android karena arsitektur *Depthwise Separable Convolution* dan *Inverted Residual Bottleneck* menghasilkan ukuran `.tflite` ringan (**9,11 MB**) dan inferensi cepat di ponsel.

### Hasil Evaluasi pada Test Set (372 Citra Baru)

| Model                                                 |  Test Accuracy  | Macro Precision |   Macro Recall   |  Macro F1-Score  |
| :---------------------------------------------------- | :--------------: | :--------------: | :--------------: | :--------------: |
| **Model A: Baseline Custom CNN**                |      18,82%      |      15,86%      |      17,00%      |      13,90%      |
| **Model B: MobileNetV2 (Transfer + Fine-Tune)** | **91,13%** | **88,80%** | **91,39%** | **89,84%** |

Dokumentasi grafik lengkap tersimpan di [`docs/hasil_evaluasi/`](docs/hasil_evaluasi/).

---

## 4. Cara Menjalankan Proyek

### A. Training Model di Google Colab

1. Buka [Google Colab](https://colab.research.google.com/) dan unggah file [`colab/StyleMatch_CNN_Training.ipynb`](colab/StyleMatch_CNN_Training.ipynb).
2. Aktifkan GPU: menu **Runtime > Change runtime type > T4 GPU**.
3. Jalankan semua sel (**Runtime > Run all**).
4. Setelah selesai, unduh `stylematch_outputs.zip` yang otomatis ditawarkan di sel terakhir (berisi `model_pakaian.tflite`, `labels.txt`, serta grafik evaluasi untuk slide presentasi).

### B. Build Aplikasi Android (Kotlin + TFLite)

1. Salin `model_pakaian.tflite` dan `labels.txt` dari hasil Colab ke folder:
   `android/app/src/main/assets/`
2. Buka folder `android/` menggunakan **Android Studio**.
3. Tunggu proses *Gradle Sync* selesai, lalu jalankan di HP Android / Emulator (**Run**) atau build APK melalui **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

---

## 5. Struktur Repository

```text
StyleMatch-AI/
├── colab/
│   └── StyleMatch_CNN_Training.ipynb   # Notebook training, evaluasi, & ekspor TFLite
├── android/                            # Proyek Android Studio (Kotlin + Compose + TFLite)
│   └── app/src/main/
│       ├── assets/                     # Tempat model_pakaian.tflite & labels.txt
│       └── java/com/stylematch/app/
│           ├── MainActivity.kt         # UI Compose, kamera/galeri, hasil prediksi
│           ├── ml/                     # ClothingClassifier (TFLite) & DominantColorDetector
│           ├── domain/                 # OutfitRecommender (Mix & Match engine)
│           └── util/                   # ImageUtils (koreksi rotasi EXIF & safe decode)
├── docs/
│   ├── Isian_Spreadsheet_Judul.txt     # Template data pendaftaran judul UAS
│   └── hasil_evaluasi/                 # Grafik evaluasi & laporan klasifikasi
└── README.md
```
