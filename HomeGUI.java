import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class HomeGUI extends JFrame {

    public HomeGUI() {
        setTitle("Railway Reservation System");
        setSize(700, 550);
        setLayout(new BorderLayout());

        Color darkBlue = new Color(0, 51, 102);
        Color lightBlue = new Color(102, 178, 255);

        JLabel title = new JLabel("🚆 Railway Reservation System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(darkBlue);
        title.setPreferredSize(new Dimension(700, 70));

        JPanel panel = new JPanel(new GridLayout(4, 1, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));
        panel.setBackground(new Color(230, 240, 255));

        JButton searchBtn = new JButton("Search Train");
        JButton bookBtn = new JButton("Book Ticket");
        JButton cancelBtn = new JButton("Cancel Ticket");
        JButton historyBtn = new JButton("Booking History");

        JButton[] buttons = {searchBtn, bookBtn, cancelBtn, historyBtn};

        for (JButton btn : buttons) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
            btn.setBackground(lightBlue);
            btn.setForeground(Color.BLACK);
        }

        // SEARCH TRAIN
        searchBtn.addActionListener(e -> {

            String[] sources = {"Pune", "Delhi", "Mumbai", "Kolhapur"};
            String[] destinations = {"Pune", "Agra", "Mumbai", "Chandigarh", "Delhi"};

            JComboBox<String> sourceBox = new JComboBox<>(sources);
            JComboBox<String> destinationBox = new JComboBox<>(destinations);
            JTextField dateField = new JTextField();

            JPanel searchPanel = new JPanel(new GridLayout(3, 2, 10, 10));

            searchPanel.add(new JLabel("Source:"));
            searchPanel.add(sourceBox);

            searchPanel.add(new JLabel("Destination:"));
            searchPanel.add(destinationBox);

            searchPanel.add(new JLabel("Journey Date (YYYY-MM-DD):"));
            searchPanel.add(dateField);

            int result = JOptionPane.showConfirmDialog(
                    null,
                    searchPanel,
                    "Search Train",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                String source = (String) sourceBox.getSelectedItem();
                String destination = (String) destinationBox.getSelectedItem();
                String date = dateField.getText();

                if (source.equals(destination)) {
                    JOptionPane.showMessageDialog(null,
                            "Source and Destination cannot be same!");
                    return;
                }

                try {
                    LocalDate.parse(date);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null,
                            "Invalid date format! Use YYYY-MM-DD");
                    return;
                }

                TrainSearch.searchTrains(source, destination, date);
            }
        });

        // BOOK TICKET
        bookBtn.addActionListener(e -> {

            JTextField nameField = new JTextField();
            JTextField ageField = new JTextField();
            JTextField trainIdField = new JTextField();
            JTextField seatsField = new JTextField();
            JTextField dateField = new JTextField();

            String[] genderOptions = {"Male", "Female", "Other"};
            JComboBox<String> genderBox = new JComboBox<>(genderOptions);

            String[] classOptions = {"SL", "3A", "2A", "1A", "CC"};
            JComboBox<String> classBox = new JComboBox<>(classOptions);

            JPanel bookingPanel = new JPanel(new GridLayout(7, 2, 10, 10));

            bookingPanel.add(new JLabel("Passenger Name:"));
            bookingPanel.add(nameField);

            bookingPanel.add(new JLabel("Age:"));
            bookingPanel.add(ageField);

            bookingPanel.add(new JLabel("Gender:"));
            bookingPanel.add(genderBox);

            bookingPanel.add(new JLabel("Train ID:"));
            bookingPanel.add(trainIdField);

            bookingPanel.add(new JLabel("Seats:"));
            bookingPanel.add(seatsField);

            bookingPanel.add(new JLabel("Journey Date:"));
            bookingPanel.add(dateField);

            bookingPanel.add(new JLabel("Class:"));
            bookingPanel.add(classBox);

            int result = JOptionPane.showConfirmDialog(
                    null,
                    bookingPanel,
                    "Book Ticket",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                try {
                    String name = nameField.getText();
                    int age = Integer.parseInt(ageField.getText());
                    String gender = (String) genderBox.getSelectedItem();
                    int trainId = Integer.parseInt(trainIdField.getText());
                    int seats = Integer.parseInt(seatsField.getText());
                    String journeyDate = dateField.getText();
                    String classType = (String) classBox.getSelectedItem();

                    if (seats <= 0) {
                        JOptionPane.showMessageDialog(null,
                                "Seats must be greater than 0!");
                        return;
                    }

                    LocalDate.parse(journeyDate);

                    int bookingId = Booking.bookTicket(
                            name, age, gender,
                            trainId, seats,
                            journeyDate, classType
                    );

                    if (bookingId != -1) {
                        new TicketGUI(name, trainId, seats, bookingId);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null,
                            "Invalid input!");
                }
            }
        });

        // CANCEL
        cancelBtn.addActionListener(e -> {
            int bookingId = Integer.parseInt(
                    JOptionPane.showInputDialog("Enter Booking ID:")
            );
            Cancellation.cancelTicket(bookingId);
        });

        // HISTORY
        historyBtn.addActionListener(e -> {
            BookingHistory.showHistory();
        });

        panel.add(searchBtn);
        panel.add(bookBtn);
        panel.add(cancelBtn);
        panel.add(historyBtn);

        add(title, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }
}