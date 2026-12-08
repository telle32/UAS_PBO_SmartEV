/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.model;

/**
 *
 * @author fenoz
 */
public class KendaraanListrik {
    //deklarasi attribute
    private int idKendaraan;
    private int idPengguna;
    private String platNomor;
    private String merkModel;
    private double kapasitasBateraiKwh;
    private String tipeKonektor; // TYPE_2, CCS2, CHADEMO
    private double dayaMaksKw;
    
    //constructor
    public KendaraanListrik(int idKendaraan, int idPengguna, String platNomor,
                            String merkModel, double kapasitasBateraiKwh,
                            String tipeKonektor, double dayaMaksKw) {
        this.idKendaraan = idKendaraan;
        this.idPengguna = idPengguna;
        this.platNomor = platNomor;
        this.merkModel = merkModel;
        this.kapasitasBateraiKwh = kapasitasBateraiKwh;
        this.tipeKonektor = tipeKonektor;
        this.dayaMaksKw = dayaMaksKw;
    }
    
    //list method getter (enkapsulasi)
    public int getIdKendaraan(){ 
        return idKendaraan;
    }
    public int getIdPengguna(){ 
        return idPengguna;
    }
    public String getPlatNomor(){
        return platNomor;
    }
    public String getMerkModel(){
        return merkModel;
    }
    public double getKapasitasBateraiKwh(){
        return kapasitasBateraiKwh;
    }
    public String getTipeKonektor(){
        return tipeKonektor;
    }
    public double getDayaMaksKw(){
        return dayaMaksKw;
    }
    
    //polymorphism
    @Override
    public String toString() {
        return platNomor + " - " + merkModel + " (" + tipeKonektor + ")";
    }
}
