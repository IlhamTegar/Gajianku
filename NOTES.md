# Catatan Produk dan Alur GajianKu

## Status Dokumen

Bagian Alur Saat Ini mencerminkan implementasi yang sudah ada. Pekerjaan Produk Berikutnya mencatat kesenjangan dan validasi lapangan yang belum selesai.

## Tujuan Produk

Gajianku membantu pengguna membagi pemasukan, menjaga anggaran bulanan, menabung untuk target, dan mencatat Dana Darurat. Aplikasi mencatat alokasi secara lokal dan tidak mentransfer uang ke bank.

## Alur Saat Ini

1. Pengguna mengisi nama dan memilih bank/e-wallet pada onboarding, lalu memilih preset alokasi.
2. NotificationListenerService membaca notifikasi dari package yang didukung: BCA, GoPay, BRI, Mandiri, DANA, dan package shell untuk simulasi.
3. Notifikasi dari bank profil yang terdeteksi sebagai pemasukan dan memiliki nominal valid disimpan sebagai item PENDING. Jika nominal gagal dibaca, Inbox menyimpan status PARSE_FAILED dan alasan generik tanpa teks notifikasi mentah; pengguna dapat mengisi nominal untuk mengembalikannya ke tinjauan.
4. Pengguna membuka Profil → Inbox Pemasukan lalu memilih Gaji, Pemasukan lain, atau Abaikan. Jika notifikasi tidak terbaca, pengguna dapat mencatat nominal manual; item tetap berstatus PENDING sampai diklasifikasikan. Tidak ada klasifikasi gaji otomatis berdasarkan tanggal gajian.
5. Gaji yang disetujui dibagi dengan preset yang tercatat pada alokasi bulanan. Pembayaran gaji tambahan pada bulan yang sama dijumlahkan ke alokasi tersebut. Defisit aktif dipotong dari porsi Tabungan Wajib, Dana Darurat diperbarui, lalu sisa Tabungan Wajib dibagikan melalui SavingsDistributor.
6. Pemasukan lain yang disetujui dibagi menurut rasio Dana Darurat yang diatur pengguna (0–100%) dan sisanya ke Tabungan Wajib; bagian Tabungan Wajib memakai SavingsDistributor. Sisa yang belum dapat masuk ke target dicatat pada item inbox. Pembagian target dibatasi pada kebutuhan masing-masing target, dan sisa pembulatan tidak membuat saldo melewati target.
7. Status proses, jenis pemasukan, dan transaksi terbaru terlihat pada bagian Riwayat Inbox. Kegagalan pemrosesan tidak mengubah saldo dan transaksi tetap menunggu tinjauan. Transaksi yang diterapkan pada versi yang mendukung snapshot dapat dibatalkan dari riwayat; saldo terkait harus belum berubah sejak transaksi diterapkan, atau pembatalan ditolak.
8. Pengguna dapat membuka Pengaturan untuk mengganti bank/e-wallet, memilih tanggal gajian, dan melihat status Notification Access. Status izin diperbarui saat pengguna kembali dari pengaturan Android.
9. Pengguna juga dapat mencatat/menghapus pengeluaran, melihat sisa Biaya Hidup dan total Investasi, mengelola target, menandai target dibeli, serta memakai Dana Darurat.

### Deduplikasi dan Penyimpanan

Setiap kandidat pemasukan memiliki dedupeKey unik dari sumber, key notifikasi Android, waktu notifikasi, dan teks notifikasi. Key disimpan pada Room agar kandidat yang sama tidak masuk lagi setelah service dimulai ulang. Sistem belum memakai ID transaksi asli dari bank jika tersedia. Tabel IncomingNotification menyimpan ringkasan sintetis; konten mentah notifikasi tidak disimpan.

Versi Room saat ini 14. Migrasi berurutan v5→v14 menambah key dan nominal belum tersalurkan (v6), payday (v7), efek undo (v8), penanda undo (v9), rasio pemasukan lain (v10), alasan parser (v11), ledger Tabungan Wajib (v12), ledger yang mendukung retur tanpa notifikasi (v13), dan waktu proses pemasukan (v14). Uji instrumentasi memakai fixture legacy sintetis; belum ada database produksi v5 berisi data nyata untuk dipulihkan.

Listener tidak menjalankan polling berkala. Android memanggil service saat notifikasi diposting; package, isi, arah transaksi, nominal, dan bank profil diperiksa sebelum satu kandidat disimpan. Untuk package bank yang didukung, Logcat memakai tag `BankNotificationService` untuk mencatat koneksi listener, alasan klasifikasi/penolakan, mismatch bank profil, duplikat, parse gagal, atau gagal simpan. Log diagnostik tidak mencatat nominal maupun teks notifikasi mentah. Parser dan listener masih perlu dipantau dengan notifikasi bank nyata, karena format bisa berubah antar versi aplikasi dan perangkat. Saat aplikasi dibuka, satu query menghapus item inbox (PENDING, PROCESSED, dan IGNORED) yang lebih lama dari 30 hari. Layar menampilkan maksimal 100 item terbaru.

