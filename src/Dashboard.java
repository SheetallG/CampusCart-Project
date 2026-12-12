import java.awt.*;
import javax.swing.*;

public class Dashboard extends JFrame {
    private int userId;
    private String userName;

    public Dashboard(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;

        setTitle("CampusCart - Dashboard");
        setSize(600, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10, 15));
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("Welcome to CampusCart, " + userName);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        main.add(heading, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 12, 12));
        JButton browseButton = new JButton("Browse Products");
        JButton addButton = new JButton("Add Product");
        JButton manageButton = new JButton("My Listings");
        JButton historyButton = new JButton("Purchase / Selling History");
        JButton profileButton = new JButton("My Profile");
        JButton logoutButton = new JButton("Logout");

        buttons.add(browseButton);
        buttons.add(addButton);
        buttons.add(manageButton);
        buttons.add(historyButton);
        buttons.add(profileButton);
        buttons.add(logoutButton);

        main.add(buttons, BorderLayout.CENTER);
        add(main);

        browseButton.addActionListener(e -> new BrowseProducts(userId));
        addButton.addActionListener(e -> new AddProduct(userId));
        manageButton.addActionListener(e -> new MyProducts(userId));
        historyButton.addActionListener(e -> new History(userId));
        profileButton.addActionListener(e -> new MyProfile(userId));
        logoutButton.addActionListener(e -> {
            new Login();
            dispose();
        });

        setVisible(true);
    }
}
