/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import javax.swing.JOptionPane;

/**
 *
 * @author risky
 */
public class PesanDialog {
    public static void pesan(String pesan){
        JOptionPane.showMessageDialog(null, pesan);
    }
    
    //menampilkan pesan error
    public static void pesanError(String pesan) {
        JOptionPane.showMessageDialog(null, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    //menampilkan pesan konfirmasi
    public static boolean konfirmasi(String pesan) {
        int hasil = JOptionPane.showConfirmDialog(null, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION);
        return hasil == JOptionPane.YES_OPTION;
    }

    public int tampilkanPilihan(String kode_pekerjaan_sudah_adaApakah_data_diper, String konfirmasi, Object[] object) {
        int pilihan = JOptionPane.showOptionDialog(
        null, 
        konfirmasi,  // Pesan konfirmasi
        "Konfirmasi",  // Judul dialog
        JOptionPane.YES_NO_OPTION,  // Pilihan yang tersedia
        JOptionPane.QUESTION_MESSAGE,  // Tipe pesan
        null,  // Ikon (opsional)
        object,  // Pilihan yang ingin ditampilkan (misalnya array string)
        object[0] // Pilihan default
    );
    return pilihan;
    }
}
