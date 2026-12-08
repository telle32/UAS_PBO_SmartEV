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
import com.mycompany.smartev.model.Pengguna;
import com.mycompany.smartev.service.PasswordUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAO {

    public Pengguna login(String username, String passwordPlain) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE username = ? AND password_hash = ?";
        String hash = PasswordUtil.sha256(passwordPlain);

        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Pengguna> getAll() throws SQLException {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT * FROM pengguna ORDER BY id_pengguna ASC";

        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        return new Pengguna(
                rs.getInt("id_pengguna"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("nama_lengkap"),
                rs.getString("no_hp"),
                rs.getString("role"),
                rs.getBigDecimal("saldo")
        );
    }
}
