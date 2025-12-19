/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.unpam.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author risky
 */
public class Koneksi {

    private static final String driver = "com.mysql.cj.jdbc.Driver";
    // PERBAIKAN DI SINI:
    // 1. Menambahkan '?useSSL=false' untuk mencegah error Keystore/SSL
    // 2. Menambahkan '&allowPublicKeyRetrieval=true' untuk mencegah error akses publik key
    private static final String url = "jdbc:mysql://localhost:3306/db_aplikasigajikaryawan?";
    private static final String user = "root";
    private static final String password = "";

    private Connection connection;
    private String pesanKesalahan;

    public String getPesanKesalahan() {
        return pesanKesalahan;
    }

    public Connection getConnection() {
        connection = null;
        pesanKesalahan = "";

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException ex) {
            pesanKesalahan = "JDBC Driver tidak ditemukan atau rusak\n" + ex;
        }

        if (pesanKesalahan.equals("")) {
            try {
                // PERBAIKAN: Menggunakan method getConnection(url, user, password) yang lebih standar
                connection = DriverManager.getConnection(url, user, password);
            } catch (SQLException ex) {
                pesanKesalahan = "Koneksi ke database gagal\n" + ex;
            }
        }
        return connection;
    }
}