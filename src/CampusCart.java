import javax.swing.SwingUtilities;

public class CampusCart {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() 
        {
            public void run() 
            {
                new Login();
            }
        });
    }
}
