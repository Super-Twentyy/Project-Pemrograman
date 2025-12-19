package com.unpam.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList; 
import java.util.List;     
import com.unpam.view.PesanDialog; 

/**
 *
 * @author risky
 */
public class Karyawan {

    private String ktp, nama, password;
    private int ruang;
    private String pesan;
    private Object[][] list; // Variabel untuk menampung daftar karyawan
    
    // Asumsi Koneksi dan PesanDialog sudah diinisialisasi dengan benar
    private final Koneksi koneksi = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    // --- Getters and Setters (Kode Asli Anda) ---
    public String getKtp() { return ktp; }
    public void setKtp(String ktp) { this.ktp = ktp; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public int getRuang() { return ruang; }
    public void setRuang(int ruang) { this.ruang = ruang; }
    public String getPesan() { return pesan; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Object[][] getList() { return list; }
    public void setList(Object[][] list) { this.list = list; }
    // ---------------------------------------------
    
    // Metode Baca Satu Data berdasarkan KTP (Kode Asli Anda)
    public boolean baca(String ktp) {
        boolean ditemukan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            PreparedStatement preparedStatement = null;
            ResultSet rset = null;
            try {
                String SQLStatemen = "SELECT * FROM tbkaryawan WHERE ktp = ?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);
                rset = preparedStatement.executeQuery();

                if (rset.next()) {
                    this.ktp = rset.getString("ktp");
                    this.nama = rset.getString("nama");
                    this.ruang = rset.getInt("ruang");
                    this.password = rset.getString("password");
                    ditemukan = true;
                }
            } catch (SQLException ex) {
                pesan = "Gagal membaca data karyawan: " + ex;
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

    // Metode Baca Data List (TELAH DIPERBAIKI)
    /**
     * Mengambil daftar karyawan dari database dan menyimpannya ke variabel 'list'.
     * Digunakan untuk menampilkan daftar di pop-up JSP.
     */
    public boolean bacaData(int mulai, int jumlah) {
        boolean adaKesalahan = false;
        Connection connection;
        list = new Object[0][0]; // Inisialisasi awal

        if ((connection = koneksi.getConnection()) != null) {
            String SQLStatemen;
            PreparedStatement preparedStatement = null;
            ResultSet rset = null;

            try {
                // Query mengambil KTP dan Nama dengan LIMIT (digunakan untuk pagination)
                SQLStatemen = "select ktp, nama from tbkaryawan limit ?, ?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setInt(1, mulai);
                preparedStatement.setInt(2, jumlah);
                rset = preparedStatement.executeQuery();
                
                // --- LOGIKA PENGISIAN ARRAY list (Object[][]) DITAMBAHKAN DI SINI ---
                
                // 1. Siapkan List sementara untuk menampung data
                List<Object[]> tempList = new ArrayList<>();
                int kolom = rset.getMetaData().getColumnCount(); // Harus 2 (ktp, nama)

                // 2. Loop melalui hasil query dan simpan ke List
                while (rset.next()) {
                    Object[] dataBaris = new Object[kolom];
                    // Mengambil data berdasarkan nama kolom
                    dataBaris[0] = rset.getString("ktp");
                    dataBaris[1] = rset.getString("nama");
                    tempList.add(dataBaris);
                }

                // 3. Konversi List ke Object[][] untuk mengisi variabel 'list'
                list = tempList.toArray(new Object[0][kolom]);

                // --- AKHIR LOGIKA PENGISIAN DATA ---

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Gagal membaca data\n" + ex;
            } finally {
                 try { if (rset != null) rset.close(); } catch (Exception e) {}
                 try { if (preparedStatement != null) preparedStatement.close(); } catch (Exception e) {}
                 try { if (connection != null) connection.close(); } catch (Exception e) {}
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }
    
    // Metode Hapus Data (Kode Asli Anda)
    public boolean hapus(String ktp) {
        // ... (Logika hapus data)
        boolean berhasil = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            PreparedStatement preparedStatement = null;
            try {
                String SQLStatemen = "DELETE FROM tbkaryawan WHERE ktp = ?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);

                int jumlahHapus = preparedStatement.executeUpdate();
                if (jumlahHapus > 0) {
                    berhasil = true;
                }
            } catch (SQLException ex) {
                pesan = "Gagal menghapus data karyawan: " + ex;
            } finally {
                try { if (preparedStatement != null) preparedStatement.close(); } catch (Exception e) {}
                try { if (connection != null) connection.close(); } catch (Exception e) {}
            }
        } else {
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return berhasil;
    }

    // Metode Simpan (Kode Asli Anda)
    public boolean simpan() {
        // ... (Logika simpan data)
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            int jumlahSimpan = 0;
            boolean simpan = false;
            String SQLStatemen = "";
            PreparedStatement preparedStatement = null;

            try {
                simpan = true;
                SQLStatemen = "insert into tbkaryawan(ktp, nama, ruang, password) values (?,?,?,?)";

                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);
                preparedStatement.setString(2, nama);
                preparedStatement.setInt(3, ruang);
                preparedStatement.setString(4, password);

                jumlahSimpan = preparedStatement.executeUpdate();

                if (simpan) {
                    if (jumlahSimpan < 1) {
                        adaKesalahan = true;
                        pesan = "Gagal menyimpan data karyawan";
                    }
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex + "\n" + SQLStatemen;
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
    // Tambahkan method ini di Karyawan.java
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
                // Query Update: Mengubah nama, ruang, password berdasarkan KTP
                SQLStatemen = "update tbkaryawan set nama=?, ruang=?, password=? where ktp=?";

                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, nama);
                preparedStatement.setInt(2, ruang);
                preparedStatement.setString(3, password);
                preparedStatement.setString(4, ktp); // KTP menjadi kunci pencarian (WHERE)

                jumlahSimpan = preparedStatement.executeUpdate();

                if (simpan) {
                    if (jumlahSimpan < 1) {
                        adaKesalahan = true;
                        pesan = "Gagal mengubah data karyawan";
                    }
                }
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex + "\n" + SQLStatemen;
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