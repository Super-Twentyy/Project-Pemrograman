/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.unpam.controller;

import com.unpam.model.Gaji;
import com.unpam.model.Karyawan;
import com.unpam.model.Pekerjaan;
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
@WebServlet(name = "GajiController", urlPatterns = {"/GajiController"})
public class GajiController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(true);
        Karyawan karyawan = new Karyawan();
        Pekerjaan pekerjaan = new Pekerjaan();
        Gaji gaji = new Gaji();
        String userName = "";

        // --- 1. AMBIL PARAMETER (DENGAN TRIM UNTUK MEMBUANG SPASI) ---
        String tombol = request.getParameter("tombol"); 
        if (tombol == null) tombol = ""; else tombol = tombol.trim();

        String tombolKaryawan = request.getParameter("tombolKaryawan");
        if (tombolKaryawan == null) tombolKaryawan = ""; else tombolKaryawan = tombolKaryawan.trim();

        String tombolPekerjaan = request.getParameter("tombolPekerjaan");
        if (tombolPekerjaan == null) tombolPekerjaan = ""; else tombolPekerjaan = tombolPekerjaan.trim();
        
        String ktp = request.getParameter("ktp");
        if (ktp == null) ktp = ""; else ktp = ktp.trim(); // PENTING: TRIM SPASI

        String namaKaryawan = request.getParameter("namaKaryawan");
        if (namaKaryawan == null) namaKaryawan = "";

        String ruang = request.getParameter("ruang");
        if (ruang == null) ruang = "";
        
        String kodePekerjaan = request.getParameter("kodePekerjaan");
        if (kodePekerjaan == null) kodePekerjaan = ""; else kodePekerjaan = kodePekerjaan.trim(); // PENTING: TRIM SPASI

        String namaPekerjaan = request.getParameter("namaPekerjaan");
        if (namaPekerjaan == null) namaPekerjaan = "";

        String jumlahTugas = request.getParameter("jumlahTugas");
        if (jumlahTugas == null) jumlahTugas = "";
        
        String gajibersih = request.getParameter("gajibersih");
        if (gajibersih == null) gajibersih = "";

        String gajikotor = request.getParameter("gajikotor");
        if (gajikotor == null) gajikotor = "";

        String tunjangan = request.getParameter("tunjangan");
        if (tunjangan == null) tunjangan = "";
        
        String mulaiParameter = request.getParameter("mulai");
        String jumlahParameter = request.getParameter("jumlah");
        
        String ktpDipilih = request.getParameter("ktpDipilih");
        if (ktpDipilih == null) ktpDipilih = "";

        String kodePekerjaanDipilih = request.getParameter("kodePekerjaanDipilih");
        if (kodePekerjaanDipilih == null) kodePekerjaanDipilih = "";

        int mulai = 0, jumlah = 10;
        try { mulai = Integer.parseInt(mulaiParameter); } catch (Exception ex) {}
        try { jumlah = Integer.parseInt(jumlahParameter); } catch (Exception ex) {}

        String keterangan = "<br>";
        try { userName = session.getAttribute("userName").toString(); } catch (Exception ex) {}

        if (!((userName == null) || userName.equals(""))) {
            String kontenLihat = "";

            // --- 2. LOGIKA CARI KARYAWAN ---
            if (tombolKaryawan.equals("Cari") || tombolKaryawan.equals("Pilih")) {
                String targetKtp = tombolKaryawan.equals("Pilih") ? ktpDipilih : ktp;
                if (!targetKtp.isEmpty() && karyawan.baca(targetKtp)) {
                    ktp = karyawan.getKtp();
                    namaKaryawan = karyawan.getNama();
                    ruang = Integer.toString(karyawan.getRuang());
                    keterangan = "Karyawan Ditemukan";
                } else {
                    if (tombolKaryawan.equals("Cari")) {
                        keterangan = "Karyawan tidak ditemukan"; namaKaryawan = ""; ruang = "";
                    }
                }
            }

            // --- 3. LOGIKA CARI PEKERJAAN ---
            if (tombolPekerjaan.equals("Cari") || tombolPekerjaan.equals("Pilih")) {
                String targetKode = tombolPekerjaan.equals("Pilih") ? kodePekerjaanDipilih : kodePekerjaan;
                if (!targetKode.isEmpty() && pekerjaan.baca(targetKode)) {
                    kodePekerjaan = pekerjaan.getKodePekerjaan();
                    namaPekerjaan = pekerjaan.getNamaPekerjaan();
                    jumlahTugas = Integer.toString(pekerjaan.getJumlahTugas());
                    keterangan = "Pekerjaan Ditemukan";
                } else {
                    if (tombolPekerjaan.equals("Cari")) {
                        keterangan = "Pekerjaan tidak ditemukan"; namaPekerjaan = ""; jumlahTugas = "";
                    }
                }
            }

            // --- 4. LOGIKA SIMPAN (Force Insert/Update) ---
            if (tombol.equals("Simpan")) {
                if (!ktp.isEmpty() && !kodePekerjaan.isEmpty()) {
                    gaji.setKtp(ktp);
                    gaji.setListGaji(new Object[][]{{kodePekerjaan, gajibersih, gajikotor, tunjangan}});

                    if (gaji.simpan()) {
                        keterangan = "Data baru berhasil disimpan";
                        ktp=""; namaKaryawan=""; ruang=""; kodePekerjaan=""; namaPekerjaan=""; jumlahTugas=""; gajibersih=""; gajikotor=""; tunjangan="";
                    } else {
                        if (gaji.ubah()) {
                            keterangan = "Data berhasil diperbarui (Update)";
                        } else {
                            keterangan = "Gagal Simpan/Update: " + gaji.getPesan();
                        }
                    }
                } else {
                    keterangan = "KTP dan Kode Pekerjaan wajib diisi!";
                }

            } else if (tombol.equals("Hapus")) {
                if (!ktp.isEmpty() && !kodePekerjaan.isEmpty()) {
                    if (gaji.hapus(ktp, kodePekerjaan)) {
                        keterangan = "Data berhasil dihapus";
                        gajibersih=""; gajikotor=""; tunjangan="";
                    } else {
                        keterangan = "Gagal Hapus: " + gaji.getPesan();
                    }
                }
            }

            // --- 5. LOGIKA AUTO-FILL (Dengan Debug Info) ---
            boolean sedangTransaksi = tombol.equals("Simpan") || tombol.equals("Hapus");
            
            if (!sedangTransaksi && !ktp.isEmpty() && !kodePekerjaan.isEmpty()) {
                
                
                if (gaji.baca(ktp, kodePekerjaan)) {
                    Object[][] dataGaji = gaji.getListGaji();
                    if (dataGaji != null && dataGaji.length > 0) {
                        gajibersih = dataGaji[0][1].toString();
                        gajikotor = dataGaji[0][2].toString();
                        tunjangan = dataGaji[0][3].toString();
                        keterangan = "<font color='blue'>Data lama ditemukan. Siap Edit.</font>";
                    }
                } else {
                    if (!tombolKaryawan.isEmpty() || !tombolPekerjaan.isEmpty()) {
                        gajibersih = ""; gajikotor = ""; tunjangan = "";
                        
                        // TAMPILKAN DEBUG DI LAYAR AGAR KITA TAHU MASALAHNYA
                        keterangan = "<font color='green'>Silakan input gaji baru</font><br>" ;
                    }
                }
            }

            // --- 6. TABEL LOOKUP ---
            if (tombolKaryawan.equals("Lihat") || tombolKaryawan.equals("Sebelumnya") || tombolKaryawan.equals("Berikutnya")) {
                if (tombolKaryawan.equals("Sebelumnya")) { mulai -= jumlah; if(mulai<0) mulai=0; }
                if (tombolKaryawan.equals("Berikutnya")) { mulai += jumlah; }
                Object[][] listKaryawan = null;
                if (karyawan.bacaData(mulai, jumlah)) listKaryawan = karyawan.getList();
                kontenLihat += "<table border='1' width='100%'> <tr bgcolor='#ccc'><th>Pilih</th><th>KTP</th><th>Nama</th></tr>";
                if (listKaryawan != null) {
                    for (int i = 0; i < listKaryawan.length; i++) {
                        String valKtp = listKaryawan[i][0].toString();
                        String checked = (i == 0) ? "checked" : "";
                        kontenLihat += "<tr><td align='center'><input type='radio' " + checked + " name='ktpDipilih' value='" + valKtp + "'></td><td>" + valKtp + "</td><td>" + listKaryawan[i][1].toString() + "</td></tr>";
                    }
                }
                kontenLihat += "</table><br><center><input type='submit' name='tombolKaryawan' value='Sebelumnya'> <input type='submit' name='tombolKaryawan' value='Pilih'> <input type='submit' name='tombolKaryawan' value='Berikutnya'></center><br>";
            }

            if (tombolPekerjaan.equals("Lihat") || tombolPekerjaan.equals("Sebelumnya") || tombolPekerjaan.equals("Berikutnya")) {
                if (tombolPekerjaan.equals("Sebelumnya")) { mulai -= jumlah; if(mulai<0) mulai=0; }
                if (tombolPekerjaan.equals("Berikutnya")) { mulai += jumlah; }
                Object[][] listPekerjaan = null;
                if (pekerjaan.bacaData(mulai, jumlah)) listPekerjaan = pekerjaan.getList();
                kontenLihat += "<table border='1' width='100%'> <tr bgcolor='#ccc'><th>Pilih</th><th>Kode</th><th>Nama</th></tr>";
                if (listPekerjaan != null) {
                    for (int i = 0; i < listPekerjaan.length; i++) {
                        String valKode = listPekerjaan[i][0].toString();
                        String checked = (i == 0) ? "checked" : "";
                        kontenLihat += "<tr><td align='center'><input type='radio' " + checked + " name='kodePekerjaanDipilih' value='" + valKode + "'></td><td>" + valKode + "</td><td>" + listPekerjaan[i][1].toString() + "</td></tr>";
                    }
                }
                kontenLihat += "</table><br><center><input type='submit' name='tombolPekerjaan' value='Sebelumnya'> <input type='submit' name='tombolPekerjaan' value='Pilih'> <input type='submit' name='tombolPekerjaan' value='Berikutnya'></center><br>";
            }

            // RENDER HTML
            String konten = "<h2>Input Gaji Karyawan</h2>"
                    + "<form action='GajiController' method='post'>"
                    + "<table align='center'>"
                    + "<tr><td align='right'>KTP</td><td><input type='text' value='" + ktp + "' name='ktp' style='width: 120px'> <input type='submit' name='tombolKaryawan' value='Cari'> <input type='submit' name='tombolKaryawan' value='Lihat'></td></tr>"
                    + "<tr><td align='right'>Nama</td><td><input type='text' readonly value='" + namaKaryawan + "' name='namaKaryawan' style='width: 220px'></td></tr>"
                    + "<tr><td align='right'>Ruang</td><td><input type='text' readonly value='" + ruang + "' name='ruang' style='width: 30px'></td></tr>";
            if (!kontenLihat.isEmpty()) konten += "<tr><td colspan='2'>" + kontenLihat + "</td></tr>";
            konten += "<tr><td align='right'>Kode Pekerjaan</td><td><input type='text' value='" + kodePekerjaan + "' name='kodePekerjaan' style='width: 120px'> <input type='submit' name='tombolPekerjaan' value='Cari'> <input type='submit' name='tombolPekerjaan' value='Lihat'></td></tr>"
                    + "<tr><td align='right'>Nama Pekerjaan</td><td><input type='text' readonly value='" + namaPekerjaan + "' name='namaPekerjaan' style='width: 220px'></td></tr>"
                    + "<tr><td align='right'>Jumlah Tugas</td><td><input type='text' readonly value='" + jumlahTugas + "' name='jumlahTugas' style='width: 30px'></td></tr>"
                    + "<tr><td align='right'>Gaji Bersih</td><td><input type='text' value='" + gajibersih + "' name='gajibersih' style='width: 100px'></td></tr>"
                    + "<tr><td align='right'>Gaji Kotor</td><td><input type='text' value='" + gajikotor + "' name='gajikotor' style='width: 100px'></td></tr>"
                    + "<tr><td align='right'>Tunjangan</td><td><input type='text' value='" + tunjangan + "' name='tunjangan' style='width: 100px'></td></tr>"
                    + "<tr><td colspan='2' align='center'><b>" + keterangan + "</b></td></tr>"
                    + "<tr><td colspan='2' align='center'><input type='submit' name='tombol' value='Simpan' style='width: 100px'> <input type='submit' name='tombol' value='Hapus' style='width: 100px'></td></tr>"
                    + "</table>"
                    + "<input type='hidden' name='mulai' value='" + mulai + "'>"
                    + "<input type='hidden' name='jumlah' value='" + jumlah + "'>"
                    + "</form>";

            new MainForm().tampilkan(konten, request, response);
        } else {
            response.sendRedirect(".");
        }
    }
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { processRequest(request, response); }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { processRequest(request, response); }
    @Override public String getServletInfo() { return "Gaji Controller"; }
}