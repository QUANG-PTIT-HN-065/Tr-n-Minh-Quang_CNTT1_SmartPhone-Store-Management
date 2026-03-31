package Service.impl;

import Models.CartItem;
import Models.Product;
import Service.interfaces.ICartService;
import Ulity.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CartServiceImpl implements ICartService {

    @Override
    public void add(int userId, Product p, int quantity) {
        String checkSql = "select * from cart where user_id=? and product_id=?";
        String insertSql = "insert into cart(user_id, product_id, quantity) values (?,?,?)";
        String updateSql = "update cart set quantity = quantity + ? where user_id=? and product_id=?";

        try (Connection conn = DBConnection.getInstance().getConnection()) {

            PreparedStatement check = conn.prepareStatement(checkSql);
            check.setInt(1, userId);
            check.setInt(2, p.getId());
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                PreparedStatement update = conn.prepareStatement(updateSql);
                update.setInt(1, quantity);
                update.setInt(2, userId);
                update.setInt(3, p.getId());
                update.executeUpdate();
            } else {
                PreparedStatement insert = conn.prepareStatement(insertSql);
                insert.setInt(1, userId);
                insert.setInt(2, p.getId());
                insert.setInt(3, quantity);
                insert.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<CartItem> getCart(int userId) {
        List<CartItem> list = new ArrayList<>();

        String sql = """
            select p.id, p.name, p.price, c.quantity
            from cart c
            join products p on c.product_id = p.id
            where c.user_id = ?
        """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                CartItem item = new CartItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                );
                list.add(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public void remove(int userId, int productId) {
        String sql = "delete from cart where user_id=? and product_id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void clear(int userId) {
        String sql = "delete from cart where user_id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}