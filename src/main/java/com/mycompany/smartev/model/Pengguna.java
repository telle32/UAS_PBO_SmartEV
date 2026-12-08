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

public class Pengguna {
    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String noHp;
    private String role; // ADMIN, OPERATOR, PELANGGAN
    private BigDecimal saldo;

    public Pengguna(int idPengguna, String username, String passwordHash,
                    String namaLengkap, String noHp, String role, BigDecimal saldo) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.noHp = noHp;
        this.role = role;
        this.saldo = saldo;
    }

    public int getIdPengguna(){
        return idPengguna;
    }
    public String getUsername(){
        return username;
    }
    public String getPasswordHash(){
        return passwordHash;
    }
    public String getNamaLengkap(){
        return namaLengkap;
    }
    public String getNoHp(){
        return noHp;
    }
    public String getRole(){
        return role;
    }
    public BigDecimal getSaldo(){
        return saldo;
    }
    public void setSaldo(BigDecimal saldo){
        this.saldo = saldo;
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + role + ")";
    }
}
