package Dao.interfaces;

import Models.Coupon;

import java.util.List;

public interface ICouponDAO {
    void save(Coupon coupon);
    Coupon findValidByCode(String code);
    boolean existsByCode(String code);
    List<Coupon> findAll();
    List<Coupon> findAvailableUnused();
}
