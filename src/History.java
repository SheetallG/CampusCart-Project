import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class History extends JFrame {
    private int userId;

    public History(int userId) {
        this.userId = userId;
        setTitle("CampusCart - History");
        setSize(850, 450);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Purchase History", createTablePanel(
            "SELECT purchase_id, product_name, purchase_price, purchase_date " +
            "FROM purchase_history WHERE buyer_name=(SELECT full_name FROM users WHERE user_id=?) " +
            "ORDER BY purchase_date DESC",
            new String[] {"Purchase ID", "Product", "Price (Rs.)", "Date"}));

        tabs.addTab("Selling History", createTablePanel(
            "SELECT purchase_id, product_name, buyer_name, purchase_price, purchase_date " +
            "FROM selling_history WHERE seller_name=(SELECT full_name FROM users WHERE user_id=?) " +
            "ORDER BY purchase_date DESC",
            new String[] {"Purchase ID", "Product", "Buyer", "Price (Rs.)", "Date"}));

        add(tabs, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        JPanel bottom = new JPanel();
        bottom.add(closeButton);
        add(bottom, BorderLayout.SOUTH);
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private JPanel createTablePanel(String sql, String[] columns) {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load history: " + ex.getMessage());
        }

        return panel;
    }
}
