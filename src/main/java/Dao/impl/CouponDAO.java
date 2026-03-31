package Dao.impl;

import Dao.interfaces.ICouponDAO;
import Models.Coupon;
import Ulity.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CouponDAO implements ICouponDAO {
    @Override
    public void save(Coupon coupon) {
        String sql = "insert into coupons(code, discount_percent, expired_date, min_order_value, used) values (?,?,?,?,false)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, coupon.getCode());
            ps.setDouble(2, coupon.getDiscountPercent());
            ps.setTimestamp(3, Timestamp.valueOf(coupon.getExpiredDate()));
            ps.setDouble(4, coupon.getMinOrderValue());
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Khong the tao coupon", e);
        }
    }

    @Override
    public Coupon findValidByCode(String code) {
        String sql = "select * from coupons where code=? and used=false and expired_date > now()";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return map(rs);
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the tim coupon", e);
        }

        return null;
    }

    @Override
    public boolean existsByCode(String code) {
        String sql = "select id from coupons where code=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            throw new RuntimeException("Khong the kiem tra coupon", e);
        }
    }

    @Override
    public List<Coupon> findAll() {
        List<Coupon> list = new ArrayList<>();
        String sql = "select * from coupons order by expired_date desc";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay danh sach coupon", e);
        }

        return list;
    }

    @Override
    public List<Coupon> findAvailableUnused() {
        List<Coupon> list = new ArrayList<>();
        String sql = "select * from coupons where used=false and expired_date > now() order by expired_date asc";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the lay coupon kha dung", e);
        }

        return list;
    }

    private Coupon map(ResultSet rs) throws Exception {
        Coupon coupon = new Coupon();
        coupon.setId(rs.getInt("id"));
        coupon.setCode(rs.getString("code"));
        coupon.setDiscountPercent(rs.getDouble("discount_percent"));
        coupon.setExpiredDate(rs.getTimestamp("expired_date").toLocalDateTime());
        coupon.setMinOrderValue(rs.getDouble("min_order_value"));
        coupon.setUsed(rs.getBoolean("used"));
        return coupon;
    }
}