## Pekerjaan Produk Berikutnya

### Inbox dan Koreksi

1. Tanggal gajian saat ini hanya menjadi referensi; klasifikasi otomatis berdasarkan tanggal belum diterapkan. Pengguna tetap memilih transaksi sebagai Gaji atau Pemasukan lain.
2. Deduplikasi menggunakan key notifikasi, waktu, sumber, dan teks untuk membentuk fingerprint; ID transaksi asli bank belum dipakai.
3. Pengguna bisa menghapus inbox lama otomatis setelah 30 hari, tetapi belum memiliki kontrol hapus transaksi satu per satu sesuai kebutuhan pada bagian B4.
4. Parser bank perlu divalidasi dengan notifikasi nyata dari BCA, BRI, Mandiri, GoPay, dan DANA; variasi format antar versi aplikasi dan merek perangkat belum tercakup oleh fixture buatan.

### Anggaran dan Saldo

1. Ledger Tabungan Wajib dan alur beli target sudah diterapkan pada Room v14 dengan perubahan saldo dalam transaksi database.
2. Peringatan saat pengeluaran melewati alokasi kategori belum tampak di UI dan masih perlu dirancang.
3. Perlu validasi lapangan alur target, undo, alokasi lintas bulan, dan saldo terhadap kebiasaan penggunaan nyata.

### Validasi, Perangkat, dan Rilis

1. Uji ekspor CSV/PDF, backup/pemulihan, dan pengiriman pengingat dilakukan pada satu perangkat; hasil dan batasnya dicatat di ROADMAP.md. Uji model perangkat lain dan kondisi penghemat baterai belum dilakukan.
2. Pemakaian dengan transaksi bank nyata selama 1–2 minggu masih perlu dilakukan pengguna; temuan notifikasi gagal diparse harus dicatat untuk memperbaiki parser.
3. Build release pernah berhasil, tetapi signing config, keystore yang dicadangkan, dan uji APK release pada perangkat belum disiapkan.
4. Distribusi belum dimulai: belum ada GitHub Release/CI, dan persiapan Play Store (kebijakan privasi, Data safety, aset ikon final, screenshot) belum selesai.
5. Peringatan API deprecated Compose/Kotlin masih perlu dibereskan sebelum rilis.

## Invarian dan Kriteria Penerimaan

- Satu key notifikasi hanya menghasilkan satu item inbox.
- Pemasukan yang belum dikonfirmasi tidak mengubah saldo.
- Pengguna hanya bisa menerapkan item berstatus PENDING; item diproses tidak dapat diterapkan ulang.
- Setiap persetujuan pemasukan dan perubahan saldo terkait disimpan sebagai satu transaksi Room.
- Beberapa pembayaran gaji pada bulan sama menambah total gaji dan nominal item kategori, bukan ditolak atau diproses ganda.
- Pembayaran defisit tidak melebihi saldo defisit dan mengurangi porsi Tabungan Wajib sebelum distribusi ke target.
- Tabungan Wajib yang tidak terserap target ditampilkan sebagai belum tersalurkan dan tidak dipindahkan diam-diam ke Dana Darurat.
- Pengguna dapat memakai aplikasi tanpa Notification Access.

## Kesenjangan yang Masih Ada

- Klasifikasi gaji otomatis berdasarkan tanggal gajian belum dipakai; semua kandidat perlu pilihan pengguna.
- Fingerprint deduplikasi belum menggunakan ID transaksi bank.
- Belum ada cara menghapus satu transaksi pemasukan secara manual; pembersihan inbox otomatis berlaku setelah 30 hari.
- Belum ada peringatan ketika pengeluaran melampaui alokasi kategori.
- Notifikasi nyata tiap bank dan ketahanan NotificationListenerService pada merek/perangkat dengan pembatasan latar belakang belum tervalidasi.
- Pengujian lapangan masih terbatas pada satu perangkat dan data sintetis; pemakaian transaksi nyata 1–2 minggu serta perangkat tambahan masih diperlukan.
- Signing APK release, pengujian APK release, distribusi, CI, kebijakan privasi, Data safety, ikon final, dan screenshot store belum dikerjakan.
- Masih ada peringatan API deprecated pada beberapa layar Compose/Kotlin.

## Data Saat Ini

Room v14 menyimpan profil, preset, kategori, target, alokasi dan item alokasi, defisit dan riwayat, notifikasi masuk/aplikasi, efek undo pemasukan, ledger Tabungan Wajib, dana darurat dan riwayatnya, serta pengeluaran. Backup/pemulihan manual tersedia lewat pemilih dokumen dan validasi integritas SQLite. Lihat `AppDatabase.kt` dan entity pada `data/local/entity`.
