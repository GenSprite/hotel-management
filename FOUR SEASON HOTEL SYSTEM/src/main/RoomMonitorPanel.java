package main;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

import main.CheckOutPanel;

public class RoomMonitorPanel extends JPanel {
    private JPanel roomPanel;
    private JComboBox<String> roomTypeCombo;
    private List<JPanel> allRooms;
    private List<String> originalRoomLabels;
    private Set<String> occupiedRooms;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // Map to store last four digits of the card for each room
    public static Map<String, String> roomCardDigitsMap = new HashMap<>();

    public RoomMonitorPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(235, 245, 255));

        // Filter panel setup with check-in and check-out times
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(new Color(51, 153, 255));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        // View Amenities Button
        JButton viewAmenitiesButton = new JButton("View Amenities");
        viewAmenitiesButton.setFont(new Font("Arial", Font.BOLD, 16));
        viewAmenitiesButton.setForeground(Color.WHITE);
        viewAmenitiesButton.setBackground(new Color(70, 130, 180)); // dark blue
        viewAmenitiesButton.setFocusPainted(false);
        viewAmenitiesButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAmenitiesButton.addActionListener(e -> {
            try {
        Desktop.getDesktop().browse(new java.net.URI("https://gensprite.github.io/HotelGrande/"));
            } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Unable to open website.", "Error", JOptionPane.ERROR_MESSAGE);
    }
});

