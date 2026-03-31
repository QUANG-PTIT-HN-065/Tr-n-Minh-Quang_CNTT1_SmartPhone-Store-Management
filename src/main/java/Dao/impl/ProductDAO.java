package Dao.impl;

import Dao.interfaces.IProductDAO;
import Models.Product;
import Ulity.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements IProductDAO {

    private static final String ACTIVE_SALE_SUBQUERY = """
            (
                select max(fs.discount_percent)
                from flash_sales fs
                where fs.product_id = p.id
                  and fs.start_time <= now()
                  and fs.end_time >= now()
            ) as discount_percent
            """;

    @Override
    public List<Product> findAll() {
        String sqlWithSale = "select p.*, c.name as category_name, " + ACTIVE_SALE_SUBQUERY + " " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.status = true";
        String fallbackSql = "select p.*, c.name as category_name, 0 as discount_percent " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.status = true";
        return queryProducts(sqlWithSale, fallbackSql);
    }

    @Override
    public void save(Product p) {
        String sql = "insert into products(name,category_id,storage,color,price,stock,description,status) values (?,?,?,?,?,?,?,true)";

        try (Connection conn = DBConnection.getInstance().getConnection();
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

        try (Connection conn = DBConnection.getInstance().getConnection();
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

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Product findById(int id) {
        String sqlWithSale = "select p.*, c.name as category_name, " + ACTIVE_SALE_SUBQUERY + " " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.id = ?";
        String fallbackSql = "select p.*, c.name as category_name, 0 as discount_percent " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.id = ?";

        List<Product> products = queryProducts(sqlWithSale, fallbackSql, id);
        return products.isEmpty() ? null : products.get(0);
    }

    @Override
    public List<Product> search(String name) {
        String sqlWithSale = "select p.*, c.name as category_name, " + ACTIVE_SALE_SUBQUERY + " " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.name like ? and p.status = true";
        String fallbackSql = "select p.*, c.name as category_name, 0 as discount_percent " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.name like ? and p.status = true";
        return queryProducts(sqlWithSale, fallbackSql, "%" + name + "%");
    }

    @Override
    public Product findDuplicate(Product p) {
        String sqlWithSale = "select p.*, c.name as category_name, " + ACTIVE_SALE_SUBQUERY + " " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.name=? and p.category_id=? and p.storage=? and p.color=? and p.status=true";
        String fallbackSql = "select p.*, c.name as category_name, 0 as discount_percent " +
                "from products p join categories c on p.category_id = c.id " +
                "where p.name=? and p.category_id=? and p.storage=? and p.color=? and p.status=true";

        List<Product> products = queryProducts(sqlWithSale, fallbackSql, p.getName(), p.getCategoryId(), p.getStorage(), p.getColor());
        return products.isEmpty() ? null : products.get(0);
    }

    private List<Product> queryProducts(String sqlWithSale, String fallbackSql, Object... params) {
        try {
            return executeProductQuery(sqlWithSale, params);
        } catch (Exception e) {
            if (DBConnection.isMissingTableError(e)) {
                return executeProductQuery(fallbackSql, params);
            }
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private List<Product> executeProductQuery(String sql, Object... params) {
        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParams(ps, params);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return list;
    }

    private void setParams(PreparedStatement ps, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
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
        double discountPercent = rs.getDouble("discount_percent");
        p.setDiscountPercent(discountPercent);
        p.setFinalPrice(discountPercent > 0 ? p.getPrice() * (1 - discountPercent / 100) : p.getPrice());
        return p;
    }
}
