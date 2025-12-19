/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;




/**
 *
 * @author risky
 */
public class Gaji {
    private String ktp;
    private String pesan;
    private Object[][] listGaji;
    private final Koneksi koneksi = new Koneksi();

    // Getters and Setters
    public String getKtp() {
        return ktp;
    }

    public void setKtp(String ktp) {
        this.ktp = ktp;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public Object[][] getListGaji() {
        return listGaji;
    }

    public void setListGaji(Object[][] listGaji) {
        this.listGaji = listGaji;
    }

    // Method to save Gaji data
 // Di dalam file: Gaji.java

public boolean simpan() {
    boolean adaKesalahan = true; // <-- GANTI JADI TRUE secara default
    Connection connection;

    if ((connection = koneksi.getConnection()) != null) {
        int jumlahSimpan = 0;
        String SQLStatemen;
        PreparedStatement preparedStatement;

        try {
            // Hapus data lama
            SQLStatemen = "delete from tbgaji where ktp=?";
            preparedStatement = connection.prepareStatement(SQLStatemen);
            preparedStatement.setString(1, ktp);
            preparedStatement.executeUpdate();

            // Loop untuk insert data baru
            for (Object[] recGaji : listGaji) {
                // Periksa apakah ada data untuk disimpan
                if (recGaji[0] != null && !recGaji[0].toString().isEmpty()) {
                    SQLStatemen = "insert into tbgaji(ktp, kodepekerjaan, gajibersih, gajikotor, tunjangan) values (?,?,?,?,?)";
                    preparedStatement = connection.prepareStatement(SQLStatemen);
                    
                    preparedStatement.setString(1, ktp);
                    
                    // Gunakan tipe data yang sesuai
                    preparedStatement.setString(2, recGaji[0].toString()); // kodepekerjaan (String)
                    preparedStatement.setDouble(3, (Double) recGaji[1]); // gajibersih (Double)
                    preparedStatement.setDouble(4, (Double) recGaji[2]); // gajikotor (Double)
                    preparedStatement.setDouble(5, (Double) recGaji[3]); // tunjangan (Double)

                    jumlahSimpan += preparedStatement.executeUpdate();
                }
            }

            // Cek status sukses
            if (jumlahSimpan > 0) {
                adaKesalahan = false; // Sukses jika ada baris yang disimpan
            } else if (listGaji.length == 0) {
                adaKesalahan = false; // Dianggap sukses juga jika tujuannya memang menghapus semua (listGaji kosong)
            } else {
                pesan = "Tidak ada data valid yang berhasil disimpan.";
                // adaKesalahan tetap true
            }

        } catch (SQLException ex) {
            adaKesalahan = true; // Pastikan ini diset ke true jika ada error SQL
            pesan = "Error Database: " + ex.getMessage();
            ex.printStackTrace(); // Penting untuk debugging
        }
        // Jangan lupa menutup koneksi
        // koneksi.close(); // Sebaiknya tambahkan ini di blok finally
    } else {
        adaKesalahan = true;
        pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
    }

    return !adaKesalahan; // Akan return true HANYA jika tidak ada kesalahan
}

    // Method to read Gaji data for a specific KTP
    // Di dalam file: Gaji.java

// GANTI SELURUH METHOD LAMA ANDA DENGAN YANG INI
public boolean baca(String ktp) {
    boolean adaKesalahan = false;
    Connection connection;
    
    // Gunakan ArrayList untuk menampung data sementara. Ini lebih fleksibel.
    java.util.ArrayList<Object[]> listDataGaji = new java.util.ArrayList<>();

    if ((connection = koneksi.getConnection()) != null) {
        String SQLStatemen;
        PreparedStatement preparedStatement;
        ResultSet rset;

        try {
            SQLStatemen = "select * from tbgaji where ktp=?";
            
            preparedStatement = connection.prepareStatement(SQLStatemen);
            preparedStatement.setString(1, ktp);
            rset = preparedStatement.executeQuery();

            // Loop while(rset.next()) adalah cara yang paling aman.
            // Loop ini tidak akan pernah berjalan jika tidak ada data, sehingga tidak akan ada error.
            while (rset.next()) {
                listDataGaji.add(new Object[]{
                    rset.getString("kodepekerjaan"),
                    rset.getObject("gajibersih"),
                    rset.getObject("gajikotor"),
                    rset.getObject("tunjangan")
                });
            }

            // Konversi ArrayList ke array 2D
            listGaji = new Object[listDataGaji.size()][4];
            for (int i = 0; i < listDataGaji.size(); i++) {
                listGaji[i] = listDataGaji.get(i);
            }
            
            preparedStatement.close();
            rset.close();
            connection.close();
        } catch (SQLException ex) {
            adaKesalahan = true;
            pesan = "Error membaca data gaji: " + ex.getMessage();
            ex.printStackTrace(); // Penting untuk melihat detail error di konsol
        }
    } else {
        adaKesalahan = true;
        pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
    }

    return !adaKesalahan;
}

    // Method to print Gaji report based on ruang
    public boolean cetakLaporan(int ruang) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            String SQLStatement;
            Statement statement;
            ResultSet resultSet = null;

            try {
                SQLStatement = " SELECT tbkaryawan.`ktp` AS tbkaryawan_ktp, "
                        + " tbkaryawan.`nama` AS tbkaryawan_nama, "
                        + " tbkaryawan.`ruang` AS tbkaryawan_ruang, "
                        + " tbpekerjaan.`kodepekerjaan` AS tbpekerjaan_kodepekerjaan, "
                        + " tbpekerjaan.`namapekerjaan` AS tbpekerjaan_namapekerjaan, "
                        + " tbpekerjaan.`jumlahtugas` AS tbpekerjaan_jumlahtugas, "
                        + " tbgaji.`ktp` AS tbgaji_ktp, "
                        + " tbgaji.`kodepekerjaan` AS tbgaji_kodepekerjaan, "
                        + " tbgaji.`gajibersih` AS tbgaji_gajibersih, "
                        + " tbgaji.`gajikotor` AS tbgaji_gajikotor, "
                        + " tbgaji.`tunjangan` AS tbgaji_tunjangan, "
                        + " round((tbgaji.`gajibersih` + tbgaji.`gajikotor` + tbgaji.`tunjangan`) / 3, 2) AS tbgaji_gajipokok, "
                        + " (if((tbgaji.`gajibersih` + tbgaji.`gajikotor` + tbgaji.`tunjangan`) / 3 >= 5000000, 'A', "
                        + " if((tbgaji.`gajibersih` + tbgaji.`gajikotor` + tbgaji.`tunjangan`) / 3 >= 4000000, 'B', "
                        + " if((tbgaji.`gajibersih` + tbgaji.`gajikotor` + tbgaji.`tunjangan`) / 3 >= 3000000, 'C', "
                        + " if((tbgaji.`gajibersih` + tbgaji.`gajikotor` + tbgaji.`tunjangan`) / 3 >= 2000000, 'D', 'E'))))) AS tbgaji_gajihuruf, "
                        + " (if((tbgaji.`gajibersih` + tbgaji.`gajikotor` + tbgaji.`tunjangan`) / 3 >= 1000000, 'UMR', 'Tidak UMR')) AS tbgaji_status "
                        + " FROM `tbkaryawan` tbkaryawan "
                        + " INNER JOIN `tbgaji` tbgaji ON tbkaryawan.`ktp` = tbgaji.`ktp` "
                        + " INNER JOIN `tbpekerjaan` tbpekerjaan ON tbgaji.`kodepekerjaan` = tbpekerjaan.`kodepekerjaan` ";

                if (ruang != 0) {
                    SQLStatement = SQLStatement + " where tbkaryawan.`ruang`=" + ruang;
                }
                SQLStatement = SQLStatement + " ORDER BY tbkaryawan.`ruang` ASC, tbkaryawan.`ktp` ASC";
                statement = connection.createStatement();
                resultSet = statement.executeQuery(SQLStatement);
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membaca data\n" + ex;
            }

        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }
// GANTI SELURUH METHOD ANDA DENGAN INI
// GANTI SELURUH METHOD LAMA DENGAN INI
public void cetakLaporan() {
    Connection connection = null;
    InputStream is = null;
    String pathResource = "/report/laporangaji.jasper"; // Path yang kita targetkan

    try {
        // --- TAHAP 1: Cek Koneksi ---
        connection = koneksi.getConnection();
        if (connection == null) {
            JOptionPane.showMessageDialog(null, "DEBUG: Gagal di TAHAP 1: Koneksi database null.");
            return;
        }
        if (connection.isClosed()) {
            JOptionPane.showMessageDialog(null, "DEBUG: Gagal di TAHAP 1: Koneksi database sudah tertutup.");
            return;
        }
        // Jika Anda ingin yakin, uncomment baris di bawah
        // JOptionPane.showMessageDialog(null, "DEBUG: Lolos TAHAP 1: Koneksi OK.");


        // --- TAHAP 2: Muat File Resource .jasper ---
        is = getClass().getResourceAsStream(pathResource);

        if (is == null) {
            // Jika cara pertama gagal, coba cara kedua (lebih kuat)
            // Menghapus '/' di depan untuk classloader ini
            String pathForClassLoader = pathResource.substring(1); 
            is = Thread.currentThread().getContextClassLoader().getResourceAsStream(pathForClassLoader);
        }

        // Jika DUA cara di atas MASIH gagal, maka file itu benar-benar tidak ditemukan
        if (is == null) {
            JOptionPane.showMessageDialog(null, "DEBUG: Gagal di TAHAP 2: getResourceAsStream() mengembalikan null.\n"
                    + "Path yang dicari: " + pathResource + "\n"
                    + "Pastikan file ada di /report/laporangaji.jasper (PERIKSA HURUF BESAR/KECIL!)");
            return;
        }
        // JOptionPane.showMessageDialog(null, "DEBUG: Lolos TAHAP 2: File .jasper ditemukan.");


        // --- TAHAP 3: Isi Laporan ---
        // Ini adalah tempat JRException (Error Jasper) sering terjadi
        // Misalnya: field tidak cocok, versi jasper tidak cocok, dll.
        JasperPrint jasperPrint = JasperFillManager.fillReport(is, new HashMap(), connection);
        
        if (jasperPrint == null) {
            JOptionPane.showMessageDialog(null, "DEBUG: Gagal di TAHAP 3: fillReport() mengembalikan null (tidak ada error, tapi print kosong).");
            return;
        }
        // JOptionPane.showMessageDialog(null, "DEBUG: Lolos TAHAP 3: Laporan berhasil diisi.");


        // --- TAHAP 4: Tampilkan Laporan ---
        JasperViewer.viewReport(jasperPrint, false);

    } catch (java.sql.SQLException sqlEx) {
        // Error spesifik jika ada masalah dengan KONEKSI atau QUERY di dalam laporan
        JOptionPane.showMessageDialog(null, "DEBUG: ERROR SQL!\n" + sqlEx.getMessage());
        sqlEx.printStackTrace();
    
    } catch (net.sf.jasperreports.engine.JRException jrEx) {
        // Error spesifik dari JasperReports
        // Paling umum: "Field not found...", "Error filling report"
        JOptionPane.showMessageDialog(null, "DEBUG: ERROR JASPERREPORTS (JRException)!\n" + jrEx.getMessage());
        jrEx.printStackTrace();
    
    } catch (java.lang.NullPointerException npe) {
        // Menangkap NPE, yang sering terjadi jika 'is' atau 'connection' null
        JOptionPane.showMessageDialog(null, "DEBUG: ERROR NULL POINTER!\n" + npe.getMessage());
        npe.printStackTrace();

    } catch (Exception e) {
        // Menangkap semua error lain yang tidak terduga
        JOptionPane.showMessageDialog(null, "DEBUG: ERROR UMUM (Exception)!\n" + e.getMessage());
        e.printStackTrace();
    
    } finally {
        // Selalu coba tutup resource Anda untuk menghindari memory leak
        try {
            if (is != null) is.close();
            // Kita biarkan JasperFillManager yang menutup koneksi, atau tutup di sini jika perlu
            // if (connection != null && !connection.isClosed()) connection.close();
        } catch (Exception ex) {
            // Abaikan error saat menutup
        }
    }
}
}


