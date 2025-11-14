import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public class BusGui extends JFrame {

    private final JComboBox<String> searchTypeComboBox;
    private final JTextField originField;
    private final JTextField destField;
    private final JButton searchButton;
    private final JTextArea resultsArea;
    private final JLabel originLabel;
    private final JLabel destLabel;
    private final JLabel timeLabel;
    private final JPanel inputPanel;

    private final JComboBox<String> hourComboBox;
    private final JComboBox<String> minuteComboBox;
    private final JComboBox<String> ampmComboBox;
    private final JPanel timePanel;

    private final JCheckBox advancedSearchCheckBox;

    private final List<Bus> allBuses;

    public BusGui(List<Bus> buses) {
        this.allBuses = buses;

        setTitle("Bus Time Tracking System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Search Type:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        String[] searchOptions = {
                "Search by Origin & Destination",
                "Search by Origin",
                "Search by Destination",
                "Search by Departure Time"
        };
        searchTypeComboBox = new JComboBox<>(searchOptions);
        inputPanel.add(searchTypeComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        originLabel = new JLabel("Origin:");
        inputPanel.add(originLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        originField = new JTextField(20);
        inputPanel.add(originField, gbc);

        // Row 2: Destination
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        destLabel = new JLabel("Destination:");
        inputPanel.add(destLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        destField = new JTextField(20);
        inputPanel.add(destField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        timeLabel = new JLabel("Time:");
        inputPanel.add(timeLabel, gbc);

        String[] hours = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        hourComboBox = new JComboBox<>(hours);

        String[] minutes = {"00", "15", "30", "45"};
        minuteComboBox = new JComboBox<>(minutes);

        String[] ampm = {"AM", "PM"};
        ampmComboBox = new JComboBox<>(ampm);

        timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        timePanel.add(hourComboBox);
        timePanel.add(new JLabel(":"));
        timePanel.add(minuteComboBox);
        timePanel.add(ampmComboBox);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        inputPanel.add(timePanel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        advancedSearchCheckBox = new JCheckBox("Filter by Departure Time");
        inputPanel.add(advancedSearchCheckBox, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        searchButton = new JButton("Search");
        inputPanel.add(searchButton, gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.gridheight = 6;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 20, 5, 5);

        JLabel logoLabel = new JLabel(new ImageIcon("img.png"));

        logoLabel.setMinimumSize(new Dimension(100, 100));
        inputPanel.add(logoLabel, gbc);

        gbc.gridheight = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        add(inputPanel, BorderLayout.NORTH);

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(e -> performSearch());
        searchTypeComboBox.addActionListener(e -> updateFieldVisibility());
        advancedSearchCheckBox.addActionListener(e -> updateFieldVisibility());

        updateFieldVisibility();
        setLocationRelativeTo(null);
    }

    private void updateFieldVisibility() {
        int selectedIndex = searchTypeComboBox.getSelectedIndex();
        boolean isAdvancedChecked = advancedSearchCheckBox.isSelected();

        originLabel.setVisible(selectedIndex == 0 || selectedIndex == 1);
        originField.setVisible(selectedIndex == 0 || selectedIndex == 1);

        destLabel.setVisible(selectedIndex == 0 || selectedIndex == 2);
        destField.setVisible(selectedIndex == 0 || selectedIndex == 2);

        timeLabel.setVisible(selectedIndex == 3 || isAdvancedChecked);
        timePanel.setVisible(selectedIndex == 3 || isAdvancedChecked);

        advancedSearchCheckBox.setVisible(selectedIndex != 3);

        inputPanel.revalidate();
        inputPanel.repaint();
    }

    private void performSearch() {
        resultsArea.setText("");
        int selectedIndex = searchTypeComboBox.getSelectedIndex();
        boolean isAdvancedChecked = advancedSearchCheckBox.isSelected();
        String header = "";

        try {
            List<Bus> foundBuses = allBuses;

            switch (selectedIndex) {
                case 0:
                    String origin = originField.getText().trim();
                    String dest = destField.getText().trim();
                    if (origin.isEmpty() || dest.isEmpty()) {
                        showError("Origin and Destination are required.");
                        return;
                    }
                    foundBuses = foundBuses.stream()
                            .filter(bus -> bus.getOrigin().equalsIgnoreCase(origin) && bus.getDestination().equalsIgnoreCase(dest))
                            .collect(Collectors.toList());
                    header = "--- Buses for " + origin + " to " + dest + " ---";
                    break;

                case 1:
                    String originOnly = originField.getText().trim();
                    if (originOnly.isEmpty()) {
                        showError("Origin is required.");
                        return;
                    }
                    foundBuses = foundBuses.stream()
                            .filter(bus -> bus.getOrigin().equalsIgnoreCase(originOnly))
                            .collect(Collectors.toList());
                    header = "--- Buses from " + originOnly + " ---";
                    break;

                case 2:
                    String destOnly = destField.getText().trim();
                    if (destOnly.isEmpty()) {
                        showError("Destination is required.");
                        return;
                    }
                    foundBuses = foundBuses.stream()
                            .filter(bus -> bus.getDestination().equalsIgnoreCase(destOnly))
                            .collect(Collectors.toList());
                    header = "--- Buses to " + destOnly + " ---";
                    break;

                case 3:
                    String hour = (String) hourComboBox.getSelectedItem();
                    String minute = (String) minuteComboBox.getSelectedItem();
                    String ampmVal = (String) ampmComboBox.getSelectedItem();
                    String timeInput = hour + ":" + minute + " " + ampmVal;

                    String time24h = convertTo24HourFormat(timeInput);
                    String startTime = "05:30";
                    String endTime = "21:00";

                    if (time24h.compareTo(startTime) < 0 || time24h.compareTo(endTime) > 0) {
                        showError("Search is only for times between 05:30 AM and 09:00 PM.");
                        return;
                    }

                    foundBuses = foundBuses.stream()
                            .filter(bus -> convertTo24HourFormat(bus.getDepartureTime()).compareTo(time24h) >= 0)
                            .collect(Collectors.toList());
                    header = "--- Buses departing at or after " + timeInput + " ---";
                    displayResults(foundBuses, header);
                    return;
            }

            if (isAdvancedChecked && selectedIndex != 3) {
                String hour = (String) hourComboBox.getSelectedItem();
                String minute = (String) minuteComboBox.getSelectedItem();
                String ampmVal = (String) ampmComboBox.getSelectedItem();
                String timeInput = hour + ":" + minute + " " + ampmVal;

                String time24h = convertTo24HourFormat(timeInput);
                String startTime = "05:30";
                String endTime = "21:00";

                if (time24h.compareTo(startTime) < 0 || time24h.compareTo(endTime) > 0) {
                    showError("Time filter is only for times between 05:30 AM and 09:00 PM.");
                } else {

                    foundBuses = foundBuses.stream()
                            .filter(bus -> convertTo24HourFormat(bus.getDepartureTime()).compareTo(time24h) >= 0)
                            .collect(Collectors.toList());
                    header += "\n(Departing at or after " + timeInput + ")";
                }
            }

            displayResults(foundBuses, header);

        } catch (Exception e) {
            showError("An unexpected error occurred: " + e.getMessage());
        }
    }

    private void displayResults(List<Bus> buses, String header) {
        if (buses.isEmpty()) {
            resultsArea.setText("No buses found for the specified criteria.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(header).append("\n\n");
            for (Bus bus : buses) {
                sb.append(bus.toString()).append("\n");
            }
            resultsArea.setText(sb.toString());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }


    private static String convertTo24HourFormat(String time12h) {
        try {
            String formattedTime = time12h.toUpperCase()
                    .replace("AM", " AM")
                    .replace("PM", " PM")
                    .replace("  ", " ");

            String[] parts = formattedTime.split("[: ]");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            String ampm = parts[2];

            if (ampm.equals("PM") && hour != 12) {
                hour += 12;
            }
            if (ampm.equals("AM") && hour == 12) {
                hour = 0;
            }
            return String.format("%02d:%02d", hour, minute);
        } catch (Exception e) {
            return "99:99";
        }
    }

    public static void main(String[] args) {

        BusRepository repository = new BusRepository();

        repository.createBusTable();

        List<Bus> allBuses = repository.getAllBuses();

        if (allBuses.isEmpty()) {
            System.out.println("No bus data found in the database. Add data to buses.db to use the app.");
            JOptionPane.showMessageDialog(
                    null,
                    "No bus data found in buses.db.\nThe application will exit.",
                    "Database Empty",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(() -> {
            BusGui gui = new BusGui(allBuses);
            gui.setVisible(true);
        });
    }

    public static class Bus {
        private String busId;
        private String origin;
        private String destination;
        private String departureTime;
        private String arrivalTime;
        public String getBusId() { return busId; }
        public void setBusId(String busId) { this.busId = busId; }
        public String getOrigin() { return origin; }
        public void setOrigin(String origin) { this.origin = origin; }
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }
        public String getDepartureTime() { return departureTime; }
        public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
        public String getArrivalTime() { return arrivalTime; }
        public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

        public String toString() {
            return String.format("ID: %-7s | From: %-18s | To: %-18s | Departs: %-9s | Arrives: %s",
                    busId, origin, destination, departureTime, arrivalTime);
        }
    }

    public static class BusRepository {
        private static final String DB_URL = "jdbc:sqlite:buses.db";

        public void createBusTable() {
            String sql = "CREATE TABLE IF NOT EXISTS buses ("
                    + " busId TEXT PRIMARY KEY NOT NULL,"
                    + " origin TEXT NOT NULL,"
                    + " destination TEXT NOT NULL,"
                    + " departureTime TEXT NOT NULL,"
                    + " arrivalTime TEXT NOT NULL"
                    + ");";

            try (Connection conn = DriverManager.getConnection(DB_URL);
                 Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            } catch (SQLException e) {
                System.err.println("Error creating table: " + e.getMessage());
            }
        }

        public List<Bus> getAllBuses() {
            List<Bus> buses = new LinkedList<>();
            String sql = "SELECT * FROM buses";

            try (Connection conn = DriverManager.getConnection(DB_URL);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    Bus bus = new Bus();
                    bus.setBusId(rs.getString("busId"));
                    bus.setOrigin(rs.getString("origin"));
                    bus.setDestination(rs.getString("destination"));
                    bus.setDepartureTime(rs.getString("departureTime"));
                    bus.setArrivalTime(rs.getString("arrivalTime"));
                    buses.add(bus);
                }
            } catch (SQLException e) {
                System.err.println("Error loading buses from database: " + e.getMessage());
            }
            return buses;
        }

        public void addBus(Bus bus) {
            String sql = "INSERT INTO buses(busId, origin, destination, departureTime, arrivalTime) VALUES(?,?,?,?,?)";

            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, bus.getBusId());
                pstmt.setString(2, bus.getOrigin());
                pstmt.setString(3, bus.getDestination());
                pstmt.setString(4, bus.getDepartureTime());
                pstmt.setString(5, bus.getArrivalTime());

                pstmt.executeUpdate();
                System.out.println("Bus " + bus.getBusId() + " added to the database.");

            } catch (SQLException e) {
                System.err.println("Error adding bus (is the ID unique?): " + e.getMessage());
            }
        }
    }
}


