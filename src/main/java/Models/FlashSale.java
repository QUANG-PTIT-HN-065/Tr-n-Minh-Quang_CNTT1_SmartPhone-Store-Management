package Models;

import java.time.LocalDateTime;

public class FlashSale {
    private int id;
    private int productId;
    private double discountPercent;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public FlashSale() {}

    public FlashSale(int id, int productId, double discountPercent,
                     LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.productId = productId;
        this.discountPercent = discountPercent;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    // kiểm tra đang sale hay không
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return (now.isEqual(startTime) || now.isAfter(startTime))
                && (now.isBefore(endTime) || now.isEqual(endTime));
    }

    // tính giá sau giảm
    public double getDiscountPrice(double originalPrice) {
        if (!isActive()) return originalPrice;
        return originalPrice - (originalPrice * discountPercent / 100);
    }

    @Override
    public String toString() {
        return "FlashSale{" +
                "productId=" + productId +
                ", discount=" + discountPercent + "%" +
                ", start=" + startTime +
                ", end=" + endTime +
                '}';
    }
}
