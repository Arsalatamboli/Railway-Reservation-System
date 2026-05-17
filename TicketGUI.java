import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class TicketGUI extends JFrame {

    public TicketGUI(String name, int trainId, int seats, int bookingId) {
        setTitle("Railway Ticket");
        setSize(500, 450);
        setLayout(new GridLayout(10, 1));

        try {
            Connection con = DBConnection.getConnection();

            String query =
                    "SELECT t.train_name, t.source, t.destination, " +
                    "b.journey_date, b.class_type, " +
                    "ts.departure_time, ts.arrival_time " +
                    "FROM bookings b " +
                    "JOIN trains t ON b.train_id = t.train_id " +
                    "JOIN train_schedule ts ON t.train_id = ts.train_id " +
                    "AND b.class_type = ts.class_type " +
                    "WHERE b.booking_id=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, bookingId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                add(new JLabel("🎫 Railway Ticket", JLabel.CENTER));
                add(new JLabel("Booking ID: " + bookingId));
                add(new JLabel("Passenger Name: " + name));
                add(new JLabel("Train Name: " + rs.getString("train_name")));
                add(new JLabel("Source: " + rs.getString("source")));
                add(new JLabel("Destination: " + rs.getString("destination")));
                add(new JLabel("Journey Date: " + rs.getString("journey_date")));
                add(new JLabel("Class: " + rs.getString("class_type")));
                add(new JLabel("Departure Time: " + rs.getString("departure_time")));
                add(new JLabel("Arrival Time: " + rs.getString("arrival_time")));
                add(new JLabel("Seats Booked: " + seats));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        setVisible(true);
    }
}