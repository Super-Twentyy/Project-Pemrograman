/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.unpam.view;

import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet(name = "MainForm", urlPatterns = {"/MainForm"})
public class MainForm extends HttpServlet {

    /**
     * Method utama untuk menampilkan halaman HTML.
     * Menggantikan fungsi processRequest.
     */
    
    public void tampilkan(String konten, HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        
        HttpSession session = request.getSession(true);
        
        // --- Bagian Menu Sidebar ---
        String menu = "<br><b>Master Data</b><br>"
                + "<a href=.>Karyawan</a><br>"
                + "<a href=.>Pekerjaan</a><br><br>"
                + "<b>Transaksi</b><br>"
                + "<a href=.>Gaji</a><br><br>"
                + "<b>Laporan</b><br>"
                + "<a href=.>Gaji</a><br><br>"
                + "<a href=LoginController>Login</a><br><br>";

        // --- Bagian Menu Atas (Nav) ---
        String topMenu = "<nav><ul>"
                + "<li><a href=.>Home</a></li>"
                + "<li><a href=#>Master Data</a>"
                + "<ul>"
                + "<li><a href=.>Karyawan</a></li>"
                + "<li><a href=.>Pekerjaan</a></li>"
                + "</ul>"
                + "</li>"
                + "<li><a href=#>Transaksi</a>"
                + "<ul>"
                + "<li><a href=.>Gaji</a></li>"
                + "</ul>"
                + "</li>"
                + "<li><a href=#>Laporan</a>"
                + "<ul>"
                + "<li><a href=.>Gaji</a></li>"
                + "</ul>"
                + "</li>"
                + "<li><a href=LoginController>Login</a></li>"
                + "</ul>"
                + "</nav>";

        String userName = "";

        // --- Logika Session ---
        if (!session.isNew()) {
            try {
                if (session.getAttribute("userName") != null) {
                    userName = session.getAttribute("userName").toString();
                }
            } catch (Exception ex) {}

            if (!((userName == null) || userName.equals(""))) {
                if (konten.equals("")) {
                    konten = "<br><h1>Selamat Datang</h1><h2>" + userName + "</h2>";
                }
            }
            try {
                if (session.getAttribute("menu") != null) {
                    menu = session.getAttribute("menu").toString();
                }
            } catch (Exception ex) {}

            try {
                if (session.getAttribute("topMenu") != null) {
                    topMenu = session.getAttribute("topMenu").toString();
                }
            } catch (Exception ex) {}
        }

        // --- Output HTML ---
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<link href='style.css' rel='stylesheet' type='text/css' />");
            out.println("<title>Informasi Gaji Karyawan</title>");
            out.println("</head>");
            out.println("<body bgcolor=\"#808080\">");
            out.println("<center>");
            out.println("<table width=\"80%\" bgcolor=\"#eeeeee\">");

            // Header Tabel
            out.println("<tr>");
            out.println("<td colspan=\"2\" align=\"center\">");
            out.println("<br>");
            out.println("<h2 style=\"margin-bottom:0px; margin-top:0px;\">");
            out.println("Informasi Gaji Karyawan");
            out.println("</h2>");
            out.println("<h1 style=\"margin-bottom:0px; margin-top:0px;\">");
            out.println("PT Sintory");
            out.println("</h1>");
            out.println("<h4 style=\"margin-bottom:0px; margin-top:0px;\">");
            out.println("Jl. Surya Kencana No. 99 Pamulang, Tangerang Selatan, Banten");
            out.println("</h4>");
            out.println("<br>");
            out.println("</td>");
            out.println("</tr>");

            // Baris Utama (Kiri: Menu, Kanan: Konten)
            out.println("<tr height=\"400\">");
            
            // Kolom Kiri (Sidebar Menu)
            out.println("<td width=\"200\" align=\"center\" valign=\"top\" bgcolor=\"#eeffee\">");
            out.println("<div id='menu'>");
            out.println(menu);
            out.println("</div>");
            out.println("</td>");
            
            // Kolom Kanan (Konten Utama + Top Menu)
            out.println("<td align=\"center\" valign=\"top\" bgcolor=\"#ffffff\">");
            out.println(topMenu);
            out.println("<br>");
            out.println(konten);
            out.println("</td>");
            out.println("</tr>");

            // Footer
            out.println("<tr>");
            out.println("<td colspan=\"2\" align=\"center\" bgcolor=\"#eeeeff\">");
            out.println("<small>");
            out.println("Copyright &copy; 2017 PT Sintory<br>");
            out.println("Jl. Surya Kencana No. 99 Pamulang, Tangerang Selatan, Banten<br>");
            out.println("</small>");
            out.println("</td>");
            out.println("</tr>");
            
            out.println("</table>");
            out.println("</center>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // --- Menghandle request HTTP (GET & POST) ---
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        tampilkan("", request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        tampilkan("", request, response);
    }
}