# Roadmap GajianKu

Status di bawah menggambarkan fitur yang sudah tampak di kode dan hasil verifikasi. Item yang direncanakan tetap belum selesai sampai diuji.

## Selesai pada Tahap Inbox Pemasukan

- [x] NotificationListener menyaring sumber yang dikenal dan pemasukan dengan nominal valid.
- [x] Pemasukan disimpan sebagai PENDING dan tidak mengubah saldo sebelum dipilih pengguna.
- [x] Inbox Profil menampilkan item tertunda dan riwayat 100 transaksi terbaru.
- [x] Pengguna dapat menerapkan item sebagai Gaji, Pemasukan lain, atau mengabaikannya.
- [x] Deduplikasi persisten memakai dedupeKey unik; teks asli notifikasi tidak disimpan.
- [x] Migrasi Room v5→v6 mempertahankan tabel lama dan menambahkan data inbox yang dibutuhkan.
- [x] Gaji tambahan dalam bulan berjalan dijumlahkan pada alokasi yang sama.
- [x] Defisit aktif dibayar dari porsi Tabungan Wajib sebelum distribusi target.
- [x] Pemasukan lain membagi 50:50 ke Dana Darurat dan Tabungan Wajib; distribusi memakai prioritas target dan tidak mengisi target melebihi kebutuhannya.
- [x] Penyimpanan status inbox, alokasi, dana darurat, defisit, dan saldo target berlangsung dalam transaksi Room.
- [x] :app:compileDebugKotlin berhasil dijalankan.
- [x] Pengaturan bank, tanggal gajian, serta status dan tautan Notification Access.
- [x] Pilihan bank onboarding dibatasi pada bank/e-wallet yang benar-benar memiliki package listener.

## Berikutnya: Kendali Pengguna

- [x] Tambahkan pengaturan preset aktif dan rasio pembagian pemasukan lain.
- [x] Tambahkan undo untuk transaksi pemasukan dengan pemeriksaan konflik saldo dan kembalikan transaksi ke status tinjauan.
- [x] Tambahkan input pemasukan manual yang masuk ke Inbox sebagai PENDING sebelum saldo berubah.
- [x] Simpan alasan nominal pemasukan yang tidak terbaca tanpa teks notifikasi mentah dan sediakan koreksi nominal dari Inbox.

## Berikutnya: Keuangan yang Dapat Direkonsiliasi

- [x] Pisahkan saldo Tabungan Wajib belum tersalurkan sebagai ledger, bukan hanya metadata pada transaksi inbox.
- [x] Audit pembelian target agar harga aktual, pengurangan tabungan, pengembalian sisa, dan defisit konsisten.
- [x] Pertahankan saldo saat target diurutkan; saat target non-selesai dihapus, pindahkan saldonya ke ledger tanpa menambah alokasi bulan berjalan.
- [x] Buat ringkasan Home untuk pemasukan, alokasi, pengeluaran, saldo target, Dana Darurat, dan defisit.
- [x] Tentukan retensi riwayat inbox serta penghapusan data.
- [x] Audit alokasi saat preset diubah dan saat pembayaran gaji datang pada akhir/awal bulan.

## Catatan Implementasi Terbaru (20 Desember 2026)

- Implementasi ledger Tabungan Wajib sudah ditambahkan: migrasi v11→v12 mengimpor saldo tertahan lama, transaksi pemasukan menambah ledger, dan undo menghapus catatan pemasukan terkait.
- Audit pembelian target sudah diimplementasikan dalam transaksi Room: sisa harga masuk kembali ke target aktif atau ledger, sedangkan kekurangan memakai ledger sebelum menambah defisit.
- Ledger diperluas pada migrasi v12→v13 agar saldo retur pembelian dapat dicatat tanpa relasi ke notifikasi pemasukan.
- :app:compileDebugKotlin dan :app:compileDebugAndroidTestKotlin berhasil setelah skema Room v14 dan alur ringkasan Home diperbarui.
- Ringkasan Home menampilkan pemasukan berdasarkan waktu penerapan, alokasi, pengeluaran, saldo target, ledger Tabungan Wajib, Dana Darurat, dan defisit; tampilan diperiksa pada perangkat tersambung.
- Tes instrumentasi preset lintas bulan, pemasukan berdasarkan waktu pemrosesan, migrasi legacy, dan regresi saldo target ditambahkan.
- Seluruh 25 tes instrumentasi lulus pada perangkat 3331105965003O3.
- Uji migrasi berurutan v5→v14 memakai fixture legacy dengan profil, preset, alokasi, dan notifikasi berhasil; salinan database produksi berisi data nyata belum tersedia untuk validasi.
- Audit menemukan backup Android otomatis aktif untuk data finansial; `android:allowBackup` dinonaktifkan sampai backup/pemulihan eksplisit dirancang.
- `:app:assembleRelease` berhasil dengan JBR Android Studio; build mengeluarkan peringatan API deprecated di beberapa layar Compose/Kotlin.

