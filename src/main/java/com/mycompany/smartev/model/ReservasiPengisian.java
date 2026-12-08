/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.model;

/**
 *
 * @author fenoz
 */
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReservasiPengisian {
    private int idReservasi;
    private String kodeReservasi;
    private int idKendaraan;
    private int idCharger;
    private LocalDateTime waktuReservasi;
    private double socAwalPersen;
    private double socTargetPersen;
    private double estimasiEnergiKwh;
    private int estimasiDurasiMenit;
    private BigDecimal estimasiBiaya;
    private int waktuTungguMenit;
    private String statusTransaksi;   // ANTRIAN, MENGISI, SELESAI, BATAL
    private String statusPembayaran;  // BELUM_BAYAR, LUNAS, REFUND
    private String metodeAlgoritma;   // MANUAL, FIRST_AVAILABLE, MULTI_KRITERIA

    // Atribut tambahan hasil JOIN untuk tampilan tabel & laporan
    private String platNomor;
    private String namaCharger;

    public ReservasiPengisian(int idReservasi, String kodeReservasi, int idKendaraan,
                              int idCharger, LocalDateTime waktuReservasi,
                              double socAwalPersen, double socTargetPersen,
                              double estimasiEnergiKwh, int estimasiDurasiMenit,
                              BigDecimal estimasiBiaya, int waktuTungguMenit,
                              String statusTransaksi, String statusPembayaran,
                              String metodeAlgoritma) {
        this.idReservasi = idReservasi;
        this.kodeReservasi = kodeReservasi;
        this.idKendaraan = idKendaraan;
        this.idCharger = idCharger;
        this.waktuReservasi = waktuReservasi;
        this.socAwalPersen = socAwalPersen;
        this.socTargetPersen = socTargetPersen;
        this.estimasiEnergiKwh = estimasiEnergiKwh;
        this.estimasiDurasiMenit = estimasiDurasiMenit;
        this.estimasiBiaya = estimasiBiaya;
        this.waktuTungguMenit = waktuTungguMenit;
        this.statusTransaksi = statusTransaksi;
        this.statusPembayaran = statusPembayaran;
        this.metodeAlgoritma = metodeAlgoritma;
    }

    public int getIdReservasi(){
        return idReservasi;
    }
    public String getKodeReservasi(){
        return kodeReservasi;
    }
    public int getIdKendaraan(){
        return idKendaraan;
    }
    public int getIdCharger(){
        return idCharger;
    }
    public LocalDateTime getWaktuReservasi(){
        return waktuReservasi;
    }
    public double getSocAwalPersen(){
        return socAwalPersen;
    }
    public double getSocTargetPersen(){
        return socTargetPersen;
    }
    public double getEstimasiEnergiKwh(){
        return estimasiEnergiKwh;
    }
    public int getEstimasiDurasiMenit(){
        return estimasiDurasiMenit;
    }
    public BigDecimal getEstimasiBiaya(){
        return estimasiBiaya;
    }
    public int getWaktuTungguMenit(){
        return waktuTungguMenit;
    }
    public String getStatusTransaksi(){
        return statusTransaksi;
    }
    public String getStatusPembayaran(){
        return statusPembayaran;
    }
    public String getMetodeAlgoritma(){
        return metodeAlgoritma;
    }

    public String getPlatNomor(){
        return platNomor;
    }
    public void setPlatNomor(String platNomor){
        this.platNomor = platNomor;
    }
    public String getNamaCharger(){
        return namaCharger;
    }
    public void setNamaCharger(String namaCharger){
        this.namaCharger = namaCharger;
    }
}
