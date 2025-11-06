
package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class MainFrame extends JFrame {
    private static CardLayout cardLayout;
    private static JPanel mainPanel;
    private static RoomMonitorPanel roomMonitorPanel;
    private static CheckOutPanel checkOutPanel;
    private Image originalImage;
    private JLabel imageLabel;

    public MainFrame() {
        setTitle("Four Season Hotel (GROUP 2 FINALS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu mainMenu = new JMenu("Main");
        menuBar.add(mainMenu);

        JMenuItem mainMenuItem = new JMenuItem("Main");
        JMenuItem roomMonitorMenuItem = new JMenuItem("Room Monitor");

        mainMenuItem.addActionListener(e -> switchContent("Main"));
        roomMonitorMenuItem.addActionListener(e -> switchContent("Room Monitor"));

        mainMenu.add(mainMenuItem);
        mainMenu.add(roomMonitorMenuItem);
        setJMenuBar(menuBar);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createMainPanel(), "Main");
        roomMonitorPanel = new RoomMonitorPanel();
        mainPanel.add(roomMonitorPanel, "Room Monitor");

        add(mainPanel, BorderLayout.CENTER);

        JLabel statusBar = new JLabel("User: Administrator Date: " + java.time.LocalDate.now());
        add(statusBar, BorderLayout.SOUTH);

addComponentListener(new ComponentAdapter() {
    @Override
    public void componentResized(ComponentEvent e) {
        int width = getWidth();
        int height = getHeight();
        float baseSize = Math.min(width, height) / 40f;
        updateFonts(MainFrame.this, baseSize);

        // 🔒 Only scale if both width and height are > 0
        if (originalImage != null && imageLabel != null && width > 0 && height > 0) {
            int imgSize = (int) (Math.min(width, height) * 0.7);
            if (imgSize > 0) {
                Image scaled = originalImage.getScaledInstance(imgSize, imgSize, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaled));
            }
        }
    }
});


        setVisible(true);
    }

private JPanel createMainPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(new Color(173, 216, 230));

    String imagePath = "D:\\PROJECT JAVA\\JavaApplication49\\src\\main\\POGOLOGO.png";
    ImageIcon imageIcon = new ImageIcon(imagePath);
    originalImage = imageIcon.getImage();

    imageLabel = new JLabel(new ImageIcon(originalImage));
    imageLabel.setHorizontalAlignment(JLabel.CENTER);

    // ✅ Add the welcome message
    JLabel welcomeLabel = new JLabel("Welcome to Four Season Hotel!");
    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 28));
    welcomeLabel.setHorizontalAlignment(JLabel.CENTER);

    JButton checkInButton = new JButton("Check-in");
    checkInButton.setFont(new Font("Arial", Font.BOLD, 25));
    checkInButton.addActionListener(e -> switchContent("Room Monitor"));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.insets = new Insets(20, 20, 20, 20);

    gbc.gridy = 0;
    panel.add(welcomeLabel, gbc);  // ✅ Top text

    gbc.gridy = 1;
    panel.add(imageLabel, gbc);    // Image

    gbc.gridy = 2;
    panel.add(checkInButton, gbc); // Button

    return panel;
}


    private void switchContent(String item) {
        cardLayout.show(mainPanel, item);
    }

    public static boolean updateRoomStatus(String roomNumber, String guestName, int daysBooked) {
        return roomMonitorPanel.checkInGuest(roomNumber, guestName, daysBooked, null, null);
    }

    public static boolean checkOutGuest(String roomNumber, String guestName) {
        return roomMonitorPanel.checkOutGuest(roomNumber, guestName);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }

    public static boolean updateRoomStatus(String guestName, int daysBooked) {
        return false;
    }

    private void updateFonts(Component component, float baseSize) {
        if (component instanceof JComponent) {
            Font currentFont = component.getFont();
            if (currentFont != null) {
                component.setFont(currentFont.deriveFont(baseSize));
            }
        }

        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                updateFonts(child, baseSize);
            }
        }
    }
}
