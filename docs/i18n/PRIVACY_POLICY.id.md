# Kebijakan Privasi — ClauseCraft (Indonesian)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  

## 1. Pemrosesan Berbasis Lokal
ClauseCraft dirancang untuk menganalisis kontrak, NDA, dan pernyataan kerja secara langsung di perangkat Anda menggunakan mesin aturan offline dan penyimpanan Room/DataStore lokal. Pemindaian inti, peta panas risiko 8-pilar, dan simulator tarif scope-creep memerlukan nol pembuatan akun dan nol konektivitas internet.

## 2. Fitur Cloud Opsional (Pro & Sinkronisasi)
- **Analisis Redline AI Multimodal:** Hanya saat Anda secara eksplisit memicu analisis AI Pro Gemini 2.5 Flash, kutipan kontrak, PDF, atau tangkapan layar yang dipilih dikirimkan secara aman melalui HTTPS ke Logika Firebase AI Google untuk pembuatan redline.
- **Masuk Google & Sinkronisasi Cloud Opsional:** Jika Anda memilih untuk masuk melalui Google Credential Manager, ClauseCraft melakukan otentikasi terhadap penyewa Identity Platform (`clausecraft-b1rp2`) dan menyimpan metadata kontrak yang disinkronkan secara ketat di bawah jalur pengguna privat Anda (`/users/{uid}/...`) di Cloud Firestore (`clausecraft`).
- **Google Play Billing:** Langganan dan pembukaan seumur hidup diproses oleh Google Play; Northfield Software LTD tidak pernah menerima atau menyimpan nomor kartu pembayaran.

## 3. Izin & Kontrol Data
ClauseCraft meminta nol izin runtime sensitif (tanpa kamera, kontak, atau izin penyimpanan luas). Impor dokumen dan gambar menggunakan Android Storage Access Framework (SAF) dan Photo Picker tanpa izin. Anda dapat menghapus kesepakatan yang disimpan di dalam Brankas atau meminta penghapusan data akun melalui [Portal Privasi Northfield](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft).
