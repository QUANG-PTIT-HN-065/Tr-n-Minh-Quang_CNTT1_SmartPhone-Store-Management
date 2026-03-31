package Dao.impl;

import Dao.interfaces.IFlashSaleDAO;
import Models.FlashSale;
import Ulity.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class FlashSaleDAO implements IFlashSaleDAO {
    @Override
    public void save(FlashSale flashSale) {
        String sql = """
                insert into flash_sales(product_id, discount_percent, start_time, end_time)
                values (?,?,?,?)
                """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flashSale.getProductId());
            ps.setDouble(2, flashSale.getDiscountPercent());
            ps.setTimestamp(3, Timestamp.valueOf(flashSale.getStartTime()));
            ps.setTimestamp(4, Timestamp.valueOf(flashSale.getEndTime()));
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Khong the tao flash sale", e);
        }
    }

    @Override
    public List<FlashSale> findAll() {
        return findByCondition("");
    }

    @Override
    public List<FlashSale> findActive() {
        return findByCondition("where start_time <= now() and end_time >= now()");
    }

    @Override
    public FlashSale findActiveByProductId(int productId) {
        String sql = """
                select * from flash_sales
                where product_id = ?
                  and start_time <= now()
                  and end_time >= now()
                order by discount_percent desc, start_time asc
                limit 1
                """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the tim flash sale", e);
        }

        return null;
    }

    private List<FlashSale> findByCondition(String condition) {
        List<FlashSale> list = new ArrayList<>();
        String sql = "select * from flash_sales " + condition + " order by start_time desc";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay danh sach flash sale", e);
        }

        return list;
    }

    private FlashSale map(ResultSet rs) throws Exception {
        FlashSale flashSale = new FlashSale();
        flashSale.setId(rs.getInt("id"));
        flashSale.setProductId(rs.getInt("product_id"));
        flashSale.setDiscountPercent(rs.getDouble("discount_percent"));
        flashSale.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        flashSale.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        return flashSale;
    }
}
