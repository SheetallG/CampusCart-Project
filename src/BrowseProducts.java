import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BrowseProducts extends JFrame {
    private int userId;
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private JComboBox<String> conditionBox;

    public BrowseProducts(int userId) {
        this.userId = userId;
        setTitle("CampusCart - Browse Products");
        setSize(900, 500);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        categoryBox = new JComboBox<String>();
        conditionBox = new JComboBox<String>(new String[] 
            {"All Conditions", "New", "Like New", "Good", "Fair"}
        );
        JButton searchButton = new JButton("Search / Filter");
        JButton resetButton = new JButton("Reset");

        top.add(new JLabel("Name:"));
        top.add(searchField);
        top.add(new JLabel("Category:"));
        top.add(categoryBox);
        top.add(new JLabel("Condition:"));
        top.add(conditionBox);
        top.add(searchButton);
        top.add(resetButton);

        model = new DefaultTableModel(
            new String[]
             {"ID", "Product", "Category", "Price", "Condition", "Seller", "Seller ID"}, 0) {
            public boolean isCellEditable(int row, int column) 
            {
                 return false; 
            }
        };
        table = new JTable(model);

        JButton purchaseButton = new JButton("Purchase Selected Product");
        JButton closeButton = new JButton("Close");
        JPanel bottom = new JPanel();
        bottom.add(purchaseButton);
        bottom.add(closeButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        loadCategories();
        loadProducts("", 0, "All Conditions");

        searchButton.addActionListener(e -> {
            int categoryId = 0;
            if (categoryBox.getSelectedIndex() > 0) {
                categoryId = Integer.parseInt(categoryBox.getSelectedItem().toString().split(" - ")[0]);
            }
            loadProducts(searchField.getText().trim(), categoryId, conditionBox.getSelectedItem().toString());
        });

        resetButton.addActionListener(e -> {
            searchField.setText("");
            categoryBox.setSelectedIndex(0);
            conditionBox.setSelectedIndex(0);
            loadProducts("", 0, "All Conditions");
        });

        purchaseButton.addActionListener(e -> purchaseSelected());
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void loadCategories() {
        categoryBox.removeAllItems();
        categoryBox.addItem("All Categories");
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT category_id, category_name FROM categories ORDER BY category_name")) {
            while (rs.next()) {
                categoryBox.addItem(rs.getInt("category_id") + " - " + rs.getString("category_name"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load categories: " + ex.getMessage());
        }
    }

    private void loadProducts(String name, int categoryId, String condition) {
        model.setRowCount(0);

        String sql = "SELECT p.product_id, p.product_name, c.category_name, p.price, p.item_condition, u.full_name, p.seller_id " +
                     "FROM products p JOIN categories c ON p.category_id=c.category_id " +
                     "JOIN users u ON p.seller_id=u.user_id " +
                     "WHERE p.status='Available' AND p.seller_id<>? AND p.product_name LIKE ?";

        if (categoryId > 0) sql += " AND p.category_id=?";
        if (!"All Conditions".equals(condition)) sql += " AND p.item_condition=?";
        sql += " ORDER BY p.date_added DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int index = 1;
            ps.setInt(index++, userId);
            ps.setString(index++, "%" + name + "%");
            if (categoryId > 0) ps.setInt(index++, categoryId);
            if (!"All Conditions".equals(condition)) ps.setString(index++, condition);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                        rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("category_name"), rs.getBigDecimal("price"),
                        rs.getString("item_condition"), rs.getString("full_name"),
                        rs.getInt("seller_id")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load products: " + ex.getMessage());
        }
    }

    private void purchaseSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        int sellerId = (int) model.getValueAt(row, 6);
        double price = Double.parseDouble(model.getValueAt(row, 3).toString());

        int answer = JOptionPane.showConfirmDialog(this,
            "Purchase " + model.getValueAt(row, 1) + " for Rs. " + price + "?",
            "Confirm Purchase", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) return;

        String updateSql = "UPDATE products SET status='Sold' WHERE product_id=? AND status='Available' AND seller_id<>?";
        String insertSql = "INSERT INTO purchases(product_id, buyer_id, purchase_price) VALUES(?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement update = con.prepareStatement(updateSql);
                 PreparedStatement insert = con.prepareStatement(insertSql)) {

                update.setInt(1, productId);
                update.setInt(2, userId);
                int changed = update.executeUpdate();

                if (changed == 0) {
                    con.rollback();
                    JOptionPane.showMessageDialog(this, "This product is no longer available.");
                    loadProducts(searchField.getText().trim(), 0, "All Conditions");
                    return;
                }

                insert.setInt(1, productId);
                insert.setInt(2, userId);
                insert.setDouble(3, price);
                insert.executeUpdate();

                con.commit();
                JOptionPane.showMessageDialog(this, "Purchase completed successfully.");
                loadProducts(searchField.getText().trim(), 0, "All Conditions");
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Purchase failed: " + ex.getMessage());
        }
    }
}
