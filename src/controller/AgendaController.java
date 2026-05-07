package controller;

import database.DatabaseConnection;
import model.Agenda;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AgendaController {

    public void simpanAgenda(Agenda agenda) {
        String sql = "INSERT INTO agenda (judul, deskripsi, tanggal, jam, status) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, agenda.getJudul());
            ps.setString(2, agenda.getDeskripsi());
            ps.setString(3, agenda.getTanggal());
            ps.setString(4, agenda.getJam());
            ps.setString(5, agenda.getStatus());

            ps.executeUpdate();

            System.out.println("Agenda berhasil disimpan");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
