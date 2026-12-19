import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;

public class BusPassManagement {

    // ====== CHANGE THESE TO MATCH YOUR MYSQL SETUP ======
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "bus_pass_db";
    private static final String USER = System.getenv("BUSPASS_DB_USER");
    private static final String PASSWORD = System.getenv("BUSPASS_DB_PASSWORD");
    // =====================================================

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            setupDatabase();               // Create database + table
            try (Connection con = getConnection()) {
                System.out.println("Connected to MySQL database '" + DB_NAME + "' successfully.");
                boolean running = true;
                while (running) {
                    printMenu();
                    int choice = readInt("Enter choice: ");
                    switch (choice) {
                        case 1 -> insertPass(con);
                        case 2 -> viewAll(con);
                        case 3 -> viewById(con);
                        case 4 -> updatePass(con);
                        case 5 -> deletePass(con);
                        case 6 -> loadSampleData(con);
                        case 7 -> { running = false; System.out.println("Goodbye!"); }
                        default -> System.out.println("Invalid choice.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ---------- JDBC connection ----------
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(SERVER_URL + DB_NAME, USER, PASSWORD);
    }

    // ---------- CREATE database and table ----------
    private static void setupDatabase() throws SQLException {
        try (Connection con = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement st = con.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }
        String createTable = """
            CREATE TABLE IF NOT EXISTS bus_pass (
                pass_id        INT AUTO_INCREMENT PRIMARY KEY,
                passenger_name VARCHAR(60)  NOT NULL,
                age            INT          NOT NULL,
                phone          VARCHAR(15)  NOT NULL,
                route_from     VARCHAR(50)  NOT NULL,
                route_to       VARCHAR(50)  NOT NULL,
                pass_type      VARCHAR(15)  NOT NULL,
                issue_date     DATE         NOT NULL,
                expiry_date    DATE         NOT NULL,
                fee            DECIMAL(8,2) NOT NULL
            )""";
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate(createTable);
        }
    }

    // ---------- INSERT ----------
    private static void insertPass(Connection con) throws SQLException {
        System.out.println("\n--- Issue New Bus Pass ---");
        String name = readLine("Passenger name : ");
        int age     = readInt("Age            : ");
        String ph   = readLine("Phone          : ");
        String from = readLine("Route from     : ");
        String to   = readLine("Route to       : ");
        String type = choosePassType();

        insertRecord(con, name, age, ph, from, to, type);
    }

    private static void insertRecord(Connection con, String name, int age, String phone,
                                     String from, String to, String type) throws SQLException {
        LocalDate issue = LocalDate.now();
        LocalDate expiry = switch (type) {
            case "Quarterly" -> issue.plusMonths(3);
            case "Yearly"    -> issue.plusYears(1);
            default          -> issue.plusMonths(1);
        };
        double fee = switch (type) {
            case "Quarterly" -> 1500.00;
            case "Yearly"    -> 5400.00;
            default          -> 550.00;
        };

        String sql = "INSERT INTO bus_pass (passenger_name, age, phone, route_from, route_to, " +
                     "pass_type, issue_date, expiry_date, fee) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, phone);
            ps.setString(4, from);
            ps.setString(5, to);
            ps.setString(6, type);
            ps.setDate(7, Date.valueOf(issue));
            ps.setDate(8, Date.valueOf(expiry));
            ps.setDouble(9, fee);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    System.out.println("Pass issued successfully! Pass ID = " + keys.getInt(1)
                            + " | Valid till " + expiry + " | Fee Rs." + fee);
            }
        }
    }

    // ---------- READ ----------
    private static void viewAll(Connection con) throws SQLException {
        System.out.println("\n--- All Bus Passes ---");
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM bus_pass ORDER BY pass_id")) {
            printHeader();
            boolean any = false;
            while (rs.next()) { printRow(rs); any = true; }
            if (!any) System.out.println("No records found.");
        }
    }

    private static void viewById(Connection con) throws SQLException {
        int id = readInt("Enter Pass ID: ");
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM bus_pass WHERE pass_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                printHeader();
                if (rs.next()) printRow(rs);
                else System.out.println("No pass found with ID " + id);
            }
        }
    }

    // ---------- UPDATE ----------
    private static void updatePass(Connection con) throws SQLException {
        int id = readInt("Enter Pass ID to update: ");
        String phone = readLine("New phone number : ");
        String from  = readLine("New route from   : ");
        String to    = readLine("New route to     : ");

        String sql = "UPDATE bus_pass SET phone = ?, route_from = ?, route_to = ? WHERE pass_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, from);
            ps.setString(3, to);
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Pass " + id + " updated successfully."
                                        : "No pass found with ID " + id);
        }
    }

    // ---------- DELETE ----------
    private static void deletePass(Connection con) throws SQLException {
        int id = readInt("Enter Pass ID to delete: ");
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM bus_pass WHERE pass_id = ?")) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Pass " + id + " deleted successfully."
                                        : "No pass found with ID " + id);
        }
    }

    // ---------- Sample data for demo ----------
    private static void loadSampleData(Connection con) throws SQLException {
        insertRecord(con, "Arun Kumar", 21, "9876543210", "Gandhipuram", "Peelamedu", "Monthly");
        insertRecord(con, "Priya Sharma", 34, "9123456780", "Ukkadam", "Singanallur", "Quarterly");
        insertRecord(con, "Ravi Chandran", 45, "9988776655", "Saibaba Colony", "Vadavalli", "Yearly");
    }

    // ---------- Helpers ----------
    private static void printMenu() {
        System.out.println("""

            ===== BUS PASS MANAGEMENT SYSTEM =====
            1. Issue new pass (Insert)
            2. View all passes (Read)
            3. Search pass by ID (Read)
            4. Update pass details (Update)
            5. Cancel pass (Delete)
            6. Load sample records
            7. Exit""");
    }

    private static void printHeader() {
        System.out.printf("%-5s %-16s %-4s %-12s %-16s %-16s %-10s %-11s %-11s %-8s%n",
                "ID", "Name", "Age", "Phone", "From", "To", "Type", "Issued", "Expires", "Fee");
        System.out.println("-".repeat(122));
    }

    private static void printRow(ResultSet rs) throws SQLException {
        System.out.printf("%-5d %-16s %-4d %-12s %-16s %-16s %-10s %-11s %-11s %-8.2f%n",
                rs.getInt("pass_id"), rs.getString("passenger_name"), rs.getInt("age"),
                rs.getString("phone"), rs.getString("route_from"), rs.getString("route_to"),
                rs.getString("pass_type"), rs.getDate("issue_date"), rs.getDate("expiry_date"),
                rs.getDouble("fee"));
    }

    private static String choosePassType() {
        System.out.println("Pass type: 1) Monthly (Rs.550)  2) Quarterly (Rs.1500)  3) Yearly (Rs.5400)");
        return switch (readInt("Choose: ")) {
            case 2 -> "Quarterly";
            case 3 -> "Yearly";
            default -> "Monthly";
        };
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }
}