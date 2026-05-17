import java.sql.*;
import javax.swing.*;
import java.time.LocalDate;

public class Cancellation {

    public static void cancelTicket(int bookingId) {
        try {
            Connection con = DBConnection.getConnection();

            String fetchQuery =
                    "SELECT train_id, seats_booked, class_type, journey_date, booking_status " +
                    "FROM bookings WHERE booking_id=?";

            PreparedStatement fetchStmt =
                    con.prepareStatement(fetchQuery);

            fetchStmt.setInt(1, bookingId);

            ResultSet rs = fetchStmt.executeQuery();

            if (rs.next()) {

                String status = rs.getString("booking_status");

                if (status.equals("Cancelled")) {
                    JOptionPane.showMessageDialog(null,
                            "Ticket already cancelled!");
                    return;
                }

                int trainId = rs.getInt("train_id");
                int seatsBooked = rs.getInt("seats_booked");
                String classType = rs.getString("class_type");
                String journeyDate = rs.getString("journey_date");

                LocalDate date = LocalDate.parse(journeyDate);

                String dayOfWeek = date.getDayOfWeek().toString();
                dayOfWeek = dayOfWeek.substring(0,1).toUpperCase()
                        + dayOfWeek.substring(1).toLowerCase();

                String restoreQuery =
                        "UPDATE train_schedule " +
                        "SET seats_available = seats_available + ? " +
                        "WHERE train_id=? AND class_type=? AND day_of_week=?";

                PreparedStatement restoreStmt =
                        con.prepareStatement(restoreQuery);

                restoreStmt.setInt(1, seatsBooked);
                restoreStmt.setInt(2, trainId);
                restoreStmt.setString(3, classType);
                restoreStmt.setString(4, dayOfWeek);

                restoreStmt.executeUpdate();

                String updateStatusQuery =
                        "UPDATE bookings SET booking_status='Cancelled' " +
                        "WHERE booking_id=?";

                PreparedStatement statusStmt =
                        con.prepareStatement(updateStatusQuery);

                statusStmt.setInt(1, bookingId);
                statusStmt.executeUpdate();

                JOptionPane.showMessageDialog(null,
                        "Ticket cancelled successfully!");

            } else {
                JOptionPane.showMessageDialog(null,
                        "Booking ID not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}