## Verifikasi dan Rilis

- [x] :app:compileDebugKotlin dan :app:compileDebugAndroidTestKotlin berhasil setelah perubahan ledger, pembelian, dan ringkasan Home.
- [x] Jalankan tes repository, agregat Home, preset lintas bulan, klasifikasi pemasukan, migrasi legacy, regresi saldo target, saldo investasi, preset kustom, dan perilaku Compose: seluruh 32 tes instrumentasi lulus pada perangkat 3331105965003O3.
- [x] Tes unit untuk parser umum, package bank, pembagian prioritas, serta batas kebutuhan target: 10 passed.
- [x] Tes format notifikasi khusus per bank dan klasifikasi pemasukan: 13 unit test lulus.
- [x] Tes repository/database mencakup deduplikasi, multi-gaji, rollback, undo pemasukan, rasio pemasukan lain, preset aktif, input manual, penolakan konflik, rekonsiliasi target, ringkasan waktu pemrosesan, migrasi v5→v14, dan regresi saldo target.
- [x] Uji tampilan Home dan tab Target pada perangkat tersambung.
- [x] Uji migrasi berurutan v5→v14 menggunakan fixture legacy berisi data profil, preset, alokasi, dan notifikasi.
- [x] Validasi migrasi terhadap database produksi v5: tidak berlaku, karena aplikasi belum memiliki data nyata pada versi tersebut dan tidak ada database lama yang perlu dipulihkan; migrasi v5→v14 sudah diuji dengan fixture sintetis berisi data representatif.
- [x] Build `:app:assembleRelease` berhasil dan tinjau privasi awal selesai; APK belum ditandatangani/siap publikasi.

## Retensi Inbox

- [x] Hapus transaksi inbox yang lebih lama dari 30 hari saat aplikasi dibuka, melalui satu query database tanpa polling.
- [x] Pembersihan mencakup item PENDING, PROCESSED, dan IGNORED; layar 100 item bukan kebijakan retensi.

## Fitur Lanjutan

- [x] Statistik tren bulanan enam bulan dan ringkasan per kategori.
- [x] Ekspor statistik ke CSV dan PDF melalui pemilih lokasi Android.
- [x] Backup database dan pemulihan lewat pemilih dokumen, dengan pemeriksaan file dan rollback saat pemulihan gagal.
- [x] Pengingat harian ringkasan keuangan dengan izin notifikasi dan penjadwalan ulang setelah perangkat menyala.
- [ ] Transfer otomatis hanya jika tersedia mekanisme resmi dan aman; belum diimplementasikan sesuai keputusan produk.

### Validasi End-to-End Fitur Lanjutan (26 Desember 2026)

- CSV dan PDF diekspor lewat Android DocumentsUI ke Download; CSV berisi header dan enam baris bulan (128 B), PDF berukuran 184 KB dengan signature `%PDF-1.4` pada perangkat `3331105965003O3`.
- Backup database berukuran 152 KB dibuat ke Download dengan header SQLite, dipilih kembali lewat alur Pulihkan, lolos validasi, dan aplikasi menampilkan pesan pemulihan berhasil setelah memuat ulang database.
- Pengingat diaktifkan, receiver diuji melalui tes instrumentasi dari konteks aplikasi, dan notifikasi ringkasan aktif terdeteksi: 1 passed. Pengingat kembali dinonaktifkan oleh cleanup tes.
- Validasi ini mencakup satu perangkat Vivo Android 12 / API 31 dan data profil sintetis. Penggunaan notifikasi bank nyata, mode hemat baterai OEM, serta pengujian perangkat lain tetap belum dilakukan.

## Penyegaran UI (20 Desember 2026)

- [x] Terapkan tema Material 3 terinspirasi Persona 3 Reload dengan palet biru, merah, cyan, tipografi tegas, dan panel bersudut.
- [x] Ubah Home menjadi "Keuangan", letakkan alokasi tepat di bawah gaji, dan tampilkan akses Inbox di baris gaji.
- [x] Perjelas Catatan dengan sisa biaya hidup, dana investasi tersedia setelah dikurangi pengeluaran, dan investasi terpakai.
- [x] Rapikan dialog tambah target dan pindahkan gesture tahan-untuk-seret ke seluruh kartu; ikon drag dihapus.
- [x] Seragamkan tombol kembali pada layar Inbox, Pengaturan, Tabungan Darurat, dan Riwayat Target.
- [x] Hubungkan pembuatan preset kustom dari Pengaturan; dua preset bawaan tetap tersedia dan total preset dibatasi lima.
- [x] Kompilasi ulang `:app:compileDebugKotlin` dan `:app:compileDebugAndroidTestKotlin` berhasil setelah perubahan UI.
- [x] 5 tes Compose menguji urutan Home, saldo investasi, dialog target, drag target dari kartu, dan editor preset.
- [x] Tes instrumentasi akhir: 32 passed, 0 failed; termasuk perhitungan sisa dana investasi dan penyimpanan preset kustom ke Room.
- [x] Tes unit akhir: 13 passed, 0 failed.
- [x] Pemeriksaan visual manual alur utama dan halaman turunan pada perangkat 3331105965003O3 selesai; detail layar dan tindak lanjut dialog tambah target dicatat pada bagian Pilihan Tema.

