import java.sql.Connection;
import java.sql.SQLException;

import database.DBConnection;
public class main {
 public static void main(String[] args) {
 try (Connection conn =
 DBConnection.getConnection()) {
 System.out.println(
 "Database Connected Successfully!"
 );
 } catch (SQLException e) {
 System.out.println(
 "Connection Failed: " + e.getMessage()
 );
 }
 }
}
