import Ulity.DBConnection;
import java.sql.*;
public class TmpCheckCoupon {
  public static void main(String[] args) throws Exception {
    try (Connection c = DBConnection.getInstance().getConnection()) {
      try (PreparedStatement ps = c.prepareStatement("select id, code, discount_percent, expired_date, min_order_value, used from coupon order by id desc limit 10")) {
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("code") + " | " + rs.getDouble("discount_percent") + " | " + rs.getTimestamp("expired_date") + " | " + rs.getDouble("min_order_value") + " | used=" + rs.getBoolean("used"));
          }
        }
      }
      try (PreparedStatement ps = c.prepareStatement("select id, user_id, total_price, status, created_at from orders order by id desc limit 10")) {
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            System.out.println("ORDER " + rs.getInt("id") + " | user=" + rs.getInt("user_id") + " | total=" + rs.getDouble("total_price") + " | status=" + rs.getString("status") + " | created=" + rs.getTimestamp("created_at"));
          }
        }
      }
    }
  }
}
