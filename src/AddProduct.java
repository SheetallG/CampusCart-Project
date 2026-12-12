import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class AddProduct extends JFrame {
    private int userId;
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryBox;
    private JTextField priceField;
    private JComboBox<String> conditionBox;

    public AddProduct(int userId) {
        this.userId = userId;
        setTitle("CampusCart - Add Product");
        setSize(500, 430);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        panel.add(new JLabel("Product Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Description:"));
        descriptionArea = new JTextArea(3, 20);
        panel.add(new JScrollPane(descriptionArea));

        panel.add(new JLabel("Category:"));
        categoryBox = new JComboBox<String>();
        panel.add(categoryBox);

        panel.add(new JLabel("Price (Rs.):"));
        priceField = new JTextField();
        panel.add(priceField);

        panel.add(new JLabel("Condition:"));
        conditionBox = new JComboBox<String>(new String[] {"New", "Like New", "Good", "Fair"});
        panel.add(conditionBox);

        JButton saveButton = new JButton("Save Product");
        JButton closeButton = new JButton("Close");
        panel.add(saveButton);
        panel.add(closeButton);

        add(panel);
        loadCategories();

        saveButton.addActionListener(e -> saveProduct());
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void loadCategories() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT category_id, category_name FROM categories ORDER BY category_name")) {
            while (rs.next()) 
            {
                categoryBox.addItem(rs.getInt("category_id") + " - " + rs.getString("category_name"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load categories: " + ex.getMessage());
        }
    }

    private void saveProduct() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || categoryBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Enter product name, category and price.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid price greater than zero.");
            return;
        }

        int categoryId = Integer.parseInt(categoryBox.getSelectedItem().toString().split(" - ")[0]);
        String sql = "INSERT INTO products(product_name, description, category_id, seller_id, price, item_condition) VALUES(?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, categoryId);
            ps.setInt(4, userId);
            ps.setDouble(5, price);
            ps.setString(6, conditionBox.getSelectedItem().toString());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product added successfully.");
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not add product: " + ex.getMessage());
        }
    }
}
