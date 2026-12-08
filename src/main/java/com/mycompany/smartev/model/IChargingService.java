/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.smartev.model;

/**
 *
 * @author fenoz
 */
import java.math.BigDecimal;

public interface IChargingService {
    boolean cekKompatibilitas(KendaraanListrik kendaraan);
    double hitungEnergiKwh(KendaraanListrik kendaraan, double socAwal, double socTarget);
    int hitungDurasiMenit(KendaraanListrik kendaraan, double energiKwh);
    BigDecimal hitungBiaya(double energiKwh);
}
