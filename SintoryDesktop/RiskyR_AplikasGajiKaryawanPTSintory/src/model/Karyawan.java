/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
public class Karyawan {
    private String ktp, nama, password;
    private int ruang;
    private String pesan;
    private Object[][] list;
    private final Koneksi koneksi = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    // Getters and Setters
    public String getKtp() {
        return ktp;
    }

    public void setKtp(String ktp) {
        this.ktp = ktp;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getRuang() {
        return ruang;
    }

    public void setRuang(int ruang) {
        this.ruang = ruang;
    }

    public String getPesan() {
        return pesan;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Object[][] getList() {
        return list;
    }

    public void setList(Object[][] list) {
        this.list = list;
    }

    // Method to save Karyawan data
    public boolean simpan() {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            int jumlahSimpan = 0;
            boolean simpan = false;
            String SQLStatemen = "";
            PreparedStatement preparedStatement;
            ResultSet rset;

            try {
                SQLStatemen = "select * from tbkaryawan where ktp=?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);
                rset = preparedStatement.executeQuery();
                rset.next();

                if (rset.getRow() > 0) {
                    if (pesanDialog.tampilkanPilihan("KTP sudah ada\nApakah data diperbaharui?", 
                            "Konfirmasi", new Object[]{"Ya", "Tidak"}) == 0) {
                        simpan = true;
                        SQLStatemen = "update tbkaryawan set nama=?, ruang=?, password=? where ktp=?";
                        preparedStatement = connection.prepareStatement(SQLStatemen);
                        preparedStatement.setString(1, nama);
                        preparedStatement.setInt(2, ruang);
                        preparedStatement.setString(3, password);
                        preparedStatement.setString(4, ktp);
                        jumlahSimpan = preparedStatement.executeUpdate();
                    }
                } else {
                    simpan = true;
                    SQLStatemen = "insert into tbkaryawan(ktp, nama, ruang, password) values(?,?,?,?)";
                    preparedStatement = connection.prepareStatement(SQLStatemen);
                    preparedStatement.setString(1, ktp);
                    preparedStatement.setString(2, nama);
                    preparedStatement.setInt(3, ruang);
                    preparedStatement.setString(4, password);
                    jumlahSimpan = preparedStatement.executeUpdate();
                }

                if (simpan) {
                    if (jumlahSimpan < 1) {
                        adaKesalahan = true;
                        pesan = "Gagal menyimpan data karyawan";
                    }
                }

                preparedStatement.close();
                rset.close();
                connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex + "\n" + SQLStatemen;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Method to read Karyawan data based on KTP
    public boolean baca(String ktp) {
        boolean adaKesalahan = false;
        Connection connection;

        this.ktp = "";
        this.nama = "";
        this.ruang = 0;
        this.password = "";

        if ((connection = koneksi.getConnection()) != null) {
            PreparedStatement preparedStatement;
            ResultSet rset;

            try {
                String SQLStatemen = "select * from tbkaryawan where ktp=?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);
                rset = preparedStatement.executeQuery();
                rset.next();

                if (rset.getRow() > 0) {
                    this.ktp = rset.getString("ktp");
                    this.nama = rset.getString("nama");
                    this.ruang = rset.getInt("ruang");
                    this.password = rset.getString("password");
                } else {
                    adaKesalahan = true;
                    pesan = "KTP \"" + ktp + "\" tidak ditemukan";
                }

                preparedStatement.close();
                rset.close();
                connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Method to read all Karyawan data
    public boolean bacaData() {
    boolean adaKesalahan = false;
    Connection connection;
    list = new Object[0][0];

    if ((connection = koneksi.getConnection()) != null) {
        String SQLStatemen;
        PreparedStatement preparedStatement;
        ResultSet rset;

        try {
            SQLStatemen = "select ktp, nama from tbkaryawan";
            
            // ==================== PERUBAHAN DI SINI ====================
            preparedStatement = connection.prepareStatement(SQLStatemen, 
                                                            ResultSet.TYPE_SCROLL_INSENSITIVE, 
                                                            ResultSet.CONCUR_READ_ONLY);
            // ==========================================================
            
            rset = preparedStatement.executeQuery();
            
            // Kode di bawah ini sekarang akan berjalan tanpa error
            rset.last();
            list = new Object[rset.getRow()][2];

            if (rset.getRow() > 0) {
                rset.beforeFirst(); // Lebih aman menggunakan beforeFirst() daripada first() sebelum loop
                int i = 0;
                while (rset.next()) { // Loop dengan rset.next() lebih standar
                    list[i] = new Object[]{rset.getString("ktp"), rset.getString("nama")};
                    i++;
                }
            }

            preparedStatement.close();
            rset.close();
            connection.close();
        } catch (SQLException ex) {
            adaKesalahan = true;
            pesan = "Tidak dapat membaca data\n" + ex.getMessage();
        }
    } else {
        adaKesalahan = true;
        pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
    }

    return !adaKesalahan;
}

    // Method to delete Karyawan by KTP
    public boolean hapus(String ktp) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            int jumlahHapus;
            String SQLStatemen;
            PreparedStatement preparedStatement;

            try {
                SQLStatemen = "delete from tbkaryawan where ktp=?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);
                jumlahHapus = preparedStatement.executeUpdate();

                if (jumlahHapus < 1) {
                    pesan = "Data karyawan dengan KTP " + ktp + " tidak ditemukan";
                    adaKesalahan = true;
                }

                preparedStatement.close();
                connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex;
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
    String pathResource = "/report/laporankaryawan.jasper"; // Path yang kita targetkan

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
