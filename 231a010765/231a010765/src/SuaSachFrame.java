import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SuaSachFrame extends JDialog {
    private JTextField txtTenSach, txtChuDe, txtTacgia, txtNhaXB;
    private String maSach;
    private boolean updated = false;
    private void clearFields() {
    this.maSach="";
    txtTenSach.setText("");
    txtChuDe.setText("");
    txtTacgia.setText("");
    txtNhaXB.setText("");
}

    public SuaSachFrame(Frame parent, String maSach, String tenSach, String chuDe, String tacGia, String nhaXB) {
        super(parent, "Sửa Thông Tin Sách", true);
        this.maSach = maSach;

        txtTenSach = new JTextField(tenSach, 20);
        txtChuDe = new JTextField(chuDe, 20);
        txtTacgia = new JTextField(tacGia, 20);
        txtNhaXB = new JTextField(nhaXB, 20);

        JButton btnSave = new JButton("Lưu");
        JButton btnCancel = new JButton("Hủy");

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.add(new JLabel("Mã Sách:"));
        panel.add(new JLabel(maSach));
        panel.add(new JLabel("Tên Sách:"));
        panel.add(txtTenSach);
        panel.add(new JLabel("Chủ Đề:"));
        panel.add(txtChuDe);
        panel.add(new JLabel("Tác Giả:"));
        panel.add(txtTacgia);
        panel.add(new JLabel("Nhà XB:"));
        panel.add(txtNhaXB);

        JPanel panelButtons = new JPanel();
        panelButtons.add(btnSave);
        panelButtons.add(btnCancel);

        add(panel, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);

        btnSave.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE sach SET TenSach = ?, ChuDe = ?, Tacgia = ?, NhaXB = ? WHERE MaSach = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, txtTenSach.getText());
                stmt.setString(2, txtChuDe.getText());
                stmt.setString(3, txtTacgia.getText());
                stmt.setString(4, txtNhaXB.getText());
                stmt.setString(5, maSach);
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                    updated = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        });

        btnCancel.addActionListener(e -> dispose());
    }

    public boolean isUpdated() {
        return updated;
    }
}
