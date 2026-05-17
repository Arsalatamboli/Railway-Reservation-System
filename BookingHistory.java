import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BookingHistory {

    public static void showHistory() {
        try {
            Connection con = DBConnection.getConnection();

            String query =
                    "SELECT b.booking_id, b.passenger_name, b.passenger_age, b.gender, " +
                    "t.train_name, t.source, t.destination, " +
                    "b.journey_date, b.class_type, b.seats_booked, " +
                    "ts.departure_time, ts.arrival_time, b.booking_status " +
                    "FROM bookings b " +
                    "JOIN trains t ON b.train_id = t.train_id " +
                    "JOIN train_schedule ts ON b.train_id = ts.train_id " +
                    "AND b.class_type = ts.class_type";

            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            String[] columns = {
                    "Booking ID",
                    "Passenger Name",
                    "Age",
                    "Gender",
                    "Train Name",
                    "Source",
                    "Destination",
                    "Journey Date",
                    "Class",
                    "Departure Time",
                    "Arrival Time",
                    "Seats",
                    "Status"
            };

            DefaultTableModel model = new DefaultTableModel(columns, 0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getString("passenger_name"),
                        rs.getInt("passenger_age"),
                        rs.getString("gender"),
                        rs.getString("train_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("journey_date"),
                        rs.getString("class_type"),
                        rs.getString("departure_time"),
                        rs.getString("arrival_time"),
                        rs.getInt("seats_booked"),
                        rs.getString("booking_status")
                });
            }

            JTable table = new JTable(model);

            JScrollPane scrollPane = new JScrollPane(table);

            JFrame frame = new JFrame("Booking History");
            frame.add(scrollPane);
            frame.setSize(1300, 400);
            frame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}