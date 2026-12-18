# GajianKu

GajianKu adalah aplikasi Android untuk membantu membagi pemasukan ke anggaran, memantau pengeluaran, menabung untuk target, dan mengelola Dana Darurat. Aplikasi mencatat perubahan secara lokal; aplikasi tidak mentransfer uang ke rekening.

## Alur Pemasukan

1. Pengguna memilih bank/e-wallet dan preset alokasi saat onboarding.
2. Notification Listener membaca notifikasi dari package bank yang didukung.
3. Kandidat pemasukan dengan nominal valid muncul sebagai PENDING di Profil → Inbox Pemasukan.
4. Pengguna memilih Gaji, Pemasukan lain, atau Abaikan sebelum saldo berubah.
5. Gaji ditambahkan ke alokasi bulan berjalan, defisit dibayar dari porsi Tabungan Wajib, dan tabungan dibagi menurut prioritas target. Pemasukan lain dibagi 50:50 antara Dana Darurat dan target.
6. Transaksi terbaru dan nominal yang belum tersalurkan terlihat pada riwayat inbox.

Pengguna perlu mengaktifkan izin Notification Access dari pengaturan Android untuk menerima kandidat otomatis. Fitur pencatatan lain tetap tersedia tanpa izin itu.

## Fitur yang Tersedia

- Onboarding, pilihan bank, dan preset alokasi.
- Inbox untuk meninjau, mengklasifikasikan, atau mengabaikan pemasukan.
- Deduplikasi notifikasi yang tersimpan di Room.
- Penggabungan beberapa pembayaran gaji dalam alokasi bulanan yang sama.
- Pembayaran defisit dari porsi Tabungan Wajib.
- Distribusi Tabungan Wajib dan pemasukan lain ke target menurut prioritas, dibatasi pada kebutuhan tiap target.
- Catatan pengeluaran, target tabungan, Dana Darurat, dan riwayat.
- Migrasi database v5 ke v6 untuk menambah data inbox tanpa menghapus data lama.

Package sumber notifikasi saat ini: BCA (com.bca), GoPay (com.gojek.gopay), BRI (id.co.bri.brimo), Mandiri (com.bankmandiri.mandiri), DANA (id.dana), serta shell Android untuk simulasi. Dukungan package belum menjamin seluruh format notifikasi bank dapat dikenali.

## Batasan Saat Ini

- Kandidat pemasukan harus diklasifikasikan manual; pengaturan payday dan klasifikasi otomatis berkeyakinan tinggi belum tersedia.
- Transaksi yang sudah diterapkan belum memiliki undo atau koreksi.
- Data belum dibangun sebagai ledger lengkap untuk rekonsiliasi dan ekspor.
- Parser dan alur belum diverifikasi dengan tes otomatis/perangkat untuk setiap bank.

Rincian alur ada di [NOTES.md](NOTES.md), dan pekerjaan berikutnya ada di [ROADMAP.md](ROADMAP.md).
