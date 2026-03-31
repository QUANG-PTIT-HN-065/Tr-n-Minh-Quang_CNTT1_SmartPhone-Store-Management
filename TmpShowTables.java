import Ulity.DBConnection;
import java.sql.*;
public class TmpShowTables {
  public static void main(String[] args) throws Exception {
    try (Connection c = DBConnection.getInstance().getConnection();
         PreparedStatement ps = c.prepareStatement("show tables");
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        System.out.println(rs.getString(1));
      }
    }
  }
}
