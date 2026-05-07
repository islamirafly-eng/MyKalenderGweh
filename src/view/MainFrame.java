package view;

import config.Koneksi;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MainFrame extends JFrame {

    JTable table;
    DefaultTableModel model;
    JTextField txtCari;

    public MainFrame() {
        setTitle("Aplikasi Agenda");
        setSize(950, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== MODEL TABEL =====
        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Judul");
        model.addColumn("Deskripsi");
        model.addColumn("Tanggal");
        model.addColumn("Jam");
        model.addColumn("Status");

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // ===== SEARCH =====
        txtCari = new JTextField(25);
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari: "));
        panelCari.add(txtCari);

        // ===== BUTTON =====
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit   = new JButton("Edit");
        JButton btnHapus  = new JButton("Hapus");

        JPanel panelBtn = new JPanel();
        panelBtn.add(btnTambah);
        panelBtn.add(btnEdit);
        panelBtn.add(btnHapus);

        add(panelCari, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelBtn, BorderLayout.SOUTH);

        loadData("");

        // ===== EVENT =====
        btnTambah.addActionListener(e -> new FormAgenda(this, null));
        btnEdit.addActionListener(e -> editData());
        btnHapus.addActionListener(e -> hapusData());

        // SEARCH REALTIME
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                loadData(txtCari.getText());
            }
            public void removeUpdate(DocumentEvent e) {
                loadData(txtCari.getText());
            }
            public void changedUpdate(DocumentEvent e) {
                loadData(txtCari.getText());
            }
        });

        setVisible(true);
    }

    // ================= LOAD DATA =================
    public void loadData(String keyword) {
        model.setRowCount(0);
        try {
            Connection c = Koneksi.getKoneksi();

            String sql = """
                SELECT * FROM agenda
                WHERE judul LIKE ?
                OR deskripsi LIKE ?
                OR status LIKE ?
            """;

            PreparedStatement p = c.prepareStatement(sql);
            String key = "%" + keyword + "%";
            p.setString(1, key);
            p.setString(2, key);
            p.setString(3, key);

            ResultSet r = p.executeQuery();

            while (r.next()) {
                model.addRow(new Object[]{
                        r.getInt("id"),
                        r.getString("judul"),
                        r.getString("deskripsi"),
                        r.getDate("tanggal"),
                        r.getTime("jam"),
                        r.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ================= HAPUS =================
    void hapusData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dulu!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        try {
            Connection c = Koneksi.getKoneksi();
            PreparedStatement p = c.prepareStatement(
                "DELETE FROM agenda WHERE id=?"
            );
            p.setInt(1, id);
            p.executeUpdate();
            loadData(txtCari.getText());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ================= EDIT =================
    void editData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang mau diedit!");
            return;
        }

        new FormAgenda(this, model.getDataVector().elementAt(row));
    }
}
