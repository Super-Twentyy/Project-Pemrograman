package com.unpam.model;

import java.sql.Connection;
import java.sql.PreparedStatement; 
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList; 
import java.util.List;     
import com.unpam.view.PesanDialog;

/**
 *
 * @author risky
 */
public class Pekerjaan {

    private String kodePekerjaan, namaPekerjaan;
    private int jumlahTugas;
    private String pesan;
    private Object[][] list; // Variabel untuk menampung daftar pekerjaan
    private final Koneksi koneksi = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    // --- Getters and Setters (Dibiarkan Sesuai Kode Asli Anda) ---
    public String getKodePekerjaan() { return kodePekerjaan; }
    public void setKodePekerjaan(String kodePekerjaan) { this.kodePekerjaan = kodePekerjaan; }
    public String getNamaPekerjaan() { return namaPekerjaan; }
    public void setNamaPekerjaan(String namaPekerjaan) { this.namaPekerjaan = namaPekerjaan; }
    public int getJumlahTugas() { return jumlahTugas; }
    public void setJumlahTugas(int jumlahTugas) { this.jumlahTugas = jumlahTugas; }
    public String getPesan() { return pesan; }
    public Object[][] getList() { return list; }
    public void setList(Object[][] list) { this.list = list; }
    // -------------------------------------------------------------

