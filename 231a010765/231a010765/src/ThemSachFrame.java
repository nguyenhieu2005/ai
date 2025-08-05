import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ThemSachFrame extends JFrame {
    private JTextField txtMaSach, txtTenSach, txtChuDe, txtTacGia, txtNhaXB;

    public ThemSachFrame() {
        setTitle("Thêm Sách Mới");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        txtMaSach = new JTextField(20);
        txtTenSach = new JTextField(20);
        txtChuDe = new JTextField(20);
        txtTacGia = new JTextField(20);
        txtNhaXB = new JTextField(20);

        JButton btnThem = new JButton("Thêm");
        JButton btnBack = new JButton("Quay lại Menu");

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.add(new JLabel("Mã Sách:"));
        panel.add(txtMaSach);
        panel.add(new JLabel("Tên Sách:"));
        panel.add(txtTenSach);
        panel.add(new JLabel("Chủ Đề:"));
        panel.add(txtChuDe);
        panel.add(new JLabel("Tác Giả:"));
        panel.add(txtTacGia);
        panel.add(new JLabel("Nhà XB:"));
        panel.add(txtNhaXB);
        panel.add(btnThem);
        panel.add(btnBack);

        add(panel);

        btnThem.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO sach (MaSach, TenSach, ChuDe, TacGia, NhaXB) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, txtMaSach.getText());
                stmt.setString(2, txtTenSach.getText());
                stmt.setString(3, txtChuDe.getText());
                stmt.setString(4, txtTacGia.getText());
                stmt.setString(5, txtNhaXB.getText());
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Thêm sách thành công!");
                } else {
                    JOptionPane.showMessageDialog(this, "Thêm sách thất bại!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        });

        btnBack.addActionListener(e -> {
            dispose();
            new menu().setVisible(true);
        });
    }
}
