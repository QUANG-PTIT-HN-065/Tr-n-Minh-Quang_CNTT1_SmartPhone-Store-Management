package Service.impl;

import Service.interfaces.ICouponService;
import Ulity.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CouponServiceImpl implements ICouponService {

    @Override
    public boolean isValid(String code) {
        String sql = "select id from coupon where code=? and used=false and expired_date > now()";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            //;
        }

        return false;
    }
}