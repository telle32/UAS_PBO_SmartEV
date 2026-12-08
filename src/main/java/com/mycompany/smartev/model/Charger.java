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
import java.math.RoundingMode;

//kelas abstrak (tidak bisa menghasilkan objek)
public abstract class Charger implements IChargingService {
    //deklarasi attribute
    protected int idCharger;
    protected String kodeCharger;
    protected String namaCharger;
    protected String tipeKonektor;
    protected double dayaOutputKw;
    protected double efisiensiPersen;
    protected String status; // TERSEDIA, DIGUNAKAN
    protected Tarif tarif;
    
    //constructor
    public Charger(int idCharger, String kodeCharger, String namaCharger,
                   String tipeKonektor, double dayaOutputKw,
                   double efisiensiPersen, String status, Tarif tarif) {
        this.idCharger = idCharger;
        this.kodeCharger = kodeCharger;
        this.namaCharger = namaCharger;
        this.tipeKonektor = tipeKonektor;
        this.dayaOutputKw = dayaOutputKw;
        this.efisiensiPersen = efisiensiPersen;
        this.status = status;
        this.tarif = tarif;
    }

    // Method abstract yang wajib di-override oleh StandardCharger & FastCharger
    public abstract String getJenisCharger();
    
    //polymorphism
    @Override
    public boolean cekKompatibilitas(KendaraanListrik kendaraan) {
        return this.tipeKonektor != null
                && this.tipeKonektor.equalsIgnoreCase(kendaraan.getTipeKonektor());
    }

    @Override
    public double hitungEnergiKwh(KendaraanListrik kendaraan, double socAwal, double socTarget) {
        if (socTarget <= socAwal) {
            throw new IllegalArgumentException("SoC target harus lebih besar dari SoC awal.");
        }
        double energi = kendaraan.getKapasitasBateraiKwh() * ((socTarget - socAwal) / 100.0);
        return Math.round(energi * 100.0) / 100.0;
    }

    @Override
    public int hitungDurasiMenit(KendaraanListrik kendaraan, double energiKwh) {
        double dayaEfektif = Math.min(kendaraan.getDayaMaksKw(), this.dayaOutputKw)
                * (this.efisiensiPersen / 100.0);
        //casting
        return (int) Math.round((energiKwh / dayaEfektif) * 60.0);
    }

    @Override
    public BigDecimal hitungBiaya(double energiKwh) {
        BigDecimal biayaEnergi = tarif.getTarifPerKwh()
                .multiply(BigDecimal.valueOf(energiKwh));
        return biayaEnergi.add(tarif.getBiayaReservasi())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public int getIdCharger(){
        return idCharger; 
    }
    public String getKodeCharger(){
        return kodeCharger;
    }
    public String getNamaCharger(){
        return namaCharger;
    }
    public String getTipeKonektor(){
        return tipeKonektor;
    }
    public double getDayaOutputKw(){
        return dayaOutputKw;
    }
    public double getEfisiensiPersen(){
        return efisiensiPersen;
    }
    public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        this.status = status; 
    }
    public Tarif getTarif(){ 
        return tarif; 
    }

    @Override
    public String toString() {
        return kodeCharger + " - " + namaCharger + " (" + getJenisCharger() + " " + dayaOutputKw + "kW)";
    }
}
