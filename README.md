# GajianKu

GajianKu adalah aplikasi Android untuk membantu membagi pemasukan ke anggaran, memantau pengeluaran, menabung untuk target, dan mengelola Dana Darurat. Aplikasi mencatat perubahan secara lokal; aplikasi tidak mentransfer uang ke rekening.

## Alur Pemasukan

1. Pengguna memilih bank/e-wallet dan preset alokasi saat onboarding.
2. Notification Listener membaca notifikasi dari package bank yang didukung.
3. Kandidat notifikasi dengan nominal valid atau pemasukan manual muncul sebagai PENDING di Profil → Inbox Pemasukan.
4. Pengguna memilih Gaji, Pemasukan lain, atau Abaikan sebelum saldo berubah.
5. Gaji ditambahkan ke alokasi bulan berjalan, defisit dibayar dari porsi Tabungan Wajib, dan tabungan dibagi menurut prioritas target. Pemasukan lain mengikuti rasio Dana Darurat yang dapat diatur di Pengaturan; sisanya dibagi ke target.
6. Transaksi terbaru dan nominal yang belum tersalurkan terlihat pada riwayat inbox.

Pengguna perlu mengaktifkan izin Notification Access dari pengaturan Android untuk menerima kandidat otomatis. Fitur pencatatan lain tetap tersedia tanpa izin itu.

## Fitur yang Tersedia

- Onboarding, pilihan bank, dan preset alokasi.
- Inbox untuk mencatat pemasukan manual, meninjau dan mengklasifikasikan pemasukan, mengisi nominal yang gagal dibaca, mengabaikan, atau membatalkan pemasukan yang sudah diterapkan jika saldo terkait belum berubah.
- Deduplikasi notifikasi yang tersimpan di Room.
- Penggabungan beberapa pembayaran gaji dalam alokasi bulanan yang sama.
- Pembayaran defisit dari porsi Tabungan Wajib.
- Distribusi Tabungan Wajib dan pemasukan lain ke target menurut prioritas, dibatasi pada kebutuhan tiap target.
- Catatan pengeluaran, target tabungan, Dana Darurat, dan riwayat.
- Pengaturan bank/e-wallet, tanggal gajian, preset aktif untuk alokasi bulan baru, dan rasio Dana Darurat untuk pemasukan lain; status Notification Access diperbarui saat kembali dari Android Settings.
- Statistik pengeluaran enam bulan dan kategori, dengan ekspor ke CSV/PDF melalui pemilih dokumen Android.
- Backup/pemulihan database manual dengan validasi versi, tabel, dan `quick_check` SQLite; pemulihan mengganti data lokal.
- Pengingat ringkasan harian sekitar pukul 20.00 yang menjadwalkan ulang sesudah perangkat menyala.
- Lima mode tema: Perangkat, Light, Dark, Persona 3 Reload, dan Pikachu.
- Migrasi Room v5→v14 untuk inbox, pengaturan payday/rasio, efek undo, alasan parser, ledger Tabungan Wajib, dan waktu proses pemasukan.

Package sumber notifikasi saat ini: BCA (com.bca), GoPay (com.gojek.gopay), BRI (id.co.bri.brimo), Mandiri (com.bankmandiri.mandiri), DANA (id.dana), serta shell Android untuk simulasi. Dukungan package belum menjamin seluruh format notifikasi bank dapat dikenali.

## Batasan Saat Ini

- Kandidat pemasukan harus diklasifikasikan manual; tanggal gajian tersimpan tetapi belum dipakai untuk klasifikasi otomatis.
- Undo hanya tersedia bagi pemasukan yang diterapkan pada versi 9+ dan ditolak jika saldo terkait berubah setelah penerapan.
- Deduplikasi memakai fingerprint notifikasi, belum ID transaksi asli bank. Parser perlu divalidasi dengan notifikasi bank nyata dan variasi merek perangkat.
- Belum ada penghapusan satu transaksi pemasukan secara manual atau peringatan pengeluaran melebihi alokasi kategori. Inbox lama dihapus saat aplikasi dibuka setelah 30 hari.
- Pengujian ekspor CSV/PDF, backup/pemulihan, dan pengiriman ringkasan sudah dilakukan pada satu perangkat; pengujian beberapa perangkat dan penggunaan transaksi nyata masih diperlukan.
- APK release belum ditandatangani/diuji untuk distribusi. Keystore, CI, GitHub Release, kebijakan privasi/Data safety, dan aset Play Store belum disiapkan; beberapa API Compose/Kotlin deprecated masih perlu dirapikan.

Rincian alur dan kesenjangan produk ada di [NOTES.md](NOTES.md); hasil uji serta rencana rilis ada di [ROADMAP.md](ROADMAP.md).