    // Metode Baca Satu Data berdasarkan Kode (Kode Asli Anda)
    public boolean baca(String kodePekerjaan) {
        boolean ditemukan = false;
        Connection connection;
        
        if ((connection = koneksi.getConnection()) != null) {
            PreparedStatement preparedStatement = null;
            ResultSet rset = null;
            try {
                String SQLStatemen = "SELECT * FROM tbpekerjaan WHERE kodepekerjaan = ?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, kodePekerjaan);
                rset = preparedStatement.executeQuery();

                if (rset.next()) {
                    this.kodePekerjaan = rset.getString("kodepekerjaan");
                    this.namaPekerjaan = rset.getString("namapekerjaan");
                    this.jumlahTugas = rset.getInt(3); // Asumsi kolom ketiga adalah jumlahTugas
                    ditemukan = true;
                }
            } catch (SQLException ex) {
                pesan = "Gagal membaca data pekerjaan: " + ex;
            } finally {
                try { if (rset != null) rset.close(); } catch (Exception e) {}
                try { if (preparedStatement != null) preparedStatement.close(); } catch (Exception e) {}
                try { if (connection != null) connection.close(); } catch (Exception e) {}
            }
        } else {
             pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return ditemukan;
    }

    // Metode Hapus Data (Kode Asli Anda)
    public boolean hapus(String kodePekerjaan) {
        // ... (Logika hapus data)
        boolean berhasil = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            PreparedStatement preparedStatement = null;
            try {
                String SQLStatemen = "DELETE FROM tbpekerjaan WHERE kodepekerjaan = ?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, kodePekerjaan);
                
                int jumlahHapus = preparedStatement.executeUpdate();
                if (jumlahHapus > 0) {
                    berhasil = true;
                }
            } catch (SQLException ex) {
                pesan = "Gagal menghapus data pekerjaan: " + ex;
            } finally {
                try { if (preparedStatement != null) preparedStatement.close(); } catch (Exception e) {}
                try { if (connection != null) connection.close(); } catch (Exception e) {}
            }
        } else {
             pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return berhasil;
    }

    // --- Metode Baca Data List (TELAH DIPERBAIKI) ---
    /**
     * Mengambil daftar pekerjaan dari database dan menyimpannya ke variabel 'list'.
     * @return true jika berhasil, false jika gagal.
     */
    public boolean bacaData(int mulai, int jumlah) {
        boolean adaKesalahan = false;
        Connection connection;
        list = new Object[0][0];

        if ((connection = koneksi.getConnection()) != null) {
            String SQLStatemen;
            Statement sta = null; // Inisialisasi
            ResultSet rset = null; // Inisialisasi

            try {
                // Query mengambil 3 kolom: kodepekerjaan, namapekerjaan, dan jumlahTugas
                SQLStatemen = "select kodepekerjaan, namapekerjaan, jumlahtugas from tbpekerjaan"
                        + " limit " + mulai + "," + jumlah;
                sta = connection.createStatement();
                rset = sta.executeQuery(SQLStatemen);
                
                // --- LOGIKA PENGISIAN ARRAY list (Object[][]) DIMULAI DI SINI ---
                
                List<Object[]> tempList = new ArrayList<>();
                int kolom = rset.getMetaData().getColumnCount(); // Harus 3 (Kode, Nama, Jumlah Tugas)

                while (rset.next()) {
                    Object[] dataBaris = new Object[kolom];
                    // Mengambil data berdasarkan nama kolom
                    dataBaris[0] = rset.getString("kodepekerjaan"); // Index 0
                    dataBaris[1] = rset.getString("namapekerjaan"); // Index 1
                    dataBaris[2] = rset.getInt("jumlahtugas");      // Index 2 (Pastikan nama kolom 'jumlahtugas' benar)
                    tempList.add(dataBaris);
                }

                // Konversi List ke Object[][] untuk mengisi variabel 'list'
                list = tempList.toArray(new Object[0][kolom]);
                
                // --- AKHIR LOGIKA PENGISIAN DATA ---
                
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Gagal membaca data\n" + ex;
            } finally {
                 try { if (rset != null) rset.close(); } catch (Exception e) {}
                 try { if (sta != null) sta.close(); } catch (Exception e) {}
                 try { if (connection != null) connection.close(); } catch (Exception e) {}
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Metode Simpan (Kode Asli Anda)
    public boolean simpan() {
        // ... (Logika simpan data)
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            int jumlahSimpan = 0;
            boolean simpan = false;
            Statement sta = null;
            String SQLStatemen = "";

            try {
                simpan = true;
                // Perhatian: Penggunaan Statement untuk INSERT rentan terhadap SQL Injection. 
                // Disarankan menggunakan PreparedStatement seperti di method hapus/baca.
                SQLStatemen = "insert into tbpekerjaan values ('" + kodePekerjaan + "','" + namaPekerjaan + "','" + jumlahTugas + "')";

                sta = connection.createStatement();
                jumlahSimpan = sta.executeUpdate(SQLStatemen);

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Gagal menyimpan data pekerjaan " + ex;
            }

            if (simpan) {
                if (jumlahSimpan < 1) {
                    adaKesalahan = true;
                    pesan = "Gagal menyimpan data pekerjaan";
                }
            }
            try { if (sta != null) sta.close(); } catch (Exception e) {} // Tutup Statement
            try { connection.close(); } catch (Exception e) {} // Menutup koneksi
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }
    // Tambahkan method ini di dalam class Pekerjaan (Pekerjaan.java)
    public boolean ubah() {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            int jumlahSimpan = 0;
            boolean simpan = false;
            String SQLStatemen = "";
            PreparedStatement preparedStatement = null;

            try {
                simpan = true;
                // Query Update: Mengubah nama dan jumlah tugas berdasarkan Kode Pekerjaan
                SQLStatemen = "update tbpekerjaan set namapekerjaan=?, jumlahtugas=? where kodepekerjaan=?";

                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, namaPekerjaan);
                preparedStatement.setInt(2, jumlahTugas);
                preparedStatement.setString(3, kodePekerjaan); // Kunci pencarian (WHERE)

                jumlahSimpan = preparedStatement.executeUpdate();

                if (simpan) {
                    if (jumlahSimpan < 1) {
                        adaKesalahan = true;
                        pesan = "Gagal mengubah data pekerjaan";
                    }
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbpekerjaan\n" + ex + "\n" + SQLStatemen;
            } finally {
                try { if (preparedStatement != null) preparedStatement.close(); } catch (Exception e) {}
                try { if (connection != null) connection.close(); } catch (Exception e) {}
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }
}