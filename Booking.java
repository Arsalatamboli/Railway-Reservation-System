import java.sql.*;
import javax.swing.*;

public class Booking {

    public static synchronized int bookTicket(
            String name,
            int age,
            String gender,
            int trainId,
            int seats,
            String journeyDate,
            String classType
    ) {
        try {
            Connection con = DBConnection.getConnection();

            java.time.LocalDate date = java.time.LocalDate.parse(journeyDate);

            String dayOfWeek = date.getDayOfWeek().toString();
            dayOfWeek =
                    dayOfWeek.substring(0, 1).toUpperCase() +
                    dayOfWeek.substring(1).toLowerCase();

            String checkQuery =
                    "SELECT seats_available FROM train_schedule " +
                    "WHERE train_id=? AND class_type=? AND day_of_week=?";

            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, trainId);
            checkStmt.setString(2, classType);
            checkStmt.setString(3, dayOfWeek);

            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                int availableSeats = rs.getInt("seats_available");

                if (availableSeats >= seats) {

                    String updateQuery =
                            "UPDATE train_schedule " +
                            "SET seats_available = seats_available - ? " +
                            "WHERE train_id=? AND class_type=? AND day_of_week=?";

                    PreparedStatement updateStmt =
                            con.prepareStatement(updateQuery);

                    updateStmt.setInt(1, seats);
                    updateStmt.setInt(2, trainId);
                    updateStmt.setString(3, classType);
                    updateStmt.setString(4, dayOfWeek);

                    updateStmt.executeUpdate();

                    String insertQuery =
                            "INSERT INTO bookings " +
                            "(passenger_name, train_id, seats_booked, journey_date, class_type, passenger_age, gender, booking_status) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                    PreparedStatement insertStmt =
                            con.prepareStatement(
                                    insertQuery,
                                    Statement.RETURN_GENERATED_KEYS
                            );

                    insertStmt.setString(1, name);
                    insertStmt.setInt(2, trainId);
                    insertStmt.setInt(3, seats);
                    insertStmt.setString(4, journeyDate);
                    insertStmt.setString(5, classType);
                    insertStmt.setInt(6, age);
                    insertStmt.setString(7, gender);
                    insertStmt.setString(8, "Confirmed");

                    insertStmt.executeUpdate();

                    ResultSet generatedKeys =
                            insertStmt.getGeneratedKeys();

                    if (generatedKeys.next()) {
                        JOptionPane.showMessageDialog(
                                null,
                                "Ticket booked successfully!"
                        );
                        return generatedKeys.getInt(1);
                    }

                } else {
                    JOptionPane.showMessageDialog(
                            null,
                            "Not enough seats available!"
                    );
                    return -1;
                }

            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Train/Class not found for selected date!"
                );
                return -1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }
}