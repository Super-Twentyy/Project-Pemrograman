/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.unpam.controller;

import com.unpam.model.Enkripsi;
import com.unpam.model.Karyawan;
import com.unpam.view.MainForm;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 *
 * @author risky
 */
@WebServlet(name = "KaryawanController", urlPatterns = {"/KaryawanController"})
public class KaryawanController extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        HttpSession session = request.getSession(true);
        Karyawan karyawan = new Karyawan();
        Enkripsi enkripsi = new Enkripsi();
        String userName = "";

        // --- Ambil Parameter dari Form ---
        String tombol = request.getParameter("tombol");
        String ktp = request.getParameter("ktp");
        String nama = request.getParameter("nama");
        String ruang = request.getParameter("ruang");
        String password = request.getParameter("password");
        String mulaiParameter = request.getParameter("mulai");
        String jumlahParameter = request.getParameter("jumlah");
        String ktpDipilih = request.getParameter("ktpDipilih");

        // --- Validasi Null ---
        if (tombol == null) tombol = "";
        if (ktp == null) ktp = "";
        if (nama == null) nama = "";
        if (ruang == null) ruang = "1";
        if (password == null) password = "";
        if (ktpDipilih == null) ktpDipilih = "";

        // --- Parsing Angka ---
        int mulai = 0, jumlah = 10;
        try {
            mulai = Integer.parseInt(mulaiParameter);
        } catch (NumberFormatException ex) {}

        try {
            jumlah = Integer.parseInt(jumlahParameter);
        } catch (NumberFormatException ex) {}

        String keterangan = "<br>";

        // --- Cek Session Login ---
        try {
            userName = session.getAttribute("userName").toString();
        } catch (Exception ex) {}

        if (!((userName == null) || userName.equals(""))) {

            // ==========================================
            // LOGIKA CRUD (Simpan, Hapus, Cari, Pilih)
            // ==========================================
            
            if (tombol.equals("Simpan")) {
                            if (!ktp.equals("")) {
                                karyawan.setKtp(ktp);
                                karyawan.setNama(nama);
                                karyawan.setRuang(Integer.parseInt(ruang));

                                String passwordEncrypted = "";
                                try {
                                    passwordEncrypted = enkripsi.hashMD5(password);
                                } catch (Exception ex) {}
                                karyawan.setPassword(passwordEncrypted);

                                // --- LOGIKA PERBAIKAN DI SINI ---
                                // Cek apakah data dengan KTP ini sudah ada?
                                Karyawan cekData = new Karyawan();
                                boolean dataSudahAda = cekData.baca(ktp);

                                boolean sukses;
                                if (dataSudahAda) {
                                    // Jika ada, lakukan UPDATE
                                    sukses = karyawan.ubah();
                                    if(sukses) keterangan = "Data berhasil diubah";
                                } else {
                                    // Jika tidak ada, lakukan INSERT
                                    sukses = karyawan.simpan();
                                    if(sukses) keterangan = "Data berhasil disimpan";
                                }

                                if (sukses) {
                                    // Reset form jika sukses
                                    ktp = "";
                                    nama = "";
                                    ruang = "1";
                                    password = "";
                                } else {
                                    keterangan = karyawan.getPesan();
                                }
                                // --------------------------------

                            } else {
                                keterangan = "KTP tidak boleh kosong";
                            }

                        
            }else if (tombol.equals("Hapus")) {
                if (!ktp.equals("")) {
                    if (karyawan.hapus(ktp)) { // Pastikan method hapus ada di Class Karyawan
                        ktp = "";
                        nama = "";
                        ruang = "1";
                        password = "";
                        keterangan = "Data sudah dihapus";
                    } else {
                        keterangan = karyawan.getPesan();
                    }
                } else {
                    keterangan = "KTP masih kosong";
                }

            } else if (tombol.equals("Cari")) {
                if (!ktp.equals("")) {
                    if (karyawan.baca(ktp)) { // Pastikan method baca ada di Class Karyawan
                        ktp = karyawan.getKtp();
                        nama = karyawan.getNama();
                        ruang = Integer.toString(karyawan.getRuang());
                        // Password biasanya tidak ditampilkan kembali demi keamanan
                        keterangan = "Data ditemukan";
                    } else {
                        nama = "";
                        ruang = "1";
                        password = "";
                        keterangan = "KTP " + ktp + " tidak ada";
                    }
                } else {
                    keterangan = "KTP harus diisi";
                }

            } else if (tombol.equals("Pilih")) {
                ktp = ktpDipilih;
                nama = "";
                ruang = "1";
                if (!ktpDipilih.equals("")) {
                    if (karyawan.baca(ktpDipilih)) {
                        ktp = karyawan.getKtp();
                        nama = karyawan.getNama();
                        ruang = Integer.toString(karyawan.getRuang());
                        keterangan = "Data terpilih";
                    } else {
                        keterangan = "KTP " + ktp + " tidak ada";
                    }
                } else {
                    keterangan = "Tidak ada yang dipilih";
                }
            }

            // ==========================================
            // LOGIKA TABEL / LIST DATA
            // ==========================================
            String kontenLihat = "";
            
            if (tombol.equals("Lihat") || tombol.equals("Sebelumnya") || tombol.equals("Berikutnya") || tombol.equals("Tampilkan")) {
                
                // Navigasi Paging
                if (tombol.equals("Sebelumnya")) {
                    mulai -= jumlah;
                    if (mulai < 0) mulai = 0;
                }
                if (tombol.equals("Berikutnya")) {
                    mulai += jumlah;
                }

                // Header Tabel
                kontenLihat += "<table class='table-data' border='1' width='100%'>";
                kontenLihat += "<tr bgcolor='#ccc'><th>Pilih</th><th>KTP</th><th>Nama</th><th>Ruang</th></tr>";

                Object[][] listKaryawan = null;
                if (karyawan.bacaData(mulai, jumlah)) {
                    listKaryawan = karyawan.getList();
                } else {
                    keterangan = karyawan.getPesan();
                }

                if (listKaryawan != null) {
                    for (int i = 0; i < listKaryawan.length; i++) {
                        kontenLihat += "<tr>";
                        kontenLihat += "<td align='center'>";
                        
                        String valKtp = listKaryawan[i][0].toString();
                        if (i == 0) {
                            kontenLihat += "<input type='radio' checked name='ktpDipilih' value='" + valKtp + "'/>";
                        } else {
                            kontenLihat += "<input type='radio' name='ktpDipilih' value='" + valKtp + "'/>";
                        }
                        kontenLihat += "</td>";
                        
                        kontenLihat += "<td>" + listKaryawan[i][0].toString() + "</td>"; // KTP
                        kontenLihat += "<td>" + listKaryawan[i][1].toString() + "</td>"; // Nama
                         // Asumsi kolom ke-2 adalah Ruang (sesuaikan dengan query di Karyawan.java)
                         // Jika query select hanya ktp,nama -> maka ruang tidak ada di list
                        kontenLihat += "<td>-</td>"; 
                        kontenLihat += "</tr>";
                    }
                }
                kontenLihat += "</table>";
                
                // Tombol Navigasi Bawah Tabel
                kontenLihat += "<br><table width='100%'><tr>";
                kontenLihat += "<td align='center'>";
                kontenLihat += "<input type='submit' name='tombol' value='Sebelumnya' style='width: 100px'/> ";
                kontenLihat += "<input type='submit' name='tombol' value='Pilih' style='width: 100px'/> ";
                kontenLihat += "<input type='submit' name='tombol' value='Berikutnya' style='width: 100px'/>";
                kontenLihat += "</td></tr></table>";
                
                // Menyimpan posisi paging
                kontenLihat += "<input type='hidden' name='mulai' value='" + mulai + "'/>";
                kontenLihat += "<input type='hidden' name='jumlah' value='" + jumlah + "'/>";
            }

            // ==========================================
            // MENYUSUN KONTEN FORM HTML UTAMA
            // ==========================================
            String konten = "<center><h3>Data Karyawan</h3></center>"
                    + "<form action='KaryawanController' method='post'>"
                    + "<table align='center'>"
                    + "<tr>"
                    + "<td align='left'>KTP</td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td align='left'><input type='text' value='" + ktp + "' name='ktp' maxlength='16' size='20'> "
                    + "<input type='submit' name='tombol' value='Cari'></td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td>Nama</td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td><input type='text' name='nama' value='" + nama + "' maxlength='30' size='30'></td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td>Ruang</td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td><input type='number' name='ruang' value='" + ruang + "' size='5'></td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td>Password</td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td><input type='password' name='password' value='" + password + "' maxlength='30' size='30'></td>"
                    + "</tr>"
                    
                    // Area Pesan Error/Sukses
                    + "<tr>"
                    + "<td colspan='2'><font color='red'><b>" + keterangan + "</b></font></td>"
                    + "</tr>"
                    + "</table>"
                    + "<br>"
                    
                    // Tombol Aksi Utama
                    + "<table align='center'>"
                    + "<tr>"
                    + "<td><input type='submit' name='tombol' value='Simpan' style='width: 100px'></td>"
                    + "<td><input type='submit' name='tombol' value='Hapus' style='width: 100px'></td>"
                    + "<td><input type='submit' name='tombol' value='Lihat' style='width: 100px'></td>"
                    + "</tr>"
                    + "</table>"
                    + "<br>"
                    
                    // Menampilkan Tabel jika ada
                    + "<div align='center'>" + kontenLihat + "</div>"
                    
                    + "</form>";

            // Mengirim konten ke MainForm untuk dirender
            new MainForm().tampilkan(konten, request, response);

        } else {
            // Jika tidak login, kembalikan ke halaman login
            response.sendRedirect(".");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Karyawan Controller";
    }// </editor-fold>

}