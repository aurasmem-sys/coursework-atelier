import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDB {
    public static void main(String[] args) {
        String dbUrl = "jdbc:sqlite:C:/Users/Slava/.atelier_system/atelier.db";
        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM clients");
            while (rs.next()) {
                System.out.println(rs.getString("first_name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}