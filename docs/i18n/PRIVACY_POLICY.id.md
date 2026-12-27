# Kebijakan Privasi — CrackGauge (`com.northfield.crackgauge`)

**Tanggal Berlaku:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, UK  
**Kontak:** `maanindersinghsidhu@gmail.com`

## 1. Arsitektur Offline-First
CrackGauge bekerja 100% secara luring (*offline*) untuk perbandingan lebar retakan, klasifikasi vektor geser, triase struktural, pencatatan cacat per ruangan, serta ekspor CSV/teks. Tidak diperlukan akun atau login untuk menggunakan alat inspeksi inti.

## 2. Kamera & Penyimpanan Foto Lokal
Izin `CAMERA` opsional menjalankan lapisan bidikan makro terkunci lampu kilat dan memungkinkan Anda melampirkan plat foto cacat ke catatan inspeksi ruangan lokal Anda. Foto disimpan dalam penyimpanan privat aplikasi (`files/photos/`) dan tidak pernah diunggah secara otomatis.

## 3. Fitur Pro Opsional (Triase AI, Penagihan & Sinkronisasi Cloud)
- **Google Play Billing:** Langganan dan pembukaan kunci seumur hidup diproses secara langsung oleh Google Play Billing (`billing-ktx`). CrackGauge tidak mengumpulkan atau menyimpan detail kartu pembayaran.
- **Triase AI Gemini 2.5 Flash (Pro, Opsional):** Saat Anda secara eksplisit mengetuk **AI Photo Triage** saat online, plat foto retak yang dipilih dan pengukuran geometri terkalibrasi dikirim melalui Firebase AI Logic untuk menghasilkan panduan triase terstruktur.
- **Sinkronisasi Cloud Multi-Perangkat (Pro, Opsional):** Jika Anda secara opsional masuk dengan Google melalui Credential Manager, catatan properti, cacat, preferensi, dan riwayat triase AI Anda akan disinkronkan ke jalur Cloud Firestore pribadi yang terkunci penyewa (`/users/{uid}/...` dalam database `crack-gauge` di bawah proyek `fleet-02-maani`). Anda dapat keluar (sign out) kapan saja.

## 4. Retensi & Penghapusan Data
Semua catatan inspeksi lokal dapat dihapus di dalam aplikasi atau dengan menghapus instalasi CrackGauge. Untuk meminta penghapusan catatan sinkronisasi Cloud Firestore opsional, kirim email ke `maanindersinghsidhu@gmail.com`.

## 5. Penafian Informatif
CrackGauge menyediakan triase visual informatif yang selaras dengan pedoman ASHI/ACI 224R dan bukan pengganti inspeksi struktural oleh Insinyur Profesional (PE) berlisensi.
