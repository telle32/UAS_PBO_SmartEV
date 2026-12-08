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

public class Tarif {
    //attribut
    private int idTarif;
    private String namaPaket;
    private BigDecimal tarifPerKwh;
    private BigDecimal biayaReservasi;
    private BigDecimal biayaDendaPerJam;
    
    //constructor
    public Tarif(int idTarif, String namaPaket, BigDecimal tarifPerKwh,
                 BigDecimal biayaReservasi, BigDecimal biayaDendaPerJam) {
        this.idTarif = idTarif;
        this.namaPaket = namaPaket;
        this.tarifPerKwh = tarifPerKwh;
        this.biayaReservasi = biayaReservasi;
        this.biayaDendaPerJam = biayaDendaPerJam;
    }
    
    //list method getter (enkapsulasi)
    public int getIdTarif(){ 
        return idTarif; 
    }
    public String getNamaPaket(){
        return namaPaket; 
    }
    public BigDecimal getTarifPerKwh(){
        return tarifPerKwh;
    }
    public BigDecimal getBiayaReservasi(){
        return biayaReservasi;
    }
    public BigDecimal getBiayaDendaPerJam(){
        return biayaDendaPerJam;
    }
    
    //polymorphism
    @Override
    public String toString() {
        return namaPaket + " (Rp " + tarifPerKwh + "/kWh)";
    }
}
