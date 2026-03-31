package Models;

// quản lý mã giảm giá

import java.time.LocalDateTime;

public class Coupon {
    private int id;
    private String code;
    private double discountPercent;
    private LocalDateTime expiredDate;
    private double minOrderValue; // giảm cho đơn tối thiểu
    private boolean used; // giới hạn sử dụng (chỉ dùng 1 lần)

    public Coupon() {}

    public Coupon(int id, String code, double discountPercent,
                  LocalDateTime expiredDate, double minOrderValue, boolean used) {
        this.id = id;
        this.code = code;
        this.discountPercent = discountPercent;
        this.expiredDate = expiredDate;
        this.minOrderValue = minOrderValue;
        this.used = used;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; }

    public LocalDateTime getExpiredDate() { return expiredDate; }
    public void setExpiredDate(LocalDateTime expiredDate) { this.expiredDate = expiredDate; }

    public double getMinOrderValue() { return minOrderValue; }
    public void setMinOrderValue(double minOrderValue) { this.minOrderValue = minOrderValue; }

    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }

    // kiểm tra có hợp lệ không
    public boolean isValid(double orderTotal) {
        return !used &&
                expiredDate.isAfter(LocalDateTime.now()) &&
                orderTotal >= minOrderValue;
    }

    @Override
    public String toString() {
        return "Coupon{" +
                "code='" + code + '\'' +
                ", discount=" + discountPercent + "%" +
                ", minOrder=" + minOrderValue +
                ", expiredDate=" + expiredDate +
                ", used=" + used +
                '}';
    }
}