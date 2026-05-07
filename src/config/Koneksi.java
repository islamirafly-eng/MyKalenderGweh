package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class Koneksi {

    private static Connection koneksi;

    public static Connection getKoneksi() {
        if (koneksi == null) {
            try {
                // WAJIB: load driver
                Class.forName("com.mysql.cj.jdbc.Driver");

                String url = "jdbc:mysql://localhost:3306/my_kalender_gweh"
                        + "?useSSL=false"
                        + "&allowPublicKeyRetrieval=true"
                        + "&serverTimezone=UTC";

                String user = "root";
                String pass = ""; // Laragon default kosong

                koneksi = DriverManager.getConnection(url, user, pass);
                System.out.println("Koneksi database BERHASIL");
            } catch (Exception e) {
                System.out.println("Koneksi database GAGAL");
                e.printStackTrace();
            }
        }
        return koneksi;
    }
}
