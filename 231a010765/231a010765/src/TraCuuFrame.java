import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TraCuuFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cbColumn;
    private JButton btnTimKiem;

    public TraCuuFrame() {
        setTitle("Quản Lý Sách");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        tableModel = new DefaultTableModel(new Object[]{"Mã Sách", "Tên Sách", "Chủ Đề", "Tác Giả", "Nhà XB"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel searchPanel = new JPanel();
        txtSearch = new JTextField(20);
        cbColumn = new JComboBox<>(new String[]{"Mã Sách", "Tên Sách", "Chủ Đề", "Tác Giả", "Nhà XB"});
        btnTimKiem = new JButton("Tra Cứu");

        searchPanel.add(new JLabel("Tìm kiếm:"));
        searchPanel.add(txtSearch);
        searchPanel.add(new JLabel("Trong cột:"));
        searchPanel.add(cbColumn);
        searchPanel.add(btnTimKiem);

        JButton btnXoa = new JButton("Xóa");
        JButton btnSua = new JButton("Sửa");
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnBack = new JButton("Quay lại Menu");

        JPanel panelButtons = new JPanel();
        panelButtons.add(btnXoa);
        panelButtons.add(btnSua);
        panelButtons.add(btnRefresh);
        panelButtons.add(btnBack);

        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelButtons, BorderLayout.SOUTH);

        loadData();

        btnRefresh.addActionListener(e -> loadData());

        btnTimKiem.addActionListener(e -> {
            String keyword = txtSearch.getText().trim();
            String selectedColumn = cbColumn.getSelectedItem().toString();
            String dbColumn = mapColumnNameToDB(selectedColumn);

            if (keyword.isEmpty()) {
                loadData();
            } else {
                searchByKeyword(dbColumn, keyword);
            }
        });

        btnXoa.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 dòng để xóa.");
                return;
            }
            String maSach = tableModel.getValueAt(selectedRow, 0).toString();

            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa sách mã: " + maSach + "?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                xoaSach(maSach);
                loadData();
            }
        });

        btnSua.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 dòng để sửa.");
                return;
            }
            String maSach = tableModel.getValueAt(selectedRow, 0).toString();
            String tenSach = tableModel.getValueAt(selectedRow, 1).toString();
            String chuDe = tableModel.getValueAt(selectedRow, 2).toString();
            String tacGia = tableModel.getValueAt(selectedRow, 3).toString();
            String nhaXB = tableModel.getValueAt(selectedRow, 4).toString();

            SuaSachFrame suasach = new SuaSachFrame(this, maSach, tenSach, chuDe, tacGia, nhaXB);
            suasach.setVisible(true);

            if (suasach.isUpdated()) {
                loadData();
            }
        });

        btnBack.addActionListener(e -> {
            dispose();
            new menu().setVisible(true);
        });
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM sach";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Object[] row = {
                        rs.getString("MaSach"),
                        rs.getString("TenSach"),
                        rs.getString("ChuDe"),
                        rs.getString("Tacgia"),
                        rs.getString("NhaXB")
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu: " + e.getMessage());
        }
    }

    private void xoaSach(String maSach) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM sach WHERE MaSach = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, maSach);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa sách thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy sách cần xóa!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi xóa sách: " + e.getMessage());
        }
    }

    private void searchByKeyword(String column, String keyword) {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM sach WHERE " + column + " LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                Object[] row = {
                        rs.getString("MaSach"),
                        rs.getString("TenSach"),
                        rs.getString("ChuDe"),
                        rs.getString("Tacgia"),
                        rs.getString("NhaXB")
                };
                tableModel.addRow(row);
            }

            if (!found) {
                JOptionPane.showMessageDialog(this, "Không có sách cần tìm!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tra cứu: " + e.getMessage());
        }
    }

    private String mapColumnNameToDB(String columnName) {
        switch (columnName) {
            case "Mã Sách": return "MaSach";
            case "Tên Sách": return "TenSach";
            case "Chủ Đề": return "ChuDe";
            case "Tác Giả": return "Tacgia";
            case "Nhà XB": return "NhaXB";
            default: return "MaSach";
        }
    }
}
