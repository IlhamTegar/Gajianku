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

## Berikutnya: Kendali Pengguna

- [ ] Tambahkan panduan izin Notification Access dan status aktif/nonaktif pada aplikasi.
- [ ] Buat Pengaturan untuk bank, tanggal gajian, preset aktif, dan pembagian pemasukan lain.
- [ ] Tambahkan koreksi dan undo untuk transaksi yang sudah diterapkan.
- [ ] Tambahkan input pemasukan manual bila notifikasi tidak terbaca.
- [ ] Tampilkan pesan kegagalan parser dan alasan status transaksi yang mudah dipahami.

## Berikutnya: Keuangan yang Dapat Direkonsiliasi

- [ ] Pisahkan saldo Tabungan Wajib belum tersalurkan sebagai ledger, bukan hanya metadata pada transaksi inbox.
- [ ] Audit pembelian target agar harga aktual, pengurangan tabungan, pengembalian sisa, dan defisit konsisten.
- [ ] Buat ringkasan Home untuk pemasukan, alokasi, pengeluaran, saldo target, Dana Darurat, dan defisit.
- [ ] Tentukan retensi riwayat inbox serta penghapusan data.
- [ ] Audit alokasi saat preset diubah dan saat pembayaran gaji datang pada akhir/awal bulan.

## Verifikasi dan Rilis

- [ ] Tambahkan unit test parser untuk format tiap bank dan klasifikasi pemasukan.
- [ ] Tambahkan tes repository/database untuk deduplikasi, multi-gaji, kegagalan, dan rollback.
- [ ] Jalankan tes otomatis dan uji pada perangkat/emulator.
- [ ] Uji migrasi dari database v5 yang berisi data nyata.
- [ ] Jalankan build release dan tinjau privasi sebelum publikasi.

## Fitur Lanjutan

- [ ] Statistik tren bulanan dan kategori.
- [ ] Ekspor CSV/PDF.
- [ ] Backup dan pemulihan data.
- [ ] Pengingat dan notifikasi ringkasan.
- [ ] Transfer otomatis hanya jika tersedia mekanisme resmi dan aman.
