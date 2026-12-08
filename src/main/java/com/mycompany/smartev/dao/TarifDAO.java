/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.dao;

/**
 *
 * @author fenoz
 */
import com.mycompany.smartev.config.Koneksi;
import com.mycompany.smartev.model.Tarif;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarifDAO {

    public List<Tarif> getAll() throws SQLException {
        List<Tarif> list = new ArrayList<>();
        String sql = "SELECT * FROM tarif ORDER BY id_tarif ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Tarif(
                    rs.getInt("id_tarif"),
                    rs.getString("nama_paket"),
                    rs.getBigDecimal("tarif_per_kwh"),
                    rs.getBigDecimal("biaya_reservasi"),
                    rs.getBigDecimal("biaya_denda_per_jam")
                ));
            }
        }
        return list;
    }
}
