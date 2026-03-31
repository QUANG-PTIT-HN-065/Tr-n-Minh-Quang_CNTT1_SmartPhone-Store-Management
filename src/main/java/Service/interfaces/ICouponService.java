package Service.interfaces;

import Models.Coupon;

import java.util.List;

public interface ICouponService {
    boolean isValid(String code);
    boolean create(Coupon coupon);
    List<Coupon> findAll();
    List<Coupon> findAvailableCoupons();
}
