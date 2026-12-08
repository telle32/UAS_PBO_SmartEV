/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.smartev;

/**
 *
 * @author fenoz
 */
import com.mycompany.smartev.config.Koneksi;
import java.sql.Connection;
import java.sql.SQLException;

public class SmartEV {
    public static void main(String[] args) {
        try (Connection conn = Koneksi.getConnection()) {
            System.out.println("Koneksi ke db_smartev BERHASIL!");
        } catch (SQLException e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
        }
    }
}
