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

- [ ] Pisahkan saldo Tabungan Wajib belum tersalurkan sebagai ledger, bukan hanya metadata pada transaksi inbox.
- [ ] Audit pembelian target agar harga aktual, pengurangan tabungan, pengembalian sisa, dan defisit konsisten.
- [ ] Buat ringkasan Home untuk pemasukan, alokasi, pengeluaran, saldo target, Dana Darurat, dan defisit.
- [ ] Tentukan retensi riwayat inbox serta penghapusan data.
- [ ] Audit alokasi saat preset diubah dan saat pembayaran gaji datang pada akhir/awal bulan.

## Verifikasi dan Rilis

- [x] Tes unit untuk parser umum, package bank, pembagian prioritas, serta batas kebutuhan target: 10 passed.
- [ ] Tambahkan unit test untuk format khusus setiap bank dan klasifikasi pemasukan.
- [x] Tes repository/database untuk deduplikasi, multi-gaji, kegagalan/rollback, undo gaji dan pemasukan lain, rasio pemasukan lain, preset aktif, input manual, serta penolakan konflik: 15 tes instrumentasi lulus.
- [ ] Uji alur UI manual pada perangkat/emulator setelah tes repository Room lulus.
- [ ] Uji migrasi berurutan dari database v5 ke v11 yang berisi data nyata.
- [ ] Jalankan build release dan tinjau privasi sebelum publikasi.

## Retensi Inbox

- [x] Hapus transaksi inbox yang lebih lama dari 30 hari saat aplikasi dibuka, melalui satu query database tanpa polling.
- [x] Pembersihan mencakup item PENDING, PROCESSED, dan IGNORED; layar 100 item bukan kebijakan retensi.

## Fitur Lanjutan

- [ ] Statistik tren bulanan dan kategori.
- [ ] Ekspor CSV/PDF.
- [ ] Backup dan pemulihan data.
- [ ] Pengingat dan notifikasi ringkasan.
- [ ] Transfer otomatis hanya jika tersedia mekanisme resmi dan aman.
