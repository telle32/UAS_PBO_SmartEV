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
import com.mycompany.smartev.model.KendaraanListrik;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDAO {
    //cari?
    public List<KendaraanListrik> getAll(String keyword) throws SQLException {
        List<KendaraanListrik> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan_listrik "
                   + "WHERE plat_nomor LIKE ? OR merk_model LIKE ? "
                   + "ORDER BY id_kendaraan ASC";
        String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cari);
            ps.setString(2, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<KendaraanListrik> getByPengguna(int idPengguna) throws SQLException {
        List<KendaraanListrik> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan_listrik WHERE id_pengguna = ? ORDER BY id_kendaraan ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(KendaraanListrik k) throws SQLException {
        String sql = "INSERT INTO kendaraan_listrik (id_pengguna, plat_nomor, merk_model, "
                   + "kapasitas_baterai_kwh, tipe_konektor, daya_maks_kw) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPengguna());
            ps.setString(2, k.getPlatNomor());
            ps.setString(3, k.getMerkModel());
            ps.setDouble(4, k.getKapasitasBateraiKwh());
            ps.setString(5, k.getTipeKonektor());
            ps.setDouble(6, k.getDayaMaksKw());
            ps.executeUpdate();
        }
    }

    public void update(KendaraanListrik k) throws SQLException {
        String sql = "UPDATE kendaraan_listrik SET id_pengguna=?, plat_nomor=?, merk_model=?, "
                   + "kapasitas_baterai_kwh=?, tipe_konektor=?, daya_maks_kw=? WHERE id_kendaraan=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPengguna());
            ps.setString(2, k.getPlatNomor());
            ps.setString(3, k.getMerkModel());
            ps.setDouble(4, k.getKapasitasBateraiKwh());
            ps.setString(5, k.getTipeKonektor());
            ps.setDouble(6, k.getDayaMaksKw());
            ps.setInt(7, k.getIdKendaraan());
            ps.executeUpdate();
        }
    }

    public void delete(int idKendaraan) throws SQLException {
        String sql = "DELETE FROM kendaraan_listrik WHERE id_kendaraan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKendaraan);
            ps.executeUpdate();
        }
    }
    //cari?
    private KendaraanListrik mapRow(ResultSet rs) throws SQLException {
        return new KendaraanListrik(
            rs.getInt("id_kendaraan"),
            rs.getInt("id_pengguna"),
            rs.getString("plat_nomor"),
            rs.getString("merk_model"),
            rs.getDouble("kapasitas_baterai_kwh"),
            rs.getString("tipe_konektor"),
            rs.getDouble("daya_maks_kw")
        );
    }
}
