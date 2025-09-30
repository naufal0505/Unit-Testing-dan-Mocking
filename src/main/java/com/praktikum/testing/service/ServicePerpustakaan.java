package com.praktikum.testing.service;

import com.praktikum.testing.model.Buku;
import com.praktikum.testing.model.Anggota;
import com.praktikum.testing.repository.RepositoriBuku;
import com.praktikum.testing.util.ValidationUtils;
import java.util.Optional;
import java.util.List;

public class ServicePerpustakaan {

    private final RepositoriBuku repositoriBuku;
    private final KalkulatorDenda kalkulatorDenda;

    public ServicePerpustakaan(RepositoriBuku repositoriBuku, KalkulatorDenda kalkulatorDenda) {
        this.repositoriBuku = repositoriBuku;
        this.kalkulatorDenda = kalkulatorDenda;
    }

    public boolean tambahBuku(Buku buku) {
        if (!ValidationUtils.isValidBuku(buku)) {
            return false;
        }
        // Cek apakah buku dengan ISBN yang sama sudah ada
        Optional<Buku> bukuExisting = repositoriBuku.cariByIsbn(buku.getIsbn());
        if (bukuExisting.isPresent()) {
            return false; // Buku sudah ada
        }
        return repositoriBuku.simpan(buku);
    }

    public boolean hapusBuku(String isbn) {
        if (!ValidationUtils.isValidISBN(isbn)) {
            return false;
        }
        Optional<Buku> buku = repositoriBuku.cariByIsbn(isbn);
        if (!buku.isPresent()) {
            return false; // Buku tidak ditemukan
        }
        // Cek apakah ada salinan yang sedang dipinjam
        if (buku.get().getJumlahTersedia() < buku.get().getJumlahTotal()) {
            return false; // Tidak bisa hapus karena ada yang dipinjam
        }
        return repositoriBuku.hapus(isbn);
    }

    public Optional<Buku> cariBukuByIsbn(String isbn) {
        if (!ValidationUtils.isValidISBN(isbn)) {
            return Optional.empty();
        }
        return repositoriBuku.cariByIsbn(isbn);
    }

    public List<Buku> cariBukuByJudul(String judul) {
        return repositoriBuku.cariByJudul(judul);
    }

    public List<Buku> cariBukuByPengarang(String pengarang) {
        return repositoriBuku.cariByPengarang(pengarang);
    }

    public boolean cekKetersediaan(String isbn) {
        Optional<Buku> buku = repositoriBuku.cariByIsbn(isbn);
        return buku.isPresent() && buku.get().isTersedia();
    }

    public int getJumlahTersedia(String isbn) {
        Optional<Buku> buku = repositoriBuku.cariByIsbn(isbn);
        return buku.map(Buku::getJumlahTersedia).orElse(0);
    }

    public boolean pinjamBuku(String isbn, Anggota anggota) {
        // 1. Validasi data anggota
        if (!ValidationUtils.isValidAnggota(anggota) || !anggota.isAktif()) {
            return false;
        }

        // 2. Cek batas pinjam anggota DULU
        if (!anggota.bolehPinjamLagi()) {
            return false;
        }

        // 3. BARU cek ketersediaan buku ke repository
        Optional<Buku> bukuOpt = repositoriBuku.cariByIsbn(isbn);
        if (!bukuOpt.isPresent() || !bukuOpt.get().isTersedia()) {
            return false;
        }

        // 4. Lanjutkan proses jika semua validasi lolos
        Buku buku = bukuOpt.get();
        boolean updateBerhasil = repositoriBuku.updateJumlahTersedia(isbn, buku.getJumlahTersedia() - 1);
        if (updateBerhasil) {
            anggota.tambahBukuDipinjam(isbn);
            return true;
        }
        return false;
    }

    public boolean kembalikanBuku(String isbn, Anggota anggota) {
        // Validasi
        if (!ValidationUtils.isValidISBN(isbn) || anggota == null) {
            return false;
        }
        // Cek apakah anggota meminjam buku ini
        if (!anggota.getIdBukuDipinjam().contains(isbn)) {
            return false;
        }
        Optional<Buku> bukuOpt = repositoriBuku.cariByIsbn(isbn);
        if (!bukuOpt.isPresent()) {
            return false;
        }
        Buku buku = bukuOpt.get();
        // Update jumlah tersedia
        boolean updateBerhasil = repositoriBuku.updateJumlahTersedia(isbn, buku.getJumlahTersedia() + 1);
        if (updateBerhasil) {
            anggota.hapusBukuDipinjam(isbn);
            return true;
        }
        return false;
    }
    public double hitungRatingRataRata(String isbn) {
        // Implementasi yang lebih baik
        Optional<Buku> bukuOpt = repositoriBuku.cariByIsbn(isbn);
        if (!bukuOpt.isPresent()) {
            return 0.0;
        }

        // Logika menghitung rating rata-rata
        // (implementasi tergantung requirement, untuk sekarang kita biarkan)
        return 4.5; // Placeholder
    }
}