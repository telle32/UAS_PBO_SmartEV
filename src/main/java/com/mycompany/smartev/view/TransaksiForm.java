/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.smartev.view;

/**
 *
 * @author fenoz
 */

// Import yang diperlukan di atas class:
import com.mycompany.smartev.dao.ChargerDAO;
import com.mycompany.smartev.dao.KendaraanDAO;
import com.mycompany.smartev.dao.ReservasiDAO;
import com.mycompany.smartev.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TransaksiForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TransaksiForm.class.getName());

    /**
     * Creates new form TransaksiForm
     */
    
    private Pengguna userLogin;
    private final KendaraanDAO kendaraanDAO = new KendaraanDAO();
    private final ChargerDAO chargerDAO = new ChargerDAO();
    private final ReservasiDAO reservasiDAO = new ReservasiDAO();
    private List<KendaraanListrik> daftarKendaraan = new ArrayList<>();
    private List<Charger> daftarCharger = new ArrayList<>();
    private List<ReservasiPengisian> daftarTransaksi = new ArrayList<>();
    
    public TransaksiForm() {
        initComponents();
    }
    
    public TransaksiForm(Pengguna user) {
        initComponents();
        this.userLogin = user;
        setLocationRelativeTo(null);
        loadCombo();
        loadTable();
    }
    
    // Constructor khusus saat menerima pilihan dari SmartFeatureForm
    public TransaksiForm(Pengguna user, KendaraanListrik kDipilih, Charger cDipilih,
                         String socAwal, String socTarget, String metode) {
        this(user);
        txtSocAwal.setText(socAwal);
        txtSocTarget.setText(socTarget);
        cmbMetode.setSelectedItem(metode);

        for (int i = 0; i < daftarKendaraan.size(); i++) {
            if (daftarKendaraan.get(i).getIdKendaraan() == kDipilih.getIdKendaraan()) {
                cmbKendaraan.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < daftarCharger.size(); i++) {
            if (daftarCharger.get(i).getIdCharger() == cDipilih.getIdCharger()) {
                cmbCharger.setSelectedIndex(i);
                break;
            }
        }
        hitungEstimasi();
    }
    private void loadCombo() {
        try {
            if ("PELANGGAN".equalsIgnoreCase(userLogin.getRole())) {
                daftarKendaraan = kendaraanDAO.getByPengguna(userLogin.getIdPengguna());
            } else {
                daftarKendaraan = kendaraanDAO.getAll("");
            }
            cmbKendaraan.removeAllItems();
            for (KendaraanListrik k : daftarKendaraan) {
                cmbKendaraan.addItem(k.toString());
            }

            daftarCharger = chargerDAO.getAll("");
            cmbCharger.removeAllItems();
            for (Charger c : daftarCharger) {
                cmbCharger.addItem(c.toString() + " [" + c.getStatus() + "]");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal muat data: " + e.getMessage());
        }
    }
    
    private void loadTable() {
        try {
            daftarTransaksi = reservasiDAO.getAll("SEMUA", "SEMUA");
            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"Kode", "Plat", "Charger", "Energi (kWh)", "Durasi (Mnt)", "Biaya (Rp)", "Status", "Bayar", "Metode"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            for (ReservasiPengisian r : daftarTransaksi) {
                model.addRow(new Object[]{
                    r.getKodeReservasi(), r.getPlatNomor(), r.getNamaCharger(),
                    r.getEstimasiEnergiKwh(), r.getEstimasiDurasiMenit(), r.getEstimasiBiaya(),
                    r.getStatusTransaksi(), r.getStatusPembayaran(), r.getMetodeAlgoritma()
                });
            }
            tblTransaksi.setModel(model);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal muat transaksi: " + e.getMessage());
        }
    }
    
    private boolean hitungEstimasi() {
        if (daftarKendaraan.isEmpty() || daftarCharger.isEmpty()) return false;
        KendaraanListrik k = daftarKendaraan.get(cmbKendaraan.getSelectedIndex());
        Charger c = daftarCharger.get(cmbCharger.getSelectedIndex());

        if (!c.cekKompatibilitas(k)) {
            lblEstimasi.setText("TIDAK KOMPATIBEL (" + k.getTipeKonektor() + " vs " + c.getTipeKonektor() + ")");
            return false;
        }

        double socAwal = Double.parseDouble(txtSocAwal.getText().trim());
        double socTarget = Double.parseDouble(txtSocTarget.getText().trim());
        double energi = c.hitungEnergiKwh(k, socAwal, socTarget);
        int durasi = c.hitungDurasiMenit(k, energi);
        BigDecimal biaya = c.hitungBiaya(energi);

        lblEstimasi.setText("Energi: " + energi + " kWh | Durasi: " + durasi + " mnt | Biaya: Rp " + biaya);
        return true;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblEstimasi = new javax.swing.JLabel();
        pbSimulasi = new javax.swing.JProgressBar();
        btnHitung = new javax.swing.JButton();
        btnSimpanBayar = new javax.swing.JButton();
        btnSimulasi = new javax.swing.JButton();
        btnSelesaikan = new javax.swing.JButton();
        btnKembali = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTransaksi = new javax.swing.JTable();
        cmbKendaraan = new javax.swing.JComboBox<>();
        cmbCharger = new javax.swing.JComboBox<>();
        cmbMetode = new javax.swing.JComboBox<>();
        txtSocAwal = new javax.swing.JTextField();
        txtSocTarget = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setText("Transaksi");

        jLabel2.setText("Kendaraan");

        jLabel3.setText("Charger");

        jLabel4.setText("Metode");

        jLabel5.setText("SoC Awal");

        jLabel6.setText("SoC Target");

        pbSimulasi.setStringPainted(true);

        btnHitung.setText("Hitung Estimasi");
        btnHitung.addActionListener(this::btnHitungActionPerformed);

        btnSimpanBayar.setText("Simpan & Bayar");
        btnSimpanBayar.addActionListener(this::btnSimpanBayarActionPerformed);

        btnSimulasi.setText("Simulasi Pengisian");
        btnSimulasi.addActionListener(this::btnSimulasiActionPerformed);

        btnSelesaikan.setText("Selseaikan Sesi");
        btnSelesaikan.addActionListener(this::btnSelesaikanActionPerformed);

        btnKembali.setText("Kembali");
        btnKembali.addActionListener(this::btnKembaliActionPerformed);

        tblTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblTransaksi);

        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "MANUAL", "FIRST_AVALIABLE", "MULTI_KRITERIA" }));

        txtSocAwal.setText("20");

        txtSocTarget.setText("80");
        txtSocTarget.addActionListener(this::txtSocTargetActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtSocTarget)
                            .addComponent(txtSocAwal)
                            .addComponent(cmbKendaraan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbCharger, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbMetode, 0, 403, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnKembali)
                            .addComponent(btnSelesaikan)
                            .addComponent(jLabel1)
                            .addComponent(btnSimpanBayar)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnSimulasi)
                                    .addComponent(btnHitung))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblEstimasi)
                                    .addComponent(pbSimulasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1091, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(28, 28, 28)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cmbKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(cmbCharger, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtSocAwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtSocTarget, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnSimulasi)
                            .addComponent(pbSimulasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnHitung)
                            .addComponent(lblEstimasi))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSimpanBayar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSelesaikan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnKembali)))
                .addContainerGap(242, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtSocTargetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSocTargetActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSocTargetActionPerformed

    private void btnHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungActionPerformed
        // TODO add your handling code here:
        try {
            hitungEstimasi();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Input SoC tidak valid: " + e.getMessage());
        }
    }//GEN-LAST:event_btnHitungActionPerformed

    private void btnSimpanBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanBayarActionPerformed
        // TODO add your handling code here:
        try {
            if (!hitungEstimasi()) {
                JOptionPane.showMessageDialog(this, "Charger tidak kompatibel dengan kendaraan!",
                        "Ditolak", JOptionPane.ERROR_MESSAGE);
                return;
            }
            KendaraanListrik k = daftarKendaraan.get(cmbKendaraan.getSelectedIndex());
            Charger c = daftarCharger.get(cmbCharger.getSelectedIndex());
            double socAwal = Double.parseDouble(txtSocAwal.getText().trim());
            double socTarget = Double.parseDouble(txtSocTarget.getText().trim());
            double energi = c.hitungEnergiKwh(k, socAwal, socTarget);
            int durasi = c.hitungDurasiMenit(k, energi);
            BigDecimal biaya = c.hitungBiaya(energi);

            boolean tersedia = "TERSEDIA".equalsIgnoreCase(c.getStatus());
            String statusTx = tersedia ? "MENGISI" : "ANTRIAN";
            int tunggu = tersedia ? 0 : 25;
            String kode = "RSV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));

            ReservasiPengisian r = new ReservasiPengisian(
                    0, kode, k.getIdKendaraan(), c.getIdCharger(), LocalDateTime.now(),
                    socAwal, socTarget, energi, durasi, biaya, tunggu,
                    statusTx, "LUNAS", cmbMetode.getSelectedItem().toString());

            // Potong saldo pemilik kendaraan (commit / rollback di DAO)
            reservasiDAO.simpanReservasiDenganPembayaran(r, k.getIdPengguna());
            JOptionPane.showMessageDialog(this, "Reservasi & pembayaran berhasil (" + kode + ")!");
            loadCombo();
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Transaksi dibatalkan (Rollback): " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanBayarActionPerformed

    private void btnSimulasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimulasiActionPerformed
        // TODO add your handling code here:
        btnSimulasi.setEnabled(false);
        pbSimulasi.setValue(0);

        new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i += 5) {
                    Thread.sleep(100);
                    publish(i);
                }
                return null;
            }

            @Override
            protected void process(List<Integer> chunks) {
                pbSimulasi.setValue(chunks.get(chunks.size() - 1));
            }

            @Override
            protected void done() {
                btnSimulasi.setEnabled(true);
                JOptionPane.showMessageDialog(TransaksiForm.this, "Simulasi pengisian baterai selesai 100%!");
            }
        }.execute();
    }//GEN-LAST:event_btnSimulasiActionPerformed

    private void btnSelesaikanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelesaikanActionPerformed
        // TODO add your handling code here:
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi yang sedang MENGISI di tabel!");
            return;
        }
        ReservasiPengisian r = daftarTransaksi.get(row);
        try {
            reservasiDAO.selesaikanPengisian(r.getIdReservasi(), r.getIdCharger());
            JOptionPane.showMessageDialog(this, "Sesi pengisian selesai, charger kembali TERSEDIA.");
            loadCombo();
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyelesaikan sesi: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSelesaikanActionPerformed

    private void btnKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliActionPerformed
        // TODO add your handling code here:
        new DashboardForm(userLogin).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnKembaliActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TransaksiForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHitung;
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton btnSelesaikan;
    private javax.swing.JButton btnSimpanBayar;
    private javax.swing.JButton btnSimulasi;
    private javax.swing.JComboBox<String> cmbCharger;
    private javax.swing.JComboBox<String> cmbKendaraan;
    private javax.swing.JComboBox<String> cmbMetode;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEstimasi;
    private javax.swing.JProgressBar pbSimulasi;
    private javax.swing.JTable tblTransaksi;
    private javax.swing.JTextField txtSocAwal;
    private javax.swing.JTextField txtSocTarget;
    // End of variables declaration//GEN-END:variables
}
