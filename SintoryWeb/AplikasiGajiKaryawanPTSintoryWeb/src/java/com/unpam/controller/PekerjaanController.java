    /*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
     */
    package com.unpam.controller;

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
    @WebServlet(name = "PekerjaanController", urlPatterns = {"/PekerjaanController"})
    public class PekerjaanController extends HttpServlet {

        /**
         * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
         * methods.
         *
         * @param request servlet request
         * @param response servlet response
         * @throws ServletException if a servlet-specific error occurs
         * @throws IOException if an I/O error occurs
         */
        protected void processRequest(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            response.setContentType("text/html;charset=UTF-8");

            HttpSession session = request.getSession(true);
            Pekerjaan pekerjaan = new Pekerjaan();
            String userName = "";

            // --- Ambil Parameter dari Request ---
            String tombol = request.getParameter("tombol");
            String kodePekerjaan = request.getParameter("kodePekerjaan");
            String namaPekerjaan = request.getParameter("namaPekerjaan");
            String jumlahTugas = request.getParameter("jumlahTugas");
            String mulaiParameter = request.getParameter("mulai");
            String jumlahParameter = request.getParameter("jumlah");
            String kodePekerjaanDipilih = request.getParameter("kodePekerjaanDipilih");

            // --- Validasi Nilai Null ---
            if (tombol == null) tombol = "";
            if (kodePekerjaan == null) kodePekerjaan = "";
            if (namaPekerjaan == null) namaPekerjaan = "";
            if (jumlahTugas == null) jumlahTugas = "2"; // Default value sesuai gambar
            if (kodePekerjaanDipilih == null) kodePekerjaanDipilih = "";

            // --- Parsing Parameter Angka ---
            int mulai = 0, jumlah = 10;
            try {
                mulai = Integer.parseInt(mulaiParameter);
            } catch (NumberFormatException ex) {}

            try {
                jumlah = Integer.parseInt(jumlahParameter);
            } catch (NumberFormatException ex) {}

            String keterangan = "<br>";

            // --- Cek Session User ---
            try {
                userName = session.getAttribute("userName").toString();
            } catch (Exception ex) {}

            if (!((userName == null) || userName.equals(""))) {

                // ==========================================
                // LOGIKA CRUD (Simpan, Hapus, Cari, Pilih)
                // ==========================================

if (tombol.equals("Simpan")) {
                    if (!kodePekerjaan.equals("")) {
                        pekerjaan.setKodePekerjaan(kodePekerjaan);
                        pekerjaan.setNamaPekerjaan(namaPekerjaan);
                        pekerjaan.setJumlahTugas(Integer.parseInt(jumlahTugas));

                        // --- LOGIKA PERBAIKAN DI SINI ---
                        // 1. Cek apakah Kode Pekerjaan ini sudah ada di database?
                        Pekerjaan cekData = new Pekerjaan();
                        boolean dataSudahAda = cekData.baca(kodePekerjaan);
                        
                        boolean sukses;
                        
                        if (dataSudahAda) {
                            // 2a. Jika ada, lakukan UPDATE (Ubah)
                            sukses = pekerjaan.ubah();
                            if(sukses) keterangan = "Data berhasil diubah";
                        } else {
                            // 2b. Jika tidak ada, lakukan INSERT (Simpan Baru)
                            sukses = pekerjaan.simpan();
                            if(sukses) keterangan = "Data berhasil disimpan (Baru)";
                        }

                        if (sukses) {
                            // Reset form jika sukses
                            kodePekerjaan = "";
                            namaPekerjaan = "";
                            jumlahTugas = "2";
                        } else {
                            keterangan = "Gagal memproses data:\n" + pekerjaan.getPesan();
                        }
                        // --------------------------------

                    } else {
                        keterangan = "Gagal menyimpan, kode pekerjaan tidak boleh kosong";
                    }

                } else if (tombol.equals("Hapus")) {
                    if (!kodePekerjaan.equals("")) {
                        if (pekerjaan.hapus(kodePekerjaan)) { // Pastikan method hapus ada di Model
                            kodePekerjaan = "";
                            namaPekerjaan = "";
                            jumlahTugas = "2";
                            keterangan = "Data sudah dihapus";
                        } else {
                            keterangan = "Kode pekerjaan tersebut tidak ada, atau ada kesalahan:\n" + pekerjaan.getPesan();
                        }
                    } else {
                        keterangan = "Kode pekerjaan masih kosong";
                    }

                } else if (tombol.equals("Cari")) {
                     if (!kodePekerjaan.equals("")) {
                        if (pekerjaan.baca(kodePekerjaan)) { // Pastikan method baca ada di Model
                             kodePekerjaan = pekerjaan.getKodePekerjaan();
                             namaPekerjaan = pekerjaan.getNamaPekerjaan();
                             jumlahTugas = Integer.toString(pekerjaan.getJumlahTugas());
                             keterangan = "Data Ditemukan";
                        } else {
                             keterangan = "Data tidak ditemukan";
                        }
                     } else {
                         keterangan = "Kode pekerjaan harus diisi";
                     }

                } else if (tombol.equals("Pilih")) {
                    kodePekerjaan = kodePekerjaanDipilih;
                    if (!kodePekerjaanDipilih.equals("")) {
                        if (pekerjaan.baca(kodePekerjaanDipilih)) {
                            kodePekerjaan = pekerjaan.getKodePekerjaan();
                            namaPekerjaan = pekerjaan.getNamaPekerjaan();
                            jumlahTugas = Integer.toString(pekerjaan.getJumlahTugas());
                            keterangan = "<br>";
                        } else {
                            namaPekerjaan = "";
                            jumlahTugas = "2";
                            keterangan = "Kode Pekerjaan " + kodePekerjaan + " tidak ada";
                        }
                    } else {
                        keterangan = "Tidak ada yang dipilih";
                    }
                }

                // ==========================================
                // LOGIKA TABEL & PAGINATION
                // ==========================================
                String kontenLihat = "";

                if (tombol.equals("Lihat") || tombol.equals("Sebelumnya") || tombol.equals("Berikutnya") || tombol.equals("Tampilkan")) {

                    if (tombol.equals("Sebelumnya")) {
                        mulai -= jumlah;
                        if (mulai < 0) mulai = 0;
                    }

                    if (tombol.equals("Berikutnya")) {
                        mulai += jumlah;
                    }

                    // Header Tabel
                    kontenLihat += "<tr>";
                    kontenLihat += "<td colspan='2' align='center'>";
                    kontenLihat += "<table border='1' width='100%'>"; // Tambahan border agar rapi
                    kontenLihat += "<tr bgcolor='#ccc'><th>Pilih</th><th>Kode</th><th>Nama</th><th>Jml Tugas</th></tr>";

                    Object[][] listPekerjaan = null;
                    if (pekerjaan.bacaData(mulai, jumlah)) {
                        listPekerjaan = pekerjaan.getList();
                    } else {
                        keterangan = pekerjaan.getPesan();
                    }

                    if (listPekerjaan != null) {
                        for (int i = 0; i < listPekerjaan.length; i++) {
                            kontenLihat += "<tr>";
                            kontenLihat += "<td align='center'>";

                            String valKode = listPekerjaan[i][0].toString();
                            if (i == 0) {
                                kontenLihat += "<input type='radio' checked name='kodePekerjaanDipilih' value='" + valKode + "'/>";
                            } else {
                                kontenLihat += "<input type='radio' name='kodePekerjaanDipilih' value='" + valKode + "'/>";
                            }

                            kontenLihat += "</td>";
                            kontenLihat += "<td>" + listPekerjaan[i][0].toString() + "</td>";
                            kontenLihat += "<td>" + listPekerjaan[i][1].toString() + "</td>";
                             // Asumsi index 2 adalah jumlah tugas, jika tidak ada sesuaikan
                            kontenLihat += "<td>" + (listPekerjaan[i].length > 2 ? listPekerjaan[i][2].toString() : "-") + "</td>";
                            kontenLihat += "</tr>";
                        }
                    }

                    kontenLihat += "</table>";
                    kontenLihat += "</td>";
                    kontenLihat += "</tr>";

                    // Kontrol Pagination Bawah
                    kontenLihat += "<tr>";
                    kontenLihat += "<td colspan='2' align='center'>";
                    kontenLihat += "<table>";
                    kontenLihat += "<tr>";
                    kontenLihat += "<td align='center'><input type='submit' name='tombol' value='Sebelumnya' style='width: 100px'></td>";
                    kontenLihat += "<td align='center'><input type='submit' name='tombol' value='Pilih' style='width: 60px'></td>";
                    kontenLihat += "<td align='center'><input type='submit' name='tombol' value='Berikutnya' style='width: 100px'></td>";
                    kontenLihat += "</tr>";

                    kontenLihat += "<tr>";
                    kontenLihat += "<td align='center'>Mulai <input type='text' name='mulai' value='" + mulai + "' style='width: 40px'></td>";
                    kontenLihat += "<td>Jumlah</td>";
                    kontenLihat += "<td><select name='jumlah'>";
                    for (int i = 1; i <= 10; i++) {
                        int val = i * 10;
                        if (jumlah == val) {
                            kontenLihat += "<option selected value='" + val + "'>" + val + "</option>";
                        } else {
                            kontenLihat += "<option value='" + val + "'>" + val + "</option>";
                        }
                    }
                    kontenLihat += "</select>";
                    kontenLihat += "</td>";
                    kontenLihat += "<td align='center'><input type='submit' name='tombol' value='Tampilkan' style='width: 90px'></td>";
                    kontenLihat += "</tr>";
                    kontenLihat += "</table>";
                    kontenLihat += "</td>";
                    kontenLihat += "</tr>";
                }

                // ==========================================
                // MENYUSUN KONTEN FORM HTML UTAMA
                // ==========================================
                String konten = "<h2>Master Data Pekerjaan</h2>"
                        + "<form action='PekerjaanController' method='post'>"
                        + "<table>"
                        + "<tr>"
                        + "<td align='right'>Kode Pekerjaan</td>"
                        + "<td align='left'><input type='text' value='" + kodePekerjaan + "' name='kodePekerjaan' maxlength='15' size='15'><input type='submit' name='tombol' value='Cari'></td>"
                        + "</tr>"
                        + "<tr>"
                        + "<td align='right'>Nama Pekerjaan</td>"
                        + "<td align='left'><input type='text' value='" + namaPekerjaan + "' name='namaPekerjaan' maxlength='30' size='30'></td>"
                        + "</tr>"
                        + "<tr>"
                        + "<td align='right'>Jumlah Tugas</td>"
                        + "<td align='left'>"
                        + "<select name='jumlahTugas'>";

                for (int i = 1; i <= 14; i++) {
                    if (i == Integer.parseInt(jumlahTugas)) {
                        konten += "<option selected value='" + i + "'>" + i + "</option>";
                    } else {
                        konten += "<option value='" + i + "'>" + i + "</option>";
                    }
                }

                konten += "</select>"
                        + "</td>"
                        + "</tr>"
                        + "<tr>"
                        + "<td colspan='2'><b>" + keterangan.replaceAll("\n", "<br>").replaceAll(";", ",") + "</b></td>"
                        + "</tr>"
                        + "<tr>"
                        + "<td colspan='2' align='center'>"
                        + "<table>"
                        + "<tr>"
                        + "<td align='center'><input type='submit' name='tombol' value='Simpan' style='width: 100px'></td>"
                        + "<td align='center'><input type='submit' name='tombol' value='Hapus' style='width: 100px'></td>"
                        + "<td align='center'><input type='submit' name='tombol' value='Lihat' style='width: 100px'></td>"
                        + "</tr>"
                        + "</table>"
                        + "</td>"
                        + "</tr>"
                        + kontenLihat
                        + "</table>"
                        + "</form>";

                new MainForm().tampilkan(konten, request, response);

            } else {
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
            return "Pekerjaan Controller";
        }// </editor-fold>

    }
