package view;

import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Vector;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import config.Koneksi;

public class FormAgenda extends JFrame {

    JTextField txtJudul, txtTanggal, txtJam, txtStatus;
    JTextArea txtDeskripsi;
    JButton btnSimpan;

    MainFrame parent;
    Integer id = null;

    public FormAgenda(MainFrame parent, Vector data) {
        this.parent = parent;

        setTitle(data == null ? "Tambah Agenda" : "Edit Agenda");
        setSize(420, 420);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2, 5, 5));

        txtJudul = new JTextField();
        txtDeskripsi = new JTextArea();
        txtTanggal = new JTextField("YYYY-MM-DD");
        txtJam = new JTextField("HH:MM:SS");
        txtStatus = new JTextField();

        btnSimpan = new JButton(data == null ? "Simpan" : "Update");

        add(new JLabel("Judul"));
        add(txtJudul);
        add(new JLabel("Deskripsi"));
        add(new JScrollPane(txtDeskripsi));
        add(new JLabel("Tanggal"));
        add(txtTanggal);
        add(new JLabel("Jam"));
        add(txtJam);
        add(new JLabel("Status"));
        add(txtStatus);
        add(btnSimpan);

        // MODE EDIT
        if (data != null) {
            id = Integer.parseInt(data.get(0).toString());
            txtJudul.setText(data.get(1).toString());
            txtDeskripsi.setText(data.get(2).toString());
            txtTanggal.setText(data.get(3).toString());
            txtJam.setText(data.get(4).toString());
            txtStatus.setText(data.get(5).toString());
        }

        btnSimpan.addActionListener(e -> simpan());

        setVisible(true);
    }

    // ================= VALIDASI =================
    boolean validasiInput() {
        if (txtJudul.getText().trim().isEmpty() ||
            txtDeskripsi.getText().trim().isEmpty() ||
            txtTanggal.getText().trim().isEmpty() ||
            txtJam.getText().trim().isEmpty() ||
            txtStatus.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Semua field wajib diisi!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validasi tanggal YYYY-MM-DD
        if (!Pattern.matches("\\d{4}-\\d{2}-\\d{2}", txtTanggal.getText())) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal harus YYYY-MM-DD",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validasi jam HH:MM:SS
        if (!Pattern.matches("\\d{2}:\\d{2}:\\d{2}", txtJam.getText())) {
            JOptionPane.showMessageDialog(this,
                    "Format jam harus HH:MM:SS",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    // ================= SIMPAN / UPDATE =================
    void simpan() {
        if (!validasiInput()) return;

        try {
            Connection c = Koneksi.getKoneksi();
            PreparedStatement p;

            if (id == null) {
                // INSERT
                p = c.prepareStatement(
                    "INSERT INTO agenda (judul, deskripsi, tanggal, jam, status) VALUES (?,?,?,?,?)"
                );
            } else {
                // UPDATE
                p = c.prepareStatement(
                    "UPDATE agenda SET judul=?, deskripsi=?, tanggal=?, jam=?, status=? WHERE id=?"
                );
            }

            p.setString(1, txtJudul.getText());
            p.setString(2, txtDeskripsi.getText());
            p.setString(3, txtTanggal.getText());
            p.setString(4, txtJam.getText());
            p.setString(5, txtStatus.getText());

            if (id != null) {
                p.setInt(6, id);
            }

            p.executeUpdate();
            parent.loadData("");
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
