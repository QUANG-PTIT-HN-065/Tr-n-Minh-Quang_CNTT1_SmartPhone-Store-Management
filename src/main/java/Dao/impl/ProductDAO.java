package Dao.impl;

import Dao.interfaces.IProductDAO;
import Models.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements IProductDAO {

    @Override
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "select p.*, c.name as category_name " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.status = true";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void save(Product p) {
        String sql = "insert into products(name,category_id,storage,color,price,stock,description,status) values (?,?,?,?,?,?,?,true)";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setString(3, p.getStorage());
            ps.setString(4, p.getColor());
            ps.setDouble(5, p.getPrice());
            ps.setInt(6, p.getStock());
            ps.setString(7, p.getDescription());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Product p) {
        String sql = "update products set name=?,category_id=?,storage=?,color=?,price=?,stock=?,description=? where id=?";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setString(3, p.getStorage());
            ps.setString(4, p.getColor());
            ps.setDouble(5, p.getPrice());
            ps.setInt(6, p.getStock());
            ps.setString(7, p.getDescription());
            ps.setInt(8, p.getId());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String sql = "update products set status=false where id=?";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Product findById(int id) {
        String sql = "select p.*, c.name as category_name " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.id = ?";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) return map(rs);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Product> search(String name) {
        List<Product> list = new ArrayList<>();
        String sql = "select p.*, c.name as category_name " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.name like ? and p.status = true";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Product findDuplicate(Product p) {
        String sql = "select p.*, c.name as category_name " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.name=? and p.category_id=? and p.storage=? and p.color=? and p.status=true";

        try (Connection conn = Ulity.DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setString(3, p.getStorage());
            ps.setString(4, p.getColor());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return map(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Product map(ResultSet rs) throws Exception {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setStorage(rs.getString("storage"));
        p.setColor(rs.getString("color"));
        p.setPrice(rs.getDouble("price"));
        p.setStock(rs.getInt("stock"));
        p.setDescription(rs.getString("description"));
        p.setStatus(rs.getBoolean("status"));
        p.setCategoryName(rs.getString("category_name"));

        return p;
    }
}