// Add the button to the filter panel (column 0)
gbc.gridx = 0;
gbc.gridy = 0;
filterPanel.add(viewAmenitiesButton, gbc);


        JLabel roomTypeLabel = new JLabel("Room Type:");
        roomTypeLabel.setFont(new Font("Arial", Font.BOLD, 25));
        roomTypeLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        filterPanel.add(roomTypeLabel, gbc);

        roomTypeCombo = new JComboBox<>(new String[]{"All", "Economy", "Family", "Executive"});
        roomTypeCombo.setFont(new Font("Arial", Font.PLAIN, 25));
        gbc.gridx = 1;
        gbc.gridy = 0;
        filterPanel.add(roomTypeCombo, gbc);

        // Add Checkout Button
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 25));
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.setBackground(new Color(70, 130, 180)); // Dark blue background
        checkoutButton.setFocusPainted(false); // Remove focus border
        checkoutButton.addActionListener(e -> openCheckoutPanel());
        gbc.gridx = 4;
        gbc.gridy = 0;
        filterPanel.add(checkoutButton, gbc);

        add(filterPanel, BorderLayout.NORTH);

        // Room panel setup
        roomPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        roomPanel.setBackground(new Color(235, 245, 255));
        roomPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[][] rooms = {
                {"101", "Economy"}, {"102", "Economy"}, {"103", "Economy"},
                {"201", "Family"}, {"202", "Family"}, {"203", "Family"},
                {"301", "Executive"}, {"302", "Executive"}, {"303", "Executive"}
        };

        allRooms = new ArrayList<>();
        originalRoomLabels = new ArrayList<>();
        occupiedRooms = new HashSet<>();

        for (String[] room : rooms) {
            JPanel roomPanelItem = createRoomPanel(room[0], room[1]);
            allRooms.add(roomPanelItem);
            originalRoomLabels.add(room[1]);
            roomPanel.add(roomPanelItem);
        }

        add(roomPanel, BorderLayout.CENTER);

        roomTypeCombo.addItemListener(new FilterListener());
    }
    private String getRoomDetails(String roomNumber, String roomType) {
        // Here you can add the detailed description of the room, including amenities and inclusions
        String roomDetails = "Room Type: " + roomType + "\n";
        roomDetails += "Rate: $" + getRoomRate(roomType) + "\n";
        
        // Room amenities/inclusions based on room type
        switch (roomType) {
            case "Executive":
                roomDetails += "View: Pool View\n";
                roomDetails += "Inclusions: King-sized bed, Balcony, Free Wi-Fi, TV, Mini Fridge, Complimentary Breakfast\n";
                break;
            case "Family":
                roomDetails += "View: Garden View\n";
                roomDetails += "Inclusions: Queen-sized bed, Free Wi-Fi, TV, Mini Fridge, Complimentary Breakfast\n";
                break;
            case "Economy":
                roomDetails += "View: City View\n";
                roomDetails += "Inclusions: Twin beds, Free Wi-Fi, TV, Mini Fridge\n";
                break;
            default:
                roomDetails += "Inclusions: Standard room amenities\n";
        }
        
        return roomDetails;
    }
    private JPanel createRoomPanel(String roomNumber, String roomType) {
        JPanel roomPanelItem = new JPanel(new BorderLayout());
        roomPanelItem.setBackground(new Color(200, 230, 255));
        roomPanelItem.setPreferredSize(new Dimension(200, 150));

        Border border = BorderFactory.createLineBorder(new Color(0, 128, 255), 2);
        // ITO YUNG ROOM NUMBER FONT
        TitledBorder titledBorder = BorderFactory.createTitledBorder(border, "Room " + roomNumber, TitledBorder.CENTER, TitledBorder.TOP, new Font("Arial", Font.BOLD, 30), new Color(0, 100, 255));
        roomPanelItem.setBorder(titledBorder);

        JLabel roomLabel = new JLabel("Room Type: " + roomType, SwingConstants.CENTER);
        roomLabel.setFont(new Font("Arial", Font.PLAIN, 30));
        roomPanelItem.add(roomLabel, BorderLayout.CENTER);

        // Create a label for the room rate and add it to the bottom of the panel
        JLabel roomRateLabel = new JLabel("Rate: $" + getRoomRate(roomType), SwingConstants.CENTER);
        roomRateLabel.setFont(new Font("Arial", Font.PLAIN, 30));
        roomRateLabel.setForeground(new Color(0, 128, 0)); // Green color for rates
        roomPanelItem.add(roomRateLabel, BorderLayout.SOUTH); // Add the rate label at the bottom

        roomPanelItem.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
             // Get room details including inclusions and amenities
                String roomDetails = getRoomDetails(roomNumber, roomType);

                // Prepare the message with room details, inclusions, and check-in confirmation
                String message = "Do you want to check-in to Room " + roomNumber + "?\n\n" + roomDetails;
                
                int option = JOptionPane.showConfirmDialog(RoomMonitorPanel.this, "Do you want to check-in to Room " + message+ "", "Check-In Confirmation", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    performCheckIn(roomNumber, roomLabel);
                   
                }
            }
        });

        return roomPanelItem;
    }
    
    private int getRoomRate(String roomType) {
        switch (roomType) {
            case "Economy":
                return 50;
            case "Family":
                return 100;
            case "Executive":
                return 150;
            default:
                return 0; // Default case, although not likely to occur
                
        }
    }
    
    private void performCheckIn(String roomNumber, JLabel roomLabel) {
        if (isRoomOccupied(roomNumber)) {
            JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Room is already occupied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Guest Name and Days to Book section
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        inputPanel.add(new JLabel("Room Type:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.LINE_START;
        JLabel roomTypeLabel = new JLabel(roomLabel.getText().substring(11));
        inputPanel.add(roomTypeLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.LINE_END;
        inputPanel.add(new JLabel("Guest Name:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField guestNameField = new JTextField(20);
        inputPanel.add(guestNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        inputPanel.add(new JLabel("Days to Book:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField daysBookedField = new JTextField(20);
        inputPanel.add(daysBookedField, gbc);

        // Payment method selection
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_END;
        inputPanel.add(new JLabel("Payment Method:"), gbc);

        JComboBox<String> paymentMethodCombo = new JComboBox<>(new String[]{"Credit Card", "Debit Card"});
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_START;
        inputPanel.add(paymentMethodCombo, gbc);

        // Card number input
        gbc.gridx = 0;
        gbc.gridy = 4;
        inputPanel.add(new JLabel("Card Number (12 digits):"), gbc);

        JTextField cardNumberField = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 4;
        inputPanel.add(cardNumberField, gbc);

        // Expiration date input
        gbc.gridx = 0;
        gbc.gridy = 5;
        inputPanel.add(new JLabel("Expiration Date (MM/YY):"), gbc);

        JTextField expirationDateField = new JTextField(7);
        gbc.gridx = 1;
        gbc.gridy = 5;
        inputPanel.add(expirationDateField, gbc);

        // Add listeners to format input
        cardNumberField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = cardNumberField.getText().replaceAll("[^\\d]", "");
                if (text.length() > 12) {
                    text = text.substring(0, 12); // Limit to 12 digits
                }
                String formattedText = text.replaceAll("(.{4})(?=.)", "$1-");
                cardNumberField.setText(formattedText);
            }
        });

        expirationDateField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = expirationDateField.getText().replaceAll("[^\\d]", "");
                if (text.length() > 4) {
                    text = text.substring(0, 4); // Limit to 4 digits
                }
                if (text.length() > 2) {
                    text = text.substring(0, 2) + "/" + text.substring(2); // Add '/' after MM
                }
                expirationDateField.setText(text);
            }
        });

        int result = JOptionPane.showConfirmDialog(RoomMonitorPanel.this, inputPanel, "Guest and Payment Details", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String guestName = guestNameField.getText().trim();
            String daysBookedText = daysBookedField.getText().trim();
            String paymentMethod = (String) paymentMethodCombo.getSelectedItem();
            String cardNumber = cardNumberField.getText().trim();
            String expirationDate = expirationDateField.getText().trim();

            
            // Validate input
            if (guestName.isEmpty()) {
                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Please enter a guest name.", "Error", JOptionPane.ERROR_MESSAGE);
                performCheckIn(roomNumber, roomLabel);
            } else if (!guestName.matches("[a-zA-Z ]+")) {
                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Guest name can only contain alphabetic characters and spaces.", "Error", JOptionPane.ERROR_MESSAGE);
                performCheckIn(roomNumber, roomLabel);
            } else if (daysBookedText.isEmpty()) {
                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Please enter the number of days to book.", "Error", JOptionPane.ERROR_MESSAGE);
                performCheckIn(roomNumber, roomLabel);
            } else if (cardNumber.isEmpty()) {
                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Please enter Card Number.", "Error", JOptionPane.ERROR_MESSAGE);
                performCheckIn(roomNumber, roomLabel);
            } else if (expirationDate.isEmpty()) {
                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Please enter Exp Date.", "Error", JOptionPane.ERROR_MESSAGE);
                performCheckIn(roomNumber, roomLabel);   
            }
            else {
                guestName = capitalizeGuestName(guestName);
                try {
                    int daysBooked = Integer.parseInt(daysBookedText);
                    if (daysBooked > 0 && daysBooked <= 7) {
                        Date arrivalDate = new Date();
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(arrivalDate);
                        calendar.add(Calendar.DAY_OF_YEAR, daysBooked);
                        Date departureDate = calendar.getTime();

              // Validate expiration date
                        if (!isExpirationDateValid(expirationDate)) {
                        	String[] parts = expirationDate.split("/");
                        	int month = Integer.parseInt(parts[0]);
                        	
                        	if (month > 12) {
                        		JOptionPane.showMessageDialog(RoomMonitorPanel.this, "The month is invalid, try again.", "Error", JOptionPane.ERROR_MESSAGE);
                        			return;
                        		
                        	} else
                        		JOptionPane.showMessageDialog(RoomMonitorPanel.this, "The card has expired.", "Error", JOptionPane.ERROR_MESSAGE);
                            performCheckIn(roomNumber, roomLabel);
                            
                            }
                        
                        

                  
                            // Store the last four digits of the card
                            String lastFourDigits = cardNumber.replaceAll("[^\\d]", "").substring(8); // Get last 4 digits
                            roomCardDigitsMap.put(roomNumber, lastFourDigits);
                            
                            // Validate card number
                            if (!cardNumber.matches("\\d{4}-\\d{4}-\\d{4}")) {
                                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Card number must be 12 digits with hyphens every 4 digits.", "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                                
                            }   else {
                                // Proceed with payment
                                JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Payment processed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            }        if (checkInGuest(roomNumber, guestName, daysBooked, arrivalDate, departureDate)) {
                                roomLabel.setFont(new Font("Arial", Font.BOLD, 25));
                                
                        } else {
                            JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Check-in failed. Room not found or already occupied.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Please enter a valid number of days (1-7).", "Error", JOptionPane.ERROR_MESSAGE);
                       return;
                    }
               
                   
                    // Calculate the total bill based on room rate
                    int roomRate = getRoomRate(roomLabel.getText().substring(11)); // Get room rate based on room type
                    int totalBill = roomRate * daysBooked;

                    // Display the total bill
                    String billMessage = String.format("Total Bill for %d day(s): $%d", daysBooked, totalBill);
                    JOptionPane.showMessageDialog(RoomMonitorPanel.this, billMessage, "Total Bill", JOptionPane.INFORMATION_MESSAGE);


                    
                
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(RoomMonitorPanel.this, "Please enter Exp Date.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                    
                }
            }
        }
    }

    

    
    
    
    
    
    
    
    
    
  
	private boolean isExpirationDateValid(String expirationDate) {
        // Check if the expiration date is in the correct format
        if (!expirationDate.matches("\\d{2}/\\d{2}")) {
            return false;
        }

        // Parse the expiration date
        String[] parts = expirationDate.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = Integer.parseInt(parts[1]) + 2000; // Convert YY to YYYY
        
        // Ensure the month is valid (between 1 and 12)
        if (month < 1 || month > 12) {
            return false; // Invalid month, return false
        }
        
        // Get the current date
        Calendar currentDate = Calendar.getInstance();
        currentDate.set(Calendar.DAY_OF_MONTH, 1); // Set to the first day of the month

        // Create a calendar for the expiration date
        Calendar expirationCalendar = Calendar.getInstance();
        expirationCalendar.set(Calendar.MONTH, month - 1); // Month is 0-based in Calendar
        expirationCalendar.set(Calendar.YEAR, year); // Set the year
        	
        // Compare dates
        return !expirationCalendar.before(currentDate); // Return true if the card is valid
        		
    }
	

    private String capitalizeGuestName(String guestName) {
        String[] parts = guestName.split("\\s+");
        StringBuilder capitalized = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                if (i > 0) {
                    capitalized.append(" ");
                }
                capitalized.append(Character.toUpperCase(parts[i].charAt(0)));
                if (parts[i].length() > 1) {
                    capitalized.append(parts[i].substring(1).toLowerCase());
                }
            }
        }
        return capitalized.toString();
    }
    

    private boolean isRoomOccupied(String roomNumber) {
        return occupiedRooms.contains(roomNumber);
    }
    

    public boolean checkInGuest(String roomNumber, String guestName, int daysBooked, Date arrivalDate, Date departureDate) {
        if (isRoomOccupied(roomNumber)) {
            return false;
        }

        guestName = guestName.toLowerCase(); // Normalize guest name to lowercase

        for (JPanel room : allRooms) {
            TitledBorder border = (TitledBorder) room.getBorder();
            String title = border.getTitle();
            if (title.equals("Room " + roomNumber)) {
                JLabel guestLabel = new JLabel("<html>Guest Name: " + guestName + "<br>Arrival Date: " + dateFormat.format(arrivalDate) + "<br>Departure Date: " + dateFormat.format(departureDate) + "</html>");
                guestLabel.setFont(new Font("Arial", Font.BOLD, 25));
                room.add(guestLabel, BorderLayout.SOUTH);
                room.setBackground(new Color(255, 228, 225)); // Change background to indicate it's occupied

                // Remove the room rate label
                Component[] components = room.getComponents();
                for (Component component : components) {
                    if (component instanceof JLabel) {
                        JLabel label = (JLabel) component;
                        if (label.getText().contains("Rate:")) {
                            room.remove(label); // Remove the rate label
                            break;
                        }
                    }
                }

                room.revalidate();
                room.repaint();

                occupiedRooms.add(roomNumber);
                return true;
            }
        }
        return false;
    }

    public boolean checkOutGuest(String roomNumber, String guestName) {
        guestName = guestName.toLowerCase(); // Normalize guest name to lowercase

        for (JPanel room : allRooms) {
            TitledBorder border = (TitledBorder) room.getBorder();
            String title = border.getTitle();
            if (title.equals("Room " + roomNumber)) {
                Component[] components = room.getComponents();
                for (Component component : components) {
                    if (component instanceof JLabel) {
                        JLabel label = (JLabel) component;
                        String labelText = label.getText().toLowerCase(); // Normalize label text to lowercase for comparison
                        if (labelText.contains(guestName)) {
                            room.remove(label); // Remove guest details label
                            room.setBackground(new Color(200, 230, 255)); // Reset background color

                            // Re-add the room rate label after checkout
                            JLabel roomRateLabel = new JLabel("Rate: $" + getRoomRate(originalRoomLabels.get(allRooms.indexOf(room))), SwingConstants.CENTER);
                            roomRateLabel.setFont(new Font("Arial", Font.PLAIN, 25));
                            roomRateLabel.setForeground(new Color(0, 128, 0)); // Green for rate
                            room.add(roomRateLabel, BorderLayout.SOUTH); // Display the rate at the bottom again

                            // Reset the room type label
                            JLabel roomTypeLabel = (JLabel) room.getComponent(0);
                            roomTypeLabel.setText("Room Type: " + originalRoomLabels.get(allRooms.indexOf(room)));
                            roomTypeLabel.setFont(new Font("Arial", Font.PLAIN, 25));

                            room.revalidate();
                            room.repaint();

                            occupiedRooms.remove(roomNumber);
                            roomCardDigitsMap.remove(roomNumber); // Remove last four digits on checkout
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static void openCheckoutPanel() {
        JFrame checkoutFrame = new JFrame("Check Out Panel");
        checkoutFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        checkoutFrame.setSize(400, 250);
        checkoutFrame.setLocationRelativeTo(null); // Center the frame on screen

        CheckOutPanel checkOutPanel = new CheckOutPanel();
        checkoutFrame.add(checkOutPanel);

        checkoutFrame.setVisible(true);
    }
    

    private class FilterListener implements ItemListener {
        @Override
        public void itemStateChanged(ItemEvent e) {
            String selectedType = (String) roomTypeCombo.getSelectedItem();
            for (int i = 0; i < allRooms.size(); i++) {
                JPanel room = allRooms.get(i);
                TitledBorder border = (TitledBorder) room.getBorder();
                JLabel roomLabel = (JLabel) room.getComponent(0);
                String roomType = roomLabel.getText().substring(11);
                boolean matchesFilter = selectedType.equals("All") || roomType.equals(selectedType);

                room.setVisible(matchesFilter);
            }
            revalidate();
            repaint();
        }
    }
}