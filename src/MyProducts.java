import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MyProducts extends JFrame {
    private int userId;
    private JTable table;
    private DefaultTableModel model;

    public MyProducts(int userId) {
        this.userId = userId;
        setTitle("CampusCart - My Listings");
        setSize(850, 450);
        setLocationRelativeTo(null);

        model = new DefaultTableModel(
            new String[] {"ID", "Product", "Price", "Condition", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);

        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel bottom = new JPanel();
        bottom.add(updateButton);
        bottom.add(deleteButton);
        bottom.add(refreshButton);
        bottom.add(closeButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        updateButton.addActionListener(e -> updateSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        refreshButton.addActionListener(e -> loadProducts());
        closeButton.addActionListener(e -> dispose());

        loadProducts();
        setVisible(true);
    }

    private void loadProducts() {
        model.setRowCount(0);
        String sql = "SELECT product_id, product_name, price, item_condition, status FROM products WHERE seller_id=? ORDER BY date_added DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                        rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getBigDecimal("price"), rs.getString("item_condition"),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load listings: " + ex.getMessage());
        }
    }

    private void updateSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }
        if (!"Available".equals(model.getValueAt(row, 4).toString())) {
            JOptionPane.showMessageDialog(this, "Only available products can be updated.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        String oldName = model.getValueAt(row, 1).toString();
        String oldPrice = model.getValueAt(row, 2).toString();
        String oldCondition = model.getValueAt(row, 3).toString();

        JTextField nameField = new JTextField(oldName);
        JTextField priceField = new JTextField(oldPrice);
        JComboBox<String> conditionBox = new JComboBox<String>(
            new String[] {"New", "Like New", "Good", "Fair"});
        conditionBox.setSelectedItem(oldCondition);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Product Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Condition:"));
        panel.add(conditionBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Update Product",
            JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
            if (nameField.getText().trim().isEmpty() || price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a product name and a valid positive price.");
            return;
        }

        String sql = "UPDATE products SET product_name=?, price=?, item_condition=? WHERE product_id=? AND seller_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText().trim());
            ps.setDouble(2, price);
            ps.setString(3, conditionBox.getSelectedItem().toString());
            ps.setInt(4, productId);
            ps.setInt(5, userId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product updated successfully.");
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }
        if (!"Available".equals(model.getValueAt(row, 4).toString())) {
            JOptionPane.showMessageDialog(this, "Sold products cannot be deleted.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Delete this product listing?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM products WHERE product_id=? AND seller_id=? AND status='Available'")) {
            ps.setInt(1, productId);
            ps.setInt(2, userId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product deleted.");
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }
}
