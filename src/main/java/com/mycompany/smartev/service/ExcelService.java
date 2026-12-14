/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartev.service;

/**
 *
 * @author fenoz
 */
import com.mycompany.smartev.model.KendaraanListrik;
import com.mycompany.smartev.model.ReservasiPengisian;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelService {

    public void exportLaporanReservasi(List<ReservasiPengisian> list, File outputFile) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Laporan SmartEV");

            String[] headers = {"Kode Reservasi", "Plat Nomor", "Charger", "Waktu",
                "Energi (kWh)", "Durasi (Mnt)", "Biaya (Rp)", "Status", "Pembayaran", "Metode"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (ReservasiPengisian r : list) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.getKodeReservasi());
                row.createCell(1).setCellValue(r.getPlatNomor());
                row.createCell(2).setCellValue(r.getNamaCharger());
                row.createCell(3).setCellValue(r.getWaktuReservasi().toString());
                row.createCell(4).setCellValue(r.getEstimasiEnergiKwh());
                row.createCell(5).setCellValue(r.getEstimasiDurasiMenit());
                row.createCell(6).setCellValue(r.getEstimasiBiaya().doubleValue());
                row.createCell(7).setCellValue(r.getStatusTransaksi());
                row.createCell(8).setCellValue(r.getStatusPembayaran());
                row.createCell(9).setCellValue(r.getMetodeAlgoritma());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                wb.write(fos);
            }
        }
    }

    public List<KendaraanListrik> importKendaraanDariExcel(File inputFile) throws IOException {
        List<KendaraanListrik> hasil = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(inputFile);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter(java.util.Locale.US);

            // Mulai baris 1 (baris 0 adalah header)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String idPenggunaStr = fmt.formatCellValue(row.getCell(0)).trim();
                String plat = fmt.formatCellValue(row.getCell(1)).trim();
                String merk = fmt.formatCellValue(row.getCell(2)).trim();
                String kapStr = fmt.formatCellValue(row.getCell(3)).trim();
                String konektor = fmt.formatCellValue(row.getCell(4)).trim().toUpperCase();
                String dayaStr = fmt.formatCellValue(row.getCell(5)).trim();

                if (plat.isEmpty() || merk.isEmpty()) continue;
                if (!konektor.equals("TYPE_2") && !konektor.equals("CCS2") && !konektor.equals("CHADEMO")) {
                    throw new IllegalArgumentException("Baris " + (i + 1) + ": tipe konektor tidak valid (" + konektor + ")");
                }

                hasil.add(new KendaraanListrik(
                    0,
                    Integer.parseInt(idPenggunaStr),
                    plat,
                    merk,
                    Double.parseDouble(kapStr),
                    konektor,
                    Double.parseDouble(dayaStr)
                ));
            }
        }
        return hasil;
    }
}
