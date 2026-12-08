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
import com.mycompany.smartev.model.Charger;
import com.mycompany.smartev.model.FastCharger;
import com.mycompany.smartev.model.StandardCharger;
import com.mycompany.smartev.model.Tarif;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChargerDAO {
    //cari?
    public List<Charger> getAll(String keyword) throws SQLException {
        List<Charger> list = new ArrayList<>();
        String sql = "SELECT c.*, t.nama_paket, t.tarif_per_kwh, t.biaya_reservasi, t.biaya_denda_per_jam "
                   + "FROM charger c "
                   + "JOIN tarif t ON c.id_tarif = t.id_tarif "
                   + "WHERE c.kode_charger LIKE ? OR c.nama_charger LIKE ? OR c.tipe_konektor LIKE ? "
                   + "ORDER BY c.id_charger ASC";

        String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cari);
            ps.setString(2, cari);
            ps.setString(3, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Charger c) throws SQLException {
        String sql = "INSERT INTO charger (kode_charger, nama_charger, jenis_charger, "
                   + "tipe_konektor, daya_output_kw, efisiensi_persen, status, id_tarif) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getKodeCharger());
            ps.setString(2, c.getNamaCharger());
            ps.setString(3, c.getJenisCharger());
            ps.setString(4, c.getTipeKonektor());
            ps.setDouble(5, c.getDayaOutputKw());
            ps.setDouble(6, c.getEfisiensiPersen());
            ps.setString(7, c.getStatus());
            ps.setInt(8, c.getTarif().getIdTarif());
            ps.executeUpdate();
        }
    }

    public void update(Charger c) throws SQLException {
        String sql = "UPDATE charger SET kode_charger=?, nama_charger=?, jenis_charger=?, "
                   + "tipe_konektor=?, daya_output_kw=?, efisiensi_persen=?, status=?, id_tarif=? "
                   + "WHERE id_charger=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getKodeCharger());
            ps.setString(2, c.getNamaCharger());
            ps.setString(3, c.getJenisCharger());
            ps.setString(4, c.getTipeKonektor());
            ps.setDouble(5, c.getDayaOutputKw());
            ps.setDouble(6, c.getEfisiensiPersen());
            ps.setString(7, c.getStatus());
            ps.setInt(8, c.getTarif().getIdTarif());
            ps.setInt(9, c.getIdCharger());
            ps.executeUpdate();
        }
    }

    public void delete(int idCharger) throws SQLException {
        String sql = "DELETE FROM charger WHERE id_charger = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCharger);
            ps.executeUpdate();
        }
    }
    //cari?
    private Charger mapRow(ResultSet rs) throws SQLException {
        Tarif tarif = new Tarif(
            rs.getInt("id_tarif"),
            rs.getString("nama_paket"),
            rs.getBigDecimal("tarif_per_kwh"),
            rs.getBigDecimal("biaya_reservasi"),
            rs.getBigDecimal("biaya_denda_per_jam")
        );

        String jenis = rs.getString("jenis_charger");
        if ("FAST".equalsIgnoreCase(jenis)) {
            return new FastCharger(
                rs.getInt("id_charger"),
                rs.getString("kode_charger"),
                rs.getString("nama_charger"),
                rs.getString("tipe_konektor"),
                rs.getDouble("daya_output_kw"),
                rs.getDouble("efisiensi_persen"),
                rs.getString("status"),
                tarif
            );
        } else {
            return new StandardCharger(
                rs.getInt("id_charger"),
                rs.getString("kode_charger"),
                rs.getString("nama_charger"),
                rs.getString("tipe_konektor"),
                rs.getDouble("daya_output_kw"),
                rs.getDouble("efisiensi_persen"),
                rs.getString("status"),
                tarif
            );
        }
    }
}
