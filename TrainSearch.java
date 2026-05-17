import java.sql.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TrainSearch {

    public static int getFare(String classType) {
        switch (classType) {
            case "SL": return 500;
            case "3A": return 1200;
            case "2A": return 1800;
            case "1A": return 2500;
            case "CC": return 800;
        }
        return 0;
    }

    public static void searchTrains(String source, String destination, String date) {
        try {
            Connection con = DBConnection.getConnection();

            LocalDate journeyDate = LocalDate.parse(date);
            String dayOfWeek = journeyDate.getDayOfWeek()
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            String query =
                    "SELECT t.train_id, t.train_name, t.source, t.destination, " +
                    "ts.departure_time, ts.arrival_time, ts.class_type, ts.seats_available " +
                    "FROM trains t JOIN train_schedule ts ON t.train_id = ts.train_id " +
                    "WHERE t.source=? AND t.destination=? AND ts.day_of_week=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, source);
            ps.setString(2, destination);
            ps.setString(3, dayOfWeek);

            ResultSet rs = ps.executeQuery();

            String[] columns = {
                    "Train ID","Train Name","Source","Destination",
                    "Departure","Arrival","Class","Seats","Fare"
            };

            DefaultTableModel model = new DefaultTableModel(columns, 0);

            while (rs.next()) {
                String classType = rs.getString("class_type");

                model.addRow(new Object[]{
                        rs.getInt("train_id"),
                        rs.getString("train_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("departure_time"),
                        rs.getString("arrival_time"),
                        classType,
                        rs.getInt("seats_available"),
                        getFare(classType)
                });
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null,
                        "No trains found for selected date!");
                return;
            }

            JTable table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);

            JFrame frame = new JFrame("Available Trains");
            frame.add(scrollPane);
            frame.setSize(900, 400);
            frame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}