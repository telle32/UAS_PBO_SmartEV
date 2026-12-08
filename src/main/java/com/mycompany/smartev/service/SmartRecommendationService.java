/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.service;

/**
 *
 * @author fenoz
 */
import com.mycompany.smartev.model.Charger;
import com.mycompany.smartev.model.KendaraanListrik;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SmartRecommendationService {

    // Class penampung hasil evaluasi setiap charger
    public static class HasilRekomendasi {
        private final Charger charger;
        private final boolean kompatibel;
        private final double energiKwh;
        private final int durasiMenit;
        private final int waktuTungguMenit;
        private final BigDecimal estimasiBiaya;
        private final double skor;
        private final String keterangan;

        public HasilRekomendasi(Charger charger, boolean kompatibel, double energiKwh,
                                int durasiMenit, int waktuTungguMenit,
                                BigDecimal estimasiBiaya, double skor, String keterangan) {
            this.charger = charger;
            this.kompatibel = kompatibel;
            this.energiKwh = energiKwh;
            this.durasiMenit = durasiMenit;
            this.waktuTungguMenit = waktuTungguMenit;
            this.estimasiBiaya = estimasiBiaya;
            this.skor = skor;
            this.keterangan = keterangan;
        }

        public Charger getCharger(){
            return charger;
        }
        public boolean isKompatibel(){
            return kompatibel;
        }
        public double getEnergiKwh(){
            return energiKwh;
        }
        public int getDurasiMenit(){
            return durasiMenit;
        }
        public int getWaktuTungguMenit(){
            return waktuTungguMenit;
        }
        public BigDecimal getEstimasiBiaya(){
            return estimasiBiaya;
        }
        public double getSkor(){
            return skor; 
        }
        public String getKeterangan(){
            return keterangan;
        }
    }

    // Alternatif A: First Available (ambil charger kompatibel yang langsung TERSEDIA)
    public List<HasilRekomendasi> rekomendasiFirstAvailable(
            KendaraanListrik kendaraan, List<Charger> daftarCharger,
            double socAwal, double socTarget, BigDecimal anggaranMaks) {

        List<HasilRekomendasi> hasil = new ArrayList<>();
        for (Charger c : daftarCharger) {
            if (!c.cekKompatibilitas(kendaraan)) {
                hasil.add(new HasilRekomendasi(c, false, 0, 0, 0, BigDecimal.ZERO, 0,
                        "Tidak kompatibel (" + c.getTipeKonektor() + " vs " + kendaraan.getTipeKonektor() + ")"));
                continue;
            }
            double energi = c.hitungEnergiKwh(kendaraan, socAwal, socTarget);
            int durasi = c.hitungDurasiMenit(kendaraan, energi);
            BigDecimal biaya = c.hitungBiaya(energi);
            int tunggu = "TERSEDIA".equalsIgnoreCase(c.getStatus()) ? 0 : 25;

            if ("TERSEDIA".equalsIgnoreCase(c.getStatus())) {
                String catatan = biaya.compareTo(anggaranMaks) > 0
                        ? "Tersedia (Melebihi anggaran)" : "Langsung Tersedia";
                hasil.add(new HasilRekomendasi(c, true, energi, durasi, tunggu, biaya, 100.0, catatan));
            } else {
                hasil.add(new HasilRekomendasi(c, true, energi, durasi, tunggu, biaya, 10.0,
                        "Sedang Digunakan (Antre ~" + tunggu + " mnt)"));
            }
        }
        // Urutkan: kompatibel & tersedia di atas, lalu urutan ID
        hasil.sort(Comparator.comparing(HasilRekomendasi::isKompatibel).reversed()
                .thenComparingInt(HasilRekomendasi::getWaktuTungguMenit));
        return hasil;
    }

    // Alternatif B: Pemeringkatan Multi-Kriteria (Ketersediaan, Waktu Tunggu, Anggaran, Kecepatan)
    public List<HasilRekomendasi> rekomendasiMultiKriteria(
            KendaraanListrik kendaraan, List<Charger> daftarCharger,
            double socAwal, double socTarget, BigDecimal anggaranMaks) {

        List<HasilRekomendasi> hasil = new ArrayList<>();
        for (Charger c : daftarCharger) {
            if (!c.cekKompatibilitas(kendaraan)) {
                hasil.add(new HasilRekomendasi(c, false, 0, 0, 0, BigDecimal.ZERO, 0,
                        "Tidak kompatibel (" + c.getTipeKonektor() + ")"));
                continue;
            }

            double energi = c.hitungEnergiKwh(kendaraan, socAwal, socTarget);
            int durasi = c.hitungDurasiMenit(kendaraan, energi);
            BigDecimal biaya = c.hitungBiaya(energi);
            int tunggu = "TERSEDIA".equalsIgnoreCase(c.getStatus()) ? 0 : 25;

            // 1. Skor Ketersediaan & Waktu Tunggu (bobot 35)
            double skorTunggu = (tunggu == 0) ? 35.0 : Math.max(5.0, 35.0 - tunggu);

            // 2. Skor Kesesuaian Anggaran (bobot 35)
            double skorBiaya;
            if (biaya.compareTo(anggaranMaks) <= 0) {
                double rasio = biaya.doubleValue() / Math.max(1.0, anggaranMaks.doubleValue());
                skorBiaya = 35.0 * (1.2 - rasio);
                skorBiaya = Math.min(35.0, Math.max(15.0, skorBiaya));
            } else {
                skorBiaya = 5.0; // Penalti jika melebihi anggaran
            }

            // 3. Skor Kecepatan Pengisian (bobot 30)
            double skorKecepatan = Math.max(5.0, 30.0 - (durasi / 10.0));

            double totalSkor = Math.round((skorTunggu + skorBiaya + skorKecepatan) * 100.0) / 100.0;
            String ket = (biaya.compareTo(anggaranMaks) > 0)
                    ? "Skor " + totalSkor + " (Over Budget)"
                    : "Skor " + totalSkor + " (" + c.getStatus() + ")";

            hasil.add(new HasilRekomendasi(c, true, energi, durasi, tunggu, biaya, totalSkor, ket));
        }

        // Urutkan dari skor tertinggi ke terendah
        hasil.sort(Comparator.comparing(HasilRekomendasi::isKompatibel).reversed()
                .thenComparing(Comparator.comparingDouble(HasilRekomendasi::getSkor).reversed()));
        return hasil;
    }
}
