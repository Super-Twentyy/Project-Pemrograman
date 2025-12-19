package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import view.PesanDialog;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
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
public class Pekerjaan {
    private String kodePekerjaan, namaPekerjaan;
    private int jumlahTugas;
    private String pesan;
    private Object[][] list;
    private final Koneksi koneksi = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    // Getters and Setters
    public String getKodePekerjaan() {
        return kodePekerjaan;
    }

    public void setKodePekerjaan(String kodePekerjaan) {
        this.kodePekerjaan = kodePekerjaan;
    }

    public String getNamaPekerjaan() {
        return namaPekerjaan;
    }

    public void setNamaPekerjaan(String namaPekerjaan) {
        this.namaPekerjaan = namaPekerjaan;
    }

    public int getJumlahTugas() {
        return jumlahTugas;
    }

    public void setJumlahTugas(int jumlahTugas) {
        this.jumlahTugas = jumlahTugas;
    }

    public String getPesan() {
        return pesan;
    }

    public Object[][] getList() {
        return list;
    }

    public void setList(Object[][] list) {
        this.list = list;
    }

    // Method to save Pekerjaan data using PreparedStatement
    public boolean simpan() {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            boolean simpan = false;
            
            try (PreparedStatement preparedStatementCheck = connection.prepareStatement("SELECT * FROM tbpekerjaan WHERE kodepekerjaan=?")) {
                preparedStatementCheck.setString(1, kodePekerjaan);
                ResultSet rset = preparedStatementCheck.executeQuery();

                if (rset.next()) { // Data sudah ada
                    if (pesanDialog.tampilkanPilihan("Kode pekerjaan sudah ada\nApakah data diperbaharui?",
                            "Konfirmasi", new Object[]{"Ya", "Tidak"}) == 0) {
                        simpan = true;
                        String sqlUpdate = "UPDATE tbpekerjaan SET namapekerjaan=?, jumlahtugas=? WHERE kodepekerjaan=?";
                        try (PreparedStatement preparedStatementUpdate = connection.prepareStatement(sqlUpdate)) {
                            preparedStatementUpdate.setString(1, namaPekerjaan);
                            preparedStatementUpdate.setInt(2, jumlahTugas);
                            preparedStatementUpdate.setString(3, kodePekerjaan);
                            if (preparedStatementUpdate.executeUpdate() < 1) {
                                adaKesalahan = true;
                                pesan = "Gagal memperbaharui data pekerjaan";
                            }
                        }
                    }
                } else { // Data belum ada, lakukan insert
                    simpan = true;
                    String sqlInsert = "INSERT INTO tbpekerjaan (kodepekerjaan, namapekerjaan, jumlahtugas) VALUES (?,?,?)";
                    try (PreparedStatement preparedStatementInsert = connection.prepareStatement(sqlInsert)) {
                        preparedStatementInsert.setString(1, kodePekerjaan);
                        preparedStatementInsert.setString(2, namaPekerjaan);
                        preparedStatementInsert.setInt(3, jumlahTugas);
                        if (preparedStatementInsert.executeUpdate() < 1) {
                            adaKesalahan = true;
                            pesan = "Gagal menyimpan data pekerjaan";
                        }
                    }
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat melakukan operasi database\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Method to read Pekerjaan data based on kodePekerjaan using PreparedStatement
    public boolean baca(String kodePekerjaan) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            String sql = "SELECT * FROM tbpekerjaan WHERE kodepekerjaan=?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, kodePekerjaan);
                ResultSet rset = preparedStatement.executeQuery();

                if (rset.next()) {
                    this.kodePekerjaan = rset.getString("kodepekerjaan");
                    this.namaPekerjaan = rset.getString("namapekerjaan");
                    this.jumlahTugas = rset.getInt("jumlahtugas");
                } else {
                    adaKesalahan = true;
                    pesan = "Kode pekerjaan \"" + kodePekerjaan + "\" tidak ditemukan";
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbpekerjaan\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Method to read all Pekerjaan data (FIXED)
    public boolean bacaData() {
        boolean adaKesalahan = false;
        Connection connection;
        list = new Object[0][0];

        if ((connection = koneksi.getConnection()) != null) {
            String sql = "SELECT kodepekerjaan, namapekerjaan FROM tbpekerjaan";
            
            try (PreparedStatement preparedStatement = connection.prepareStatement(sql,
                                                                                ResultSet.TYPE_SCROLL_INSENSITIVE,
                                                                                ResultSet.CONCUR_READ_ONLY)) {
                ResultSet rset = preparedStatement.executeQuery();

                rset.last();
                list = new Object[rset.getRow()][2];

                if (rset.getRow() > 0) {
                    rset.beforeFirst();
                    int i = 0;
                    while (rset.next()) {
                        list[i] = new Object[]{
                            rset.getString("kodepekerjaan"),
                            rset.getString("namapekerjaan")
                        };
                        i++;
                    }
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbpekerjaan\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }

    // Method to delete Pekerjaan data based on kodePekerjaan using PreparedStatement
    public boolean hapus(String kodePekerjaan) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            String sql = "DELETE FROM tbpekerjaan WHERE kodepekerjaan=?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, kodePekerjaan);
                int jumlahHapus = preparedStatement.executeUpdate();

                if (jumlahHapus < 1) {
                    pesan = "Kode pekerjaan tidak ditemukan";
                    adaKesalahan = true;
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbpekerjaan\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }
// GANTI SELURUH METHOD ANDA DENGAN INI
public void cetakLaporan() {
    Connection connection = null;
    InputStream is = null;
    String pathResource = "/report/laporanpekerjaan.jasper"; // Path yang kita targetkan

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