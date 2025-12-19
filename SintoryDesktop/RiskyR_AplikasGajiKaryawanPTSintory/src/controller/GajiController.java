/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import javax.swing.JOptionPane;
import model.Karyawan;
import model.Pekerjaan;
import model.Gaji;
import view.FormLihatKaryawan;
import view.FormLihatPekerjaan;
import view.FormUtama;

/**
 *
 * @author risky
 */
public class GajiController {
    private final Karyawan karyawan = new Karyawan();
    private final Pekerjaan pekerjaan = new Pekerjaan();
    private final Gaji gaji = new Gaji();
    private final Karyawan modelKaryawan = new Karyawan();
    private final Pekerjaan modelPekerjaan = new Pekerjaan();
    private final Gaji modelGaji = new Gaji();
    private FormLihatKaryawan formLihatKaryawan;
    private FormLihatPekerjaan formLihatPekerjaan;
    public void tampilkanLaporanKaryawan() {
        modelKaryawan.cetakLaporan();
    }
    
    public void tampilkanLaporanPekerjaan() {
        modelPekerjaan.cetakLaporan();
    }
    
    public void tampilkanLaporanGaji() {
        modelGaji.cetakLaporan();
    }


    public void cariKaryawan(javax.swing.JTextField ktp) {
        if (!ktp.getText().isEmpty()) {
            if (karyawan.baca(ktp.getText())) {
                FormUtama.formGaji.setNama(karyawan.getNama());
                FormUtama.formGaji.setRuang(Integer.toString(karyawan.getRuang()));
                FormUtama.formGaji.clearGajiTable();

                int jumlahGaji = 0;
                if (gaji.baca(ktp.getText())) {
                    Object[][] listGaji = gaji.getListGaji();
                    FormUtama.formGaji.clearGajiTable();

                    if (listGaji.length > 0) {
                        for (Object[] listGaji1 : listGaji) {
                            if (!((String) listGaji1[0]).isEmpty()) {
                                String namaPekerjaan = "";
                                if (pekerjaan.baca((String) listGaji1[0])) {
                                    namaPekerjaan = pekerjaan.getNamaPekerjaan();
                                }
                                FormUtama.formGaji.setTambahGaji(new Object[]{listGaji1[0], namaPekerjaan, listGaji1[1], listGaji1[2], listGaji1[3]});
                                jumlahGaji++;
                            }
                        }
                    }
                }

                if (jumlahGaji == 0) {
                    FormUtama.formGaji.setTambahGaji(new Object[]{});
                }
            } else {
                FormUtama.formGaji.setNama("");
                FormUtama.formGaji.setRuang("");
                FormUtama.formGaji.clearGajiTable();
                FormUtama.formGaji.setTambahGaji(new Object[]{});
                JOptionPane.showMessageDialog(null, karyawan.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null, "KTP tidak boleh kosong\n", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void tampilkanFormLihatKaryawan() {
        formLihatKaryawan = new FormLihatKaryawan(null, true);
        if (karyawan.bacaData()) {
            formLihatKaryawan.tampilkanData(karyawan.getList());
            formLihatKaryawan.setVisible(true);

            if (!formLihatKaryawan.getKtpDipilih().isEmpty()) {
                if (karyawan.baca(formLihatKaryawan.getKtpDipilih())) {
                    FormUtama.formGaji.setKtp(karyawan.getKtp());
                    FormUtama.formGaji.setNama(karyawan.getNama());
                    FormUtama.formGaji.setRuang(Integer.toString(karyawan.getRuang()));
                    FormUtama.formGaji.clearGajiTable();

                    int jumlahGaji = 0;
                    if (gaji.baca(formLihatKaryawan.getKtpDipilih())) {
                        Object[][] listGaji = gaji.getListGaji();
                        FormUtama.formGaji.clearGajiTable();

                        if (listGaji.length > 0) {
                            for (Object[] listGaji1 : listGaji) {
                                if (!((String) listGaji1[0]).isEmpty()) {
                                    String namaPekerjaan = "";
                                    if (pekerjaan.baca((String) listGaji1[0])) {
                                        namaPekerjaan = pekerjaan.getNamaPekerjaan();
                                    }
                                    FormUtama.formGaji.setTambahGaji(new Object[]{listGaji1[0], namaPekerjaan, listGaji1[1], listGaji1[2], listGaji1[3]});
                                    jumlahGaji++;
                                }
                            }
                        }
                    }

                    if (jumlahGaji == 0) {
                        FormUtama.formGaji.setTambahGaji(new Object[]{});
                    }
                } else {
                    JOptionPane.showMessageDialog(null, karyawan.getPesan());
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, karyawan.getPesan());
        }
    }

    public void tampilkanFormLihatPekerjaan() {
        formLihatPekerjaan = new FormLihatPekerjaan(null, true);
        if (pekerjaan.bacaData()) {
            formLihatPekerjaan.tampilkanData(pekerjaan.getList());
            formLihatPekerjaan.setVisible(true);

            if (!formLihatPekerjaan.getKodePekerjaanDipilih().isEmpty()) {
                if (pekerjaan.baca(formLihatPekerjaan.getKodePekerjaanDipilih())) {
                    FormUtama.formGaji.setTambahGaji(new Object[]{pekerjaan.getKodePekerjaan(), pekerjaan.getNamaPekerjaan(), "", "", ""});
                } else {
                    FormUtama.formGaji.setTambahGaji(new Object[]{formLihatPekerjaan.getKodePekerjaanDipilih(), "", "", "", ""});
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, pekerjaan.getPesan());
        }
    }

    public void cariPekerjaan(String kodePekerjaan) {
        if (pekerjaan.baca(kodePekerjaan)) {
            FormUtama.formGaji.setNamaPekerjaan(pekerjaan.getNamaPekerjaan());
        } else {
            FormUtama.formGaji.setNamaPekerjaan("");
            JOptionPane.showMessageDialog(null, pekerjaan.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

// Di dalam file: GajiController.java

public void simpan(javax.swing.JTextField ktp, javax.swing.JTable gajiTable) {
    if (ktp.getText().isEmpty()) {
        JOptionPane.showMessageDialog(null, "KTP tidak boleh kosong\n", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        return; // Hentikan jika KTP kosong
    }

    gaji.setKtp(ktp.getText());
    
    // Ganti Object[][] menjadi tipe yang lebih spesifik jika memungkinkan,
    // atau lakukan parsing di sini.
    Object[][] listGaji = new Object[gajiTable.getRowCount()][4];

    try {
        for (int i = 0; i < gajiTable.getRowCount(); i++) {
            // Pastikan data tidak null sebelum diambil
            if (gajiTable.getValueAt(i, 0) == null) {
                JOptionPane.showMessageDialog(null, "Baris " + (i+1) + " tidak memiliki Kode Pekerjaan.");
                return; // Batalkan simpan
            }

            // [0] Kode (String)
            listGaji[i][0] = gajiTable.getValueAt(i, 0).toString();

            // [1] Gaji Bersih (Double/Angka)
            listGaji[i][1] = Double.parseDouble(gajiTable.getValueAt(i, 2).toString());
            
            // [2] Gaji Kotor (Double/Angka)
            listGaji[i][2] = Double.parseDouble(gajiTable.getValueAt(i, 3).toString());
            
            // [3] Tunjangan (Double/Angka)
            listGaji[i][3] = Double.parseDouble(gajiTable.getValueAt(i, 4).toString());
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Data Gaji/Tunjangan harus berupa angka!\nPastikan tidak ada yang kosong.");
        return; // Batalkan simpan jika format angka salah
    } catch (NullPointerException e) {
        JOptionPane.showMessageDialog(null, "Semua kolom gaji harus diisi, tidak boleh kosong!");
        return; // Batalkan simpan jika ada data null
    }

    gaji.setListGaji(listGaji);

    if (gaji.simpan()) {
        // Ini akan berjalan HANYA jika gaji.simpan() benar-benar sukses
        FormUtama.formGaji.setKtp("");
        FormUtama.formGaji.setNama("");
        FormUtama.formGaji.setRuang("");
        FormUtama.formGaji.clearGajiTable();
        FormUtama.formGaji.setTambahGaji(new Object[]{});
        JOptionPane.showMessageDialog(null, "Data gaji berhasil disimpan."); // Tambahkan notifikasi sukses
    } else {
        // Ini akan menampilkan error dari database
        JOptionPane.showMessageDialog(null, gaji.getPesan(), "Error Simpan", JOptionPane.ERROR_MESSAGE);
    }
}

    public void cetakLaporan(javax.swing.JComboBox ruangComboBox) {
        int ruang = 0;
        if (ruangComboBox.getSelectedIndex() > 0) {
            ruang = Integer.parseInt(ruangComboBox.getSelectedItem().toString());
        }

        if (!gaji.cetakLaporan(ruang)) {
            JOptionPane.showMessageDialog(null, gaji.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}
