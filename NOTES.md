# Catatan Produk dan Alur GajianKu

## Status Dokumen

Bagian Alur Saat Ini mencerminkan implementasi yang sudah ada. Alur Tujuan menjelaskan pekerjaan lanjutan; item yang belum ada ditandai sebagai rencana.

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

Setiap kandidat pemasukan memiliki dedupeKey unik dari sumber, key notifikasi Android, waktu notifikasi, dan teks notifikasi. Key disimpan pada Room agar notifikasi yang sama tidak masuk lagi setelah service dimulai ulang. Tabel IncomingNotification memakai ringkasan sintetis; konten mentah notifikasi tidak disimpan. Migrasi database 5→6 menambahkan dedupeKey dan nilai Tabungan Wajib yang belum tersalurkan; 6→7 menambahkan payday opsional; 7→8 menambahkan catatan efek pemasukan; 8→9 menambahkan penanda ketersediaan undo; 9→10 menambahkan rasio Dana Darurat untuk pemasukan lain; 10→11 menambahkan alasan parser. Migrasi menambah tabel/kolom tanpa menghapus data lama.

Listener tidak menjalankan polling berkala. Android memanggil service saat notifikasi diposting; package, isi, arah transaksi, nominal, dan bank profil diperiksa sebelum satu baris kandidat disimpan. Saat aplikasi dibuka, satu query database menghapus semua item inbox (PENDING, PROCESSED, dan IGNORED) yang lebih lama dari 30 hari. Pembersihan tidak memakai polling berkala. Layar tetap menampilkan maksimal 100 item terbaru.

## Alur Tujuan Berikutnya

### A. Persiapan Akun

1. Panduan izin Notification Access sudah tersedia di Pengaturan; pengguna tetap dapat memakai fitur lain tanpa izin.
2. Pengaturan bank, tanggal gajian, preset aktif, dan rasio pembagian pemasukan lain tersedia di Pengaturan.
3. Izinkan otomatisasi hanya untuk pola transaksi dengan keyakinan tinggi dan pilihan pengguna; transaksi lain tetap menunggu konfirmasi.

### B. Inbox dan Koreksi

1. Tampilkan sumber, nominal, waktu, serta status tiap kandidat dan beri alasan bila parser tidak dapat mengenali transaksi.
2. Undo pemasukan yang diterapkan pada versi 9+ tersedia dari riwayat inbox. Repository memvalidasi saldo hasil setelah penerapan sebelum membaliknya secara atomik; perubahan lanjutan pada akun terkait membuat undo ditolak. Transaksi lama tanpa catatan efek tidak dapat di-undo.
3. Pencatatan pemasukan manual tersedia ketika notifikasi tidak tersedia atau gagal dibaca.
4. Retensi inbox 30 hari dijalankan saat aplikasi dibuka; sediakan cara bagi pengguna untuk menghapus data transaksi secara manual.

### C. Anggaran dan Saldo

1. Tampilkan Home sebagai ringkasan bulan: pemasukan, alokasi kategori, pengeluaran, sisa Biaya Hidup, Tabungan Wajib belum tersalurkan, target, Dana Darurat, dan defisit.
2. Buat ledger yang dapat merekonsiliasi setiap saldo dari transaksi asal.
3. Beri peringatan pengeluaran yang melebihi alokasi kategori tanpa mengubah saldo secara diam-diam.
4. Saat target dibeli, validasi harga aktual; bila harga lebih tinggi, debit sumber dana yang dipilih dan catat sisa sebagai defisit. Pastikan aksi beli dapat di-undo dan tidak terduplikasi.
5. Pertahankan kebijakan multi-gaji saat preset berubah: alokasi bulanan memakai preset dari pembayaran pertama bulan tersebut.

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

- Semua pemasukan, termasuk input manual, perlu ditinjau sebelum saldo berubah; tanggal gajian belum dipakai untuk klasifikasi otomatis.
- Key deduplikasi berbasis key/time/text notifikasi; aplikasi belum memakai ID transaksi asli dari bank jika tersedia.
- Undo hanya tersedia untuk transaksi dengan snapshot efek dari versi 9+; transaksi lama tidak memiliki rincian yang aman untuk dibalik.
- Pengaturan bank, tanggal gajian, status Notification Access, preset aktif, dan rasio pemasukan lain dapat diubah di Pengaturan.
- Data Tabungan Wajib belum tersalurkan dicatat pada baris pemasukan, belum sebagai ledger saldo terpisah.
- Penanganan harga aktual target dan pembelian masih perlu audit agar debit, pengembalian sisa, dan defisit konsisten.
- Parser memakai pola umum, belum diuji otomatis terhadap variasi format notifikasi tiap bank.
- Riwayat inbox dibatasi 100 transaksi terbaru di layar; baris yang berumur lebih dari 30 hari dihapus saat aplikasi dibuka.

## Data Saat Ini

Room menyimpan profil, preset, kategori, target, alokasi dan item alokasi, defisit dan riwayatnya, notifikasi masuk/aplikasi, dana darurat dan riwayatnya, serta pengeluaran. Lihat AppDatabase.kt dan entity pada data/local/entity. Versi database saat ini 11.
