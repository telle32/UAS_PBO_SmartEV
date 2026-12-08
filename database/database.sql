-- Database: db_smartev (SmartEV - Studi Kasus 15)
-- XAMPP 3.3.0 / MariaDB / MySQL

CREATE DATABASE IF NOT EXISTS db_smartev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_smartev;

DROP TABLE IF EXISTS reservasi_pengisian;
DROP TABLE IF EXISTS kendaraan_listrik;
DROP TABLE IF EXISTS charger;
DROP TABLE IF EXISTS tarif;
DROP TABLE IF EXISTS pengguna;

CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20),
    role ENUM('ADMIN', 'OPERATOR', 'PELANGGAN') NOT NULL DEFAULT 'PELANGGAN',
    saldo DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE tarif (
    id_tarif INT AUTO_INCREMENT PRIMARY KEY,
    nama_paket VARCHAR(50) NOT NULL UNIQUE,
    tarif_per_kwh DECIMAL(10, 2) NOT NULL,
    biaya_reservasi DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    biaya_denda_per_jam DECIMAL(10, 2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB;

CREATE TABLE charger (
    id_charger INT AUTO_INCREMENT PRIMARY KEY,
    kode_charger VARCHAR(20) NOT NULL UNIQUE,
    nama_charger VARCHAR(100) NOT NULL,
    jenis_charger ENUM('STANDARD', 'FAST') NOT NULL,
    tipe_konektor ENUM('TYPE_2', 'CCS2', 'CHADEMO') NOT NULL,
    daya_output_kw DECIMAL(6, 2) NOT NULL,
    efisiensi_persen DECIMAL(5, 2) NOT NULL DEFAULT 90.00,
    status ENUM('TERSEDIA', 'DIGUNAKAN') NOT NULL DEFAULT 'TERSEDIA',
    id_tarif INT NOT NULL,
    CONSTRAINT fk_charger_tarif FOREIGN KEY (id_tarif)
        REFERENCES tarif(id_tarif)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE kendaraan_listrik (
    id_kendaraan INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    plat_nomor VARCHAR(20) NOT NULL UNIQUE,
    merk_model VARCHAR(100) NOT NULL,
    kapasitas_baterai_kwh DECIMAL(6, 2) NOT NULL,
    tipe_konektor ENUM('TYPE_2', 'CCS2', 'CHADEMO') NOT NULL,
    daya_maks_kw DECIMAL(6, 2) NOT NULL,
    CONSTRAINT fk_kendaraan_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE reservasi_pengisian (
    id_reservasi INT AUTO_INCREMENT PRIMARY KEY,
    kode_reservasi VARCHAR(30) NOT NULL UNIQUE,
    id_kendaraan INT NOT NULL,
    id_charger INT NOT NULL,
    waktu_reservasi DATETIME NOT NULL,
    soc_awal_persen DECIMAL(5, 2) NOT NULL,
    soc_target_persen DECIMAL(5, 2) NOT NULL,
    estimasi_energi_kwh DECIMAL(8, 2) NOT NULL,
    estimasi_durasi_menit INT NOT NULL,
    estimasi_biaya DECIMAL(12, 2) NOT NULL,
    waktu_tunggu_menit INT NOT NULL DEFAULT 0,
    status_transaksi ENUM('ANTRIAN', 'MENGISI', 'SELESAI', 'BATAL') NOT NULL DEFAULT 'ANTRIAN',
    status_pembayaran ENUM('BELUM_BAYAR', 'LUNAS', 'REFUND') NOT NULL DEFAULT 'BELUM_BAYAR',
    metode_algoritma ENUM('MANUAL', 'FIRST_AVAILABLE', 'MULTI_KRITERIA') NOT NULL DEFAULT 'MANUAL',
    CONSTRAINT fk_reservasi_kendaraan FOREIGN KEY (id_kendaraan)
        REFERENCES kendaraan_listrik(id_kendaraan)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_reservasi_charger FOREIGN KEY (id_charger)
        REFERENCES charger(id_charger)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Data Dummy Master: pengguna (8 records)
INSERT INTO pengguna (id_pengguna, username, password_hash, nama_lengkap, no_hp, role, saldo) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Rizky Pratama', '081266001101', 'ADMIN', 0.00),
(2, 'operator', 'ec6e1c25258002eb1c67d15c7f45da7945fa4c58778fd7d88faa5e53e3b4698d', 'Siti Rahma', '081266001102', 'OPERATOR', 0.00),
(3, 'budi_santoso', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Budi Santoso', '081266001103', 'PELANGGAN', 500000.00),
(4, 'nadia_putri', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Nadia Putri', '081266001104', 'PELANGGAN', 350000.00),
(5, 'farhan_hakim', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Farhan Hakim', '081266001105', 'PELANGGAN', 750000.00),
(6, 'dina_marlina', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Dina Marlina', '081266001106', 'PELANGGAN', 150000.00),
(7, 'hendra_wijaya', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Hendra Wijaya', '081266001107', 'PELANGGAN', 420000.00),
(8, 'tari_azhari', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Tari Azhari', '081266001108', 'PELANGGAN', 600000.00);

-- Data Dummy Master: tarif (4 records)
INSERT INTO tarif (id_tarif, nama_paket, tarif_per_kwh, biaya_reservasi, biaya_denda_per_jam) VALUES
(1, 'Reguler AC 7kW', 2466.00, 5000.00, 10000.00),
(2, 'Semi-Fast AC 22kW', 2800.00, 7500.00, 15000.00),
(3, 'Fast DC 50kW', 3500.00, 10000.00, 25000.00),
(4, 'Ultra Fast DC 120kW', 4200.00, 15000.00, 35000.00);

-- Data Dummy Master: charger (8 records)
INSERT INTO charger (id_charger, kode_charger, nama_charger, jenis_charger, tipe_konektor, daya_output_kw, efisiensi_persen, status, id_tarif) VALUES
(1, 'CHG-STD-01', 'Padang Plaza AC-1', 'STANDARD', 'TYPE_2', 7.40, 90.00, 'TERSEDIA', 1),
(2, 'CHG-STD-02', 'Padang Plaza AC-2', 'STANDARD', 'TYPE_2', 7.40, 90.00, 'DIGUNAKAN', 1),
(3, 'CHG-STD-03', 'Basko Mall AC-1', 'STANDARD', 'TYPE_2', 22.00, 92.00, 'TERSEDIA', 2),
(4, 'CHG-STD-04', 'UNP Air Tawar AC-1', 'STANDARD', 'TYPE_2', 22.00, 92.00, 'TERSEDIA', 2),
(5, 'CHG-FST-01', 'Padang Plaza DC-1', 'FAST', 'CCS2', 50.00, 95.00, 'DIGUNAKAN', 3),
(6, 'CHG-FST-02', 'Basko Mall DC-1', 'FAST', 'CCS2', 50.00, 95.00, 'TERSEDIA', 3),
(7, 'CHG-FST-03', 'ByPass Padang DC-1', 'FAST', 'CHADEMO', 50.00, 94.00, 'TERSEDIA', 3),
(8, 'CHG-FST-04', 'ByPass Padang Ultra-1', 'FAST', 'CCS2', 120.00, 96.00, 'DIGUNAKAN', 4);

-- Data Dummy Master: kendaraan_listrik (10 records - Plat BA Sumatera Barat)
INSERT INTO kendaraan_listrik (id_kendaraan, id_pengguna, plat_nomor, merk_model, kapasitas_baterai_kwh, tipe_konektor, daya_maks_kw) VALUES
(1, 3, 'BA 1024 QA', 'Wuling Air EV Long Range', 26.70, 'TYPE_2', 7.40),
(2, 3, 'BA 1455 AA', 'Hyundai Ioniq 5 Prime', 72.60, 'CCS2', 150.00),
(3, 4, 'BA 1882 BX', 'BYD Atto 3 Superior', 60.48, 'CCS2', 88.00),
(4, 4, 'BA 1190 QB', 'Nissan Leaf EV', 40.00, 'CHADEMO', 50.00),
(5, 5, 'BA 1509 PX', 'Chery Omoda E5', 61.00, 'CCS2', 80.00),
(6, 5, 'BA 1773 AD', 'Wuling BinguoEV', 37.90, 'TYPE_2', 7.40),
(7, 6, 'BA 1301 QC', 'MG 4 EV Magnify', 51.00, 'CCS2', 117.00),
(8, 7, 'BA 1642 BB', 'Kia EV6 GT-Line', 77.40, 'CCS2', 220.00),
(9, 7, 'BA 1920 QD', 'Nissan Leaf Nismo', 40.00, 'CHADEMO', 50.00),
(10, 8, 'BA 1211 AX', 'DFSK Seres E1', 16.80, 'TYPE_2', 6.60);

-- Data Dummy Transaksi: reservasi_pengisian (32 records)
INSERT INTO reservasi_pengisian (id_reservasi, kode_reservasi, id_kendaraan, id_charger, waktu_reservasi, soc_awal_persen, soc_target_persen, estimasi_energi_kwh, estimasi_durasi_menit, estimasi_biaya, waktu_tunggu_menit, status_transaksi, status_pembayaran, metode_algoritma) VALUES
(1, 'RSV-202612-001', 1, 1, '2026-12-01 08:15:00', 20.00, 80.00, 16.02, 144, 44505.32, 0, 'SELESAI', 'LUNAS', 'MANUAL'),
(2, 'RSV-202612-002', 2, 5, '2026-12-01 09:00:00', 15.00, 80.00, 47.19, 60, 175165.00, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(3, 'RSV-202612-003', 3, 6, '2026-12-01 10:30:00', 25.00, 90.00, 39.31, 50, 147585.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(4, 'RSV-202612-004', 4, 7, '2026-12-01 11:45:00', 30.00, 85.00, 22.00, 28, 87000.00, 0, 'SELESAI', 'LUNAS', 'MANUAL'),
(5, 'RSV-202612-005', 5, 8, '2026-12-01 13:00:00', 10.00, 80.00, 42.70, 33, 194340.00, 10, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(6, 'RSV-202612-006', 6, 3, '2026-12-01 14:20:00', 20.00, 100.00, 30.32, 267, 92396.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(7, 'RSV-202612-007', 7, 5, '2026-12-02 08:00:00', 25.00, 80.00, 28.05, 35, 108175.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(8, 'RSV-202612-008', 8, 8, '2026-12-02 09:30:00', 18.00, 85.00, 51.86, 27, 232812.00, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(9, 'RSV-202612-009', 9, 7, '2026-12-02 11:00:00', 35.00, 90.00, 22.00, 28, 87000.00, 0, 'SELESAI', 'LUNAS', 'MANUAL'),
(10, 'RSV-202612-010', 10, 4, '2026-12-02 13:15:00', 15.00, 95.00, 13.44, 133, 45132.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(11, 'RSV-202612-011', 1, 2, '2026-12-03 08:45:00', 30.00, 80.00, 13.35, 120, 37921.10, 5, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(12, 'RSV-202612-012', 2, 6, '2026-12-03 10:10:00', 20.00, 80.00, 43.56, 55, 162460.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(13, 'RSV-202612-013', 3, 5, '2026-12-03 12:00:00', 15.00, 85.00, 42.34, 53, 158190.00, 15, 'BATAL', 'REFUND', 'MANUAL'),
(14, 'RSV-202612-014', 4, 7, '2026-12-03 14:00:00', 22.00, 80.00, 23.20, 30, 91200.00, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(15, 'RSV-202612-015', 5, 6, '2026-12-04 09:00:00', 28.00, 90.00, 37.82, 48, 142370.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(16, 'RSV-202612-016', 6, 1, '2026-12-04 10:30:00', 40.00, 90.00, 18.95, 171, 51730.70, 0, 'SELESAI', 'LUNAS', 'MANUAL'),
(17, 'RSV-202612-017', 7, 8, '2026-12-04 13:45:00', 12.00, 80.00, 34.68, 19, 160656.00, 5, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(18, 'RSV-202612-018', 8, 5, '2026-12-04 15:20:00', 20.00, 80.00, 46.44, 59, 172540.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(19, 'RSV-202612-019', 9, 7, '2026-12-05 08:30:00', 25.00, 85.00, 24.00, 31, 94000.00, 0, 'SELESAI', 'LUNAS', 'MANUAL'),
(20, 'RSV-202612-020', 10, 3, '2026-12-05 10:00:00', 30.00, 100.00, 11.76, 116, 40428.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(21, 'RSV-202612-021', 1, 4, '2026-12-05 11:30:00', 25.00, 90.00, 17.36, 153, 56108.00, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(22, 'RSV-202612-022', 2, 8, '2026-12-05 14:00:00', 15.00, 85.00, 50.82, 26, 228444.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(23, 'RSV-202612-023', 3, 6, '2026-12-06 09:15:00', 20.00, 80.00, 36.29, 46, 137015.00, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(24, 'RSV-202612-024', 4, 7, '2026-12-06 11:00:00', 18.00, 80.00, 24.80, 32, 96800.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(25, 'RSV-202612-025', 5, 5, '2026-12-06 13:30:00', 30.00, 85.00, 33.55, 42, 127425.00, 10, 'BATAL', 'REFUND', 'MANUAL'),
(26, 'RSV-202612-026', 6, 2, '2026-12-06 15:00:00', 22.00, 80.00, 21.98, 198, 59202.68, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(27, 'RSV-202612-027', 7, 6, '2026-12-07 08:40:00', 20.00, 80.00, 30.60, 39, 117100.00, 0, 'SELESAI', 'LUNAS', 'MULTI_KRITERIA'),
(28, 'RSV-202612-028', 8, 8, '2026-12-07 10:20:00', 15.00, 80.00, 50.31, 26, 226302.00, 0, 'SELESAI', 'LUNAS', 'FIRST_AVAILABLE'),
(29, 'RSV-202612-029', 1, 2, '2026-12-08 07:10:00', 25.00, 85.00, 16.02, 144, 44505.32, 0, 'MENGISI', 'LUNAS', 'MULTI_KRITERIA'),
(30, 'RSV-202612-030', 2, 5, '2026-12-08 07:20:00', 20.00, 80.00, 43.56, 55, 162460.00, 0, 'MENGISI', 'LUNAS', 'FIRST_AVAILABLE'),
(31, 'RSV-202612-031', 8, 8, '2026-12-08 07:30:00', 18.00, 90.00, 55.73, 29, 249066.00, 0, 'MENGISI', 'LUNAS', 'MULTI_KRITERIA'),
(32, 'RSV-202612-032', 3, 5, '2026-12-08 07:40:00', 30.00, 85.00, 33.26, 42, 126410.00, 25, 'ANTRIAN', 'BELUM_BAYAR', 'FIRST_AVAILABLE');