## Pilihan Tema

- [x] Tambahkan pilihan Perangkat, Light, Dark, Persona 3 Reload, dan Pikachu di Pengaturan.
- [x] Terapkan skema warna terpisah untuk tiap mode; Perangkat mengikuti terang/gelap sistem.
- [x] Simpan mode tema secara lokal dan pulihkan pilihan saat aplikasi dibuka.
- [x] Tes unit lokal: 13 passed; kompilasi `:app:compileDebugAndroidTestKotlin` berhasil.
- [x] Jalankan ulang `:app:connectedDebugAndroidTest` pada perangkat 3331105965003O3: 34 passed, 0 failed; mencakup tes pilihan/persistensi tema serta migrasi fixture v5→v14.
- [x] Pemeriksaan visual manual pada perangkat 3331105965003O3: onboarding, Home, Catatan, Target dan dialog tambah target, Profil, Inbox Pemasukan, Tabungan Darurat, Riwayat Target, Pengaturan, serta mode tema Perangkat/Light/Dark/Persona 3 Reload.
- [x] Profil sementara `Uji Visual` dengan preset Standar dipakai untuk pemeriksaan; mode tema dikembalikan ke Perangkat setelah pengecekan.
- [x] Rapikan label `Simpan target` agar tetap satu baris dan sejajar dengan tombol Batal.

### Pembaruan Palet Tema (21 Desember 2026)

- [x] Sesuaikan palet Persona 3 Reload dengan panduan terbaru: latar biru `#1269CC`, panel navy `#0A2F7A`, cyan `#51EEFC`, teks putih, indikator aktif merah `#E8142C`, pemasukan mint `#5EE6A8`, pengeluaran coral `#FF7A88`, dan peringatan `#FFD04D`.
- [x] Sesuaikan palet Pikachu: latar/track `#FAD61D`, panel `#FFF0A3`, teks hitam, teks sekunder cokelat `#811E09`, peringatan oranye `#E19720`, aksen merah `#F62D14`, teks pengeluaran `#A81F0A`, serta pemasukan `#17632F`.
- [x] Gunakan warna semantik khusus tema dan jaga kontras dengan teks gelap pada latar kuning; informasi status tidak hanya dibedakan melalui warna.
- [x] Pemeriksaan visual manual pada perangkat: Pikachu diperiksa di Pengaturan dan Home; Persona 3 Reload diperiksa di Pengaturan setelah pilihan awal dipulihkan.
- [x] Kompilasi `:app:compileDebugKotlin` serta `:app:compileDebugAndroidTestKotlin` berhasil setelah perubahan palet dan fitur lanjutan.

## Diagnostik Inbox DANA (31 Desember 2026)

- [x] Tambahkan Logcat privacy-safe dengan tag `BankNotificationService` untuk koneksi listener, klasifikasi keluar/tidak dikenal, mismatch bank yang dipilih, duplikasi, parse gagal, dan kegagalan penyimpanan.
- [x] Build `:app:assembleDebug` berhasil dan app diagnostik dipasang pada emulator `emulator-5554`.
- [ ] Reproduksi transaksi DANA pada HP fisik; perangkat yang tersedia melalui ADB saat catatan ini dibuat hanya emulator.

## Sisa Validasi Lapangan dan Rilis

- [ ] Jalankan aplikasi 1–2 minggu dengan transaksi nyata; catat notifikasi BCA, BRI, Mandiri, GoPay, atau DANA yang gagal dikenali.
- [ ] Uji listener dan reminder pada 2–3 perangkat, termasuk merek dengan pembatasan proses latar belakang.
- [ ] Perbaiki parser dari contoh notifikasi nyata setelah data sensitif dihapus dan formatnya dianalisis.
- [ ] Putuskan klasifikasi otomatis berbasis tanggal gajian, ID transaksi bank untuk deduplikasi, penghapusan transaksi manual, dan peringatan pengeluaran melewati alokasi.
- [ ] Rapikan peringatan API deprecated Compose/Kotlin.
- [ ] Siapkan signing config setelah keystore dibuat dan dicadangkan dengan aman; uji APK release di perangkat.
- [ ] Siapkan distribusi pertama, GitHub Release/CI, serta materi Play Store (kebijakan privasi, Data safety, ikon final, dan screenshot) bila jalur Play Store dipilih.
