import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;

public class BusRepository {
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


    public List<Main.Bus> getAllBuses() {

        List<Main.Bus> buses = new LinkedList<>();
        String sql = "SELECT * FROM buses";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Main.Bus bus = new Main.Bus();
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


    public void addBus(Main.Bus bus) {

        String sql = "INSERT INTO buses(busId, origin, destination, departureTime, arrivalTime) VALUES(?,?,?,?,?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, bus.getBusId());
            pstmt.setString(2, bus.getOrigin());
            pstmt.setString(3, bus.getDestination());
            pstmt.setString(4, bus.getDepartureTime());
            pstmt.setString(5, bus.getArrivalTime());

            pstmt.executeUpdate();            System.out.println("Bus " + bus.getBusId() + " added to the database.");

        } catch (SQLException e) {
            System.err.println("Error adding bus (is the ID unique?): " + e.getMessage());
        }
    }
}