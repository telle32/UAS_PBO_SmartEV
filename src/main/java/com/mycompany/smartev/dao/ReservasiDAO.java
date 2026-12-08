package com.mycompany.smartev.dao;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author fenoz
 */
import com.mycompany.smartev.config.Koneksi;
import com.mycompany.smartev.model.ReservasiPengisian;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReservasiDAO {

    public List<ReservasiPengisian> getAll(String filterStatus, String filterMetode) throws SQLException {
        List<ReservasiPengisian> list = new ArrayList<>();
        String sql = "SELECT r.*, k.plat_nomor, c.nama_charger "
                   + "FROM reservasi_pengisian r "
                   + "JOIN kendaraan_listrik k ON r.id_kendaraan = k.id_kendaraan "
                   + "JOIN charger c ON r.id_charger = c.id_charger "
                   + "WHERE (? = 'SEMUA' OR r.status_transaksi = ?) "
                   + "AND (? = 'SEMUA' OR r.metode_algoritma = ?) "
                   + "ORDER BY r.waktu_reservasi DESC";

        String st = (filterStatus == null || filterStatus.isEmpty()) ? "SEMUA" : filterStatus;
        String mt = (filterMetode == null || filterMetode.isEmpty()) ? "SEMUA" : filterMetode;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st);
            ps.setString(2, st);
            ps.setString(3, mt);
            ps.setString(4, mt);
            //add? (jadikan objek)
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReservasiPengisian r = new ReservasiPengisian(
                        rs.getInt("id_reservasi"),
                        rs.getString("kode_reservasi"),
                        rs.getInt("id_kendaraan"),
                        rs.getInt("id_charger"),
                        rs.getTimestamp("waktu_reservasi").toLocalDateTime(),
                        rs.getDouble("soc_awal_persen"),
                        rs.getDouble("soc_target_persen"),
                        rs.getDouble("estimasi_energi_kwh"),
                        rs.getInt("estimasi_durasi_menit"),
                        rs.getBigDecimal("estimasi_biaya"),
                        rs.getInt("waktu_tunggu_menit"),
                        rs.getString("status_transaksi"),
                        rs.getString("status_pembayaran"),
                        rs.getString("metode_algoritma")
                    );
                    r.setPlatNomor(rs.getString("plat_nomor"));
                    r.setNamaCharger(rs.getString("nama_charger"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    // Transaksi atomic: potong saldo + simpan reservasi + ubah status charger
    public void simpanReservasiDenganPembayaran(ReservasiPengisian r, int idPengguna) throws SQLException {
        String sqlPotongSaldo = "UPDATE pengguna SET saldo = saldo - ? WHERE id_pengguna = ? AND saldo >= ?";
        String sqlInsert = "INSERT INTO reservasi_pengisian (kode_reservasi, id_kendaraan, id_charger, "
                         + "waktu_reservasi, soc_awal_persen, soc_target_persen, estimasi_energi_kwh, "
                         + "estimasi_durasi_menit, estimasi_biaya, waktu_tunggu_menit, "
                         + "status_transaksi, status_pembayaran, metode_algoritma) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateCharger = "UPDATE charger SET status = 'DIGUNAKAN' WHERE id_charger = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            // 1. Validasi & potong saldo jika langsung LUNAS
            if ("LUNAS".equalsIgnoreCase(r.getStatusPembayaran())) {
                try (PreparedStatement psSaldo = conn.prepareStatement(sqlPotongSaldo)) {
                    psSaldo.setBigDecimal(1, r.getEstimasiBiaya());
                    psSaldo.setInt(2, idPengguna);
                    psSaldo.setBigDecimal(3, r.getEstimasiBiaya());
                    if (psSaldo.executeUpdate() == 0) {
                        throw new SQLException("Saldo pengguna tidak mencukupi untuk transaksi ini.");
                    }
                }
            }

            // 2. Simpan reservasi
            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert)) {
                psIns.setString(1, r.getKodeReservasi());
                psIns.setInt(2, r.getIdKendaraan());
                psIns.setInt(3, r.getIdCharger());
                psIns.setTimestamp(4, Timestamp.valueOf(r.getWaktuReservasi()));
                psIns.setDouble(5, r.getSocAwalPersen());
                psIns.setDouble(6, r.getSocTargetPersen());
                psIns.setDouble(7, r.getEstimasiEnergiKwh());
                psIns.setInt(8, r.getEstimasiDurasiMenit());
                psIns.setBigDecimal(9, r.getEstimasiBiaya());
                psIns.setInt(10, r.getWaktuTungguMenit());
                psIns.setString(11, r.getStatusTransaksi());
                psIns.setString(12, r.getStatusPembayaran());
                psIns.setString(13, r.getMetodeAlgoritma());
                psIns.executeUpdate();
            }

            // 3. Jika status langsung MENGISI, tandai charger sebagai DIGUNAKAN
            if ("MENGISI".equalsIgnoreCase(r.getStatusTransaksi())) {
                try (PreparedStatement psChg = conn.prepareStatement(sqlUpdateCharger)) {
                    psChg.setInt(1, r.getIdCharger());
                    psChg.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {}
            }
        }
    }

    public void selesaikanPengisian(int idReservasi, int idCharger) throws SQLException {
        String sqlRes = "UPDATE reservasi_pengisian SET status_transaksi = 'SELESAI' WHERE id_reservasi = ?";
        String sqlChg = "UPDATE charger SET status = 'TERSEDIA' WHERE id_charger = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlRes);
                 PreparedStatement ps2 = conn.prepareStatement(sqlChg)) {
                ps1.setInt(1, idReservasi);
                ps1.executeUpdate();
                ps2.setInt(1, idCharger);
                ps2.executeUpdate();
            }
            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {}
            }
        }
    }

    // Agregasi untuk Grafik 1: Total Konsumsi Energi (kWh) per Charger
    public Map<String, Double> getKonsumsiEnergiPerCharger() throws SQLException {
        Map<String, Double> data = new LinkedHashMap<>();
        String sql = "SELECT c.nama_charger, COALESCE(SUM(r.estimasi_energi_kwh), 0) AS total_kwh "
                   + "FROM charger c LEFT JOIN reservasi_pengisian r "
                   + "ON c.id_charger = r.id_charger AND r.status_transaksi != 'BATAL' "
                   + "GROUP BY c.id_charger, c.nama_charger ORDER BY c.id_charger";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("nama_charger"), rs.getDouble("total_kwh"));
            }
        }
        return data;
    }

    // Agregasi untuk Grafik 2: Jumlah Sesi (Utilisasi) per Charger
    public Map<String, Integer> getUtilisasiCharger() throws SQLException {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = "SELECT c.nama_charger, COUNT(r.id_reservasi) AS jumlah_sesi "
                   + "FROM charger c LEFT JOIN reservasi_pengisian r "
                   + "ON c.id_charger = r.id_charger AND r.status_transaksi != 'BATAL' "
                   + "GROUP BY c.id_charger, c.nama_charger ORDER BY c.id_charger";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("nama_charger"), rs.getInt("jumlah_sesi"));
            }
        }
        return data;
    }
}
