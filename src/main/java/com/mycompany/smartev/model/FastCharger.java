/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.model;

/**
 *
 * @author fenoz
 */
//inheritance extends
public class FastCharger extends Charger {

    public FastCharger(int idCharger, String kodeCharger, String namaCharger,
                       String tipeKonektor, double dayaOutputKw,
                       double efisiensiPersen, String status, Tarif tarif) {
        //inhertiance super
        super(idCharger, kodeCharger, namaCharger, tipeKonektor,
              dayaOutputKw, efisiensiPersen, status, tarif);
    }

    @Override
    public String getJenisCharger() {
        return "FAST";
    }

    @Override
    public int hitungDurasiMenit(KendaraanListrik kendaraan, double energiKwh) {
        // Memanggil perhitungan dasar + 3 menit waktu DC handshake & pendinginan
        return super.hitungDurasiMenit(kendaraan, energiKwh) + 3;
    }
}
