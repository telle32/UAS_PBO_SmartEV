/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.model;

/**
 *
 * @author fenoz
 */
//inheritance
public class StandardCharger extends Charger {

    public StandardCharger(int idCharger, String kodeCharger, String namaCharger,
                           String tipeKonektor, double dayaOutputKw,
                           double efisiensiPersen, String status, Tarif tarif) {
        //inheritance super
        super(idCharger, kodeCharger, namaCharger, tipeKonektor,
              dayaOutputKw, efisiensiPersen, status, tarif);
    }

    @Override
    public String getJenisCharger() {
        return "STANDARD";
    }

    @Override
    public int hitungDurasiMenit(KendaraanListrik kendaraan, double energiKwh) {
        // Memanggil perhitungan dasar dari superclass Charger (AC normal)
        return super.hitungDurasiMenit(kendaraan, energiKwh);
    }
}
