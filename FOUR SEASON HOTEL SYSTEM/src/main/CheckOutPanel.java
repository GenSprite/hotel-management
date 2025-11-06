package main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import main.MainFrame;

public class CheckOutPanel extends JPanel {
    private JTextField roomField;
    private JTextField guestField;
    private int selectedRating = 0;  // Store the selected rating

    public CheckOutPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(255, 251, 204));

        JLabel titleLabel = new JLabel("Check Out a Guest", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180)); // Dark blue color
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBackground(new Color(255, 251, 204));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel roomLabel = new JLabel("Room Number:");
        roomLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        roomLabel.setForeground(new Color(70, 130, 180)); // Dark blue color

        roomField = new JTextField();
        roomField.setFont(new Font("Arial", Font.PLAIN, 24));
        roomField.setBackground(new Color(240, 240, 240)); // Light gray background
        roomField.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150))); // Light gray border
        roomField.addKeyListener(new EnterKeyListener());

        JLabel guestLabel = new JLabel("Guest Name:");
        guestLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        guestLabel.setForeground(new Color(70, 130, 180)); // Dark blue color

        guestField = new JTextField();
        guestField.setFont(new Font("Arial", Font.PLAIN, 24));
        guestField.setBackground(new Color(240, 240, 240)); // Light gray background
        guestField.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150))); // Light gray border
        guestField.addKeyListener(new EnterKeyListener());

        formPanel.add(roomLabel);
        formPanel.add(roomField);
        formPanel.add(guestLabel);
        formPanel.add(guestField);

        add(formPanel, BorderLayout.CENTER);

        JButton checkOutButton = new JButton("Check Out");
        checkOutButton.setFont(new Font("Arial", Font.BOLD, 24));
        checkOutButton.setForeground(Color.WHITE); // White text color
        checkOutButton.setBackground(new Color(70, 130, 180)); // Dark blue background
        checkOutButton.setFocusPainted(false); // Remove focus border
        checkOutButton.addActionListener(new CheckOutActionListener());
        add(checkOutButton, BorderLayout.SOUTH);
    }

    private class EnterKeyListener implements KeyListener {
        @Override
        public void keyTyped(KeyEvent e) {}

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                performCheckOut();
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {}
    }

    private class CheckOutActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            performCheckOut();
        }
    }

    private void performCheckOut() {
        String roomNumber = roomField.getText();
        String guestName = guestField.getText().trim(); // Trim to remove any leading/trailing whitespace

        // Check if the room is occupied (room exists in the map)
        if (!RoomMonitorPanel.roomCardDigitsMap.containsKey(roomNumber)) {
            JOptionPane.showMessageDialog(CheckOutPanel.this, "Room number is not occupied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Normalize guestName to lowercase (or uppercase) to make the comparison case-insensitive
        guestName = guestName.toLowerCase(); // Or guestName.toUpperCase() if you prefer uppercase

        // Retrieve the last four digits from the roomCardDigitsMap
        String lastFourDigits = RoomMonitorPanel.roomCardDigitsMap.getOrDefault(roomNumber, "");

        // Prompt user to enter the last four digits for verification
        String enteredLastFourDigits = JOptionPane.showInputDialog(this, "Please enter the last 4 digits of your card:");

        // Validate last four digits
        if (enteredLastFourDigits == null || !enteredLastFourDigits.equals(lastFourDigits)) {
            JOptionPane.showMessageDialog(CheckOutPanel.this, "Last 4 digits do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (MainFrame.checkOutGuest(roomNumber, guestName)) {
            JOptionPane.showMessageDialog(CheckOutPanel.this, "Guest checked out successfully.");
            showRatingDialog();  // Show the rating dialog after successful check-out
            clearFields();
            // Retrieve the parent JFrame of the panel
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose(); // Close the JFrame
            }
        } else {
            JOptionPane.showMessageDialog(CheckOutPanel.this, "Check-out failed. Please check the room number and guest name.", "Error", JOptionPane.ERROR_MESSAGE);
            clearFields();
        }
    }

    private void showRatingDialog() {
        JPanel ratingPanel = new JPanel();
        ratingPanel.setLayout(new BoxLayout(ratingPanel, BoxLayout.Y_AXIS));

        JLabel ratingLabel = new JLabel("Please rate your stay (1 to 5):");
        ratingLabel.setFont(new Font("Arial", Font.PLAIN, 25));
        ratingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ratingPanel.add(ratingLabel);

        // Panel to hold rating buttons
        JPanel ratingButtonsPanel = new JPanel();
        ratingButtonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Array to store the rating buttons
        JButton[] ratingButtons = new JButton[5];
        String[] ratingLabels = {"1", "2", "3", "4", "5"};

        // Create rating buttons without colors for the background
        for (int i = 0; i < 5; i++) {
            ratingButtons[i] = new JButton(ratingLabels[i]);
            ratingButtons[i].setFont(new Font("Arial", Font.BOLD, 20));
            ratingButtons[i].setForeground(Color.BLACK); // Default text color
            ratingButtons[i].setFocusPainted(false);
            ratingButtons[i].setPreferredSize(new Dimension(50, 50));
            ratingButtons[i].setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            ratingButtons[i].setBackground(new Color(240, 240, 240));  // Default background color

            // Change color on hover
            final int ratingIndex = i + 1;
            ratingButtons[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (selectedRating == 0) {
                        // Change the background to a darker gray when hovering
                        ratingButtons[ratingIndex - 1].setBackground(new Color(200, 200, 200));
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (selectedRating == 0) {
                        // Reset background to original color when mouse is not hovering
                        ratingButtons[ratingIndex - 1].setBackground(new Color(240, 240, 240));
                    }
                }
            });

            // Apply the selected rating effect
            ratingButtons[i].addActionListener(e -> {
                selectedRating = ratingIndex;
                // Apply color change based on the selected rating
                applyColorChange(ratingButtons, ratingIndex);
            });

            ratingButtonsPanel.add(ratingButtons[i]);
        }

        ratingPanel.add(ratingButtonsPanel);

        JLabel commentsLabel = new JLabel("Additional Suggestions/Comments:");
        commentsLabel.setFont(new Font("Arial", Font.PLAIN, 25));
        commentsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ratingPanel.add(commentsLabel);

        JTextArea commentsTextArea = new JTextArea(5, 20);
        commentsTextArea.setLineWrap(true);
        commentsTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(commentsTextArea);
        ratingPanel.add(scrollPane);

        int option = JOptionPane.showConfirmDialog(this, ratingPanel, "Rate Your Stay", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            // Process the selected rating and comments
            if (selectedRating == 0) {
                JOptionPane.showMessageDialog(this, "Please select a rating before submitting.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String comments = commentsTextArea.getText().trim();

            // Here you can process the rating and comments (e.g., save to a file or database)
            System.out.println("Rating: " + selectedRating);
            System.out.println("Comments: " + comments);

            JOptionPane.showMessageDialog(this, "Thank you for your feedback!", "Thank You", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Method to apply color change when a rating is selected
    private void applyColorChange(JButton[] ratingButtons, int selectedIndex) {
        for (int i = 0; i < 5; i++) {
            if (i == selectedIndex - 1) {
                // Change both text color and background when selected
                switch (selectedIndex) {
                    case 1:
                        ratingButtons[i].setForeground(Color.RED);
                        ratingButtons[i].setBackground(new Color(255, 204, 204));  // Light red background
                        break;
                    case 2:
                        ratingButtons[i].setForeground(Color.YELLOW);
                        ratingButtons[i].setBackground(new Color(255, 255, 153));  // Light yellow background
                        break;
                    case 3:
                        ratingButtons[i].setForeground(Color.ORANGE);
                        ratingButtons[i].setBackground(new Color(255, 204, 102));  // Light orange background
                        break;
                    case 4:
                        ratingButtons[i].setForeground(Color.GREEN);
                        ratingButtons[i].setBackground(new Color(204, 255, 204));  // Light green background
                        break;
                    case 5:
                        ratingButtons[i].setForeground(Color.BLUE);
                        ratingButtons[i].setBackground(new Color(153, 204, 255));  // Light blue background
                        break;
                }
            } else {
                ratingButtons[i].setForeground(Color.BLACK);
                ratingButtons[i].setBackground(new Color(240, 240, 240)); // Reset to default background
            }
        }
    }

    private void clearFields() {
        roomField.setText("");
        guestField.setText("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Optional: You can customize the painting of the panel background here if needed
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Check Out Panel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 250);

            CheckOutPanel checkOutPanel = new CheckOutPanel();
            frame.add(checkOutPanel);

            frame.setVisible(true);
        });
    }
}


