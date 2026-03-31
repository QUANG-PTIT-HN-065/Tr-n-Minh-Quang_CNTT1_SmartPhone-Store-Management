package Service.impl;

import Dao.impl.CouponDAO;
import Dao.interfaces.ICouponDAO;
import Models.Coupon;
import Service.interfaces.ICouponService;
import Ulity.DBConnection;
import Ulity.Validator;

import java.util.Collections;
import java.util.List;

public class CouponServiceImpl implements ICouponService {

    private final ICouponDAO couponDAO = new CouponDAO();

    @Override
    public boolean isValid(String code) {
        if (!Validator.isNotBlank(code)) {
            return false;
        }
        try {
            return couponDAO.findValidByCode(code.trim().toUpperCase()) != null;
        } catch (RuntimeException e) {
            if (DBConnection.isMissingTableError(e)) {
                return false;
            }
            throw e;
        }
    }

    @Override
    public boolean create(Coupon coupon) {
        validateCoupon(coupon);

        String normalizedCode = coupon.getCode().trim().toUpperCase();
        if (couponDAO.existsByCode(normalizedCode)) {
            throw new IllegalArgumentException("Ma coupon da ton tai!");
        }

        coupon.setCode(normalizedCode);
        couponDAO.save(coupon);
        return true;
    }

    @Override
    public List<Coupon> findAll() {
        try {
            return couponDAO.findAll();
        } catch (RuntimeException e) {
            if (DBConnection.isMissingTableError(e)) {
                return Collections.emptyList();
            }
            throw e;
        }
    }

    @Override
    public List<Coupon> findAvailableCoupons() {
        try {
            return couponDAO.findAvailableUnused();
        } catch (RuntimeException e) {
            if (DBConnection.isMissingTableError(e)) {
                return Collections.emptyList();
            }
            throw e;
        }
    }

    private void validateCoupon(Coupon coupon) {
        if (coupon == null) {
            throw new IllegalArgumentException("Du lieu coupon khong hop le!");
        }
        if (!Validator.isNotBlank(coupon.getCode())) {
            throw new IllegalArgumentException("Ma coupon khong duoc de trong!");
        }
        if (!Validator.isPercentage(coupon.getDiscountPercent())) {
            throw new IllegalArgumentException("Phan tram giam phai lon hon 0 va khong qua 100!");
        }
        if (!Validator.isNonNegative(coupon.getMinOrderValue())) {
            throw new IllegalArgumentException("Gia tri don toi thieu khong duoc am!");
        }
        if (!Validator.isFutureOrPresent(coupon.getExpiredDate())) {
            throw new IllegalArgumentException("Thoi gian het han khong duoc nho hon thoi gian hien tai!");
        }
    }
}
