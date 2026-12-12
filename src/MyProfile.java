import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class MyProfile extends JFrame {
    private int userId;
    private JTextField nameField;
    private JTextField emailField;

    public MyProfile(int userId) {
        this.userId = userId;
        setTitle("CampusCart - My Profile");
        setSize(430, 250);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        panel.add(new JLabel("Full Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        emailField = new JTextField();
        panel.add(emailField);
        emailField.setEditable(false);

        JButton updateButton = new JButton("Update Name");
        JButton closeButton = new JButton("Close");
        panel.add(updateButton);
        panel.add(closeButton);

        add(panel);
        loadProfile();

        updateButton.addActionListener(e -> updateProfile());
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void loadProfile() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT full_name, email FROM users WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nameField.setText(rs.getString("full_name"));
                    emailField.setText(rs.getString("email"));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load profile: " + ex.getMessage());
        }
    }

    private void updateProfile() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.");
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE users SET full_name=? WHERE user_id=?")) {
            ps.setString(1, name);
            ps.setInt(2, userId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile updated. Please log in again to refresh the dashboard name.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Profile update failed: " + ex.getMessage());
        }
    }
}
