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
@WebServlet(name = "LoginController", urlPatterns = {"/LoginController"})
public class LoginController extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        HttpSession session = request.getSession(true);
        String userName = "";
        
        try {
            if (session.getAttribute("userName") != null) {
                userName = session.getAttribute("userName").toString();
            }
        } catch (Exception ex) {}
        
        // Jika user belum login
        if ((userName == null) || userName.equals("")) {
            String userId = request.getParameter("userId");
            String password = request.getParameter("password");
            
            // Membuat Form Login
            String konten = "<br><form action=LoginController method=post>"
                    + "<table align='center'>"
                    + "<tr>"
                    + "<td>User ID</td><td><input type=text name=userId></td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td>Password</td><td><input type=password name=password></td>"
                    + "</tr>"
                    + "<tr>"
                    + "<td colspan=2 align=center><input type=submit value=Login></td>"
                    + "</tr>"
                    + "</table>"
                    + "</form>";
            
            String pesan = "";
            
            if (userId == null) {
                // Halaman baru dibuka, belum ada aksi
            } else if (userId.equals("")) {
                pesan = "<br><br><center><font style='color:red'>User ID harus diisi</font></center>";
            } else {
                // Proses Login
                Karyawan karyawan = new Karyawan();
                Enkripsi enkripsi = new Enkripsi();
                pesan = "<br><br><center><font style='color:red'>User ID atau password salah</font></center>";
                
                // Cek apakah User ID (KTP) ada di database
                if (karyawan.baca(userId)) {
                    String passwordEncrypted = "";
                    try {
                        passwordEncrypted = enkripsi.hashMD5(password);
                    } catch (Exception ex) {}
                    
                    // Cek apakah password cocok
                    if (passwordEncrypted.equals(karyawan.getPassword())) {
                        pesan = "";
                        // Set Session User Name
                        session.setAttribute("userName", karyawan.getNama().equals("") ? "No Name" : karyawan.getNama());
                        
                        // Membuat Menu Samping (Sidebar)
                        String menu = "<br><b>Master Data</b><br>"
                                + "<a href=KaryawanController>Karyawan</a><br>"
                                + "<a href=PekerjaanController>Pekerjaan</a><br><br>"
                                + "<b>Transaksi</b><br>"
                                + "<a href=GajiController>Gaji</a><br><br>"
                                + "<b>Laporan</b><br>"
                                + "<a href=LaporanGajiController>Gaji</a><br><br>"
                                + "<a href=LogoutController>Logout</a><br><br>";
                        session.setAttribute("menu", menu);
                        
                        // Membuat Menu Atas (Navbar)
                        String topMenu = "<nav><ul>"
                                + "<li><a href=.>Home</a></li>"
                                + "<li><a href=#>Master Data</a>"
                                + "<ul>"
                                + "<li><a href=KaryawanController>Karyawan</a></li>"
                                + "<li><a href=PekerjaanController>Pekerjaan</a></li>"
                                + "</ul>"
                                + "</li>"
                                + "<li><a href=#>Transaksi</a>"
                                + "<ul>"
                                + "<li><a href=GajiController>Gaji</a></li>"
                                + "</ul>"
                                + "</li>"
                                + "<li><a href=#>Laporan</a>"
                                + "<ul>"
                                + "<li><a href=LaporanGajiController>Gaji</a></li>"
                                + "</ul>"
                                + "</li>"
                                + "<li><a href=LogoutController>Logout</a></li>"
                                + "</ul>"
                                + "</nav>";
                        session.setAttribute("topMenu", topMenu);
                        
                        // Set timeout session (15 menit)
                        session.setMaxInactiveInterval(15 * 60);
                        konten = ""; // Kosongkan konten agar menampilkan halaman depan (Welcome)
                    }
                } else {
                    // Cek jika error bukan karena data tidak ditemukan (misal error koneksi)
                    if (!karyawan.getPesan().substring(0, 3).equals("KTP")) {
                        pesan = "<br><br><center><font style='color:red'>" + karyawan.getPesan().replace("\n", "<br>") + "</font></center>";
                    }
                }
            }
            
            // Tampilkan halaman login atau pesan error
            new MainForm().tampilkan(konten + pesan, request, response);
            
        } else {
            // Jika sudah login, redirect ke halaman utama
            response.sendRedirect(".");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods">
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
        return "Login Controller";
    }// </editor-fold>

}