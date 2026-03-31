package Presentation;

import Models.Coupon;
import Service.impl.CouponServiceImpl;
import Service.interfaces.ICouponService;
import Ulity.InputUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class CouponMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final ICouponService couponService = new CouponServiceImpl();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void menu() {
        while (true) {
            System.out.println("\n===== COUPON =====");
            System.out.println("1. Tao ma giam gia");
            System.out.println("2. Danh sach coupon");
            System.out.println("0. Quay lai");
            System.out.print("Nhap lua chon: ");

            int choice = InputUtil.readInt(sc, "Vui long nhap so hop le!");

            switch (choice) {
                case 1 -> create();
                case 2 -> show(couponService.findAll());
                case 0 -> {
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void create() {
        Coupon coupon = new Coupon();

        System.out.print("Nhap ma coupon: ");
        coupon.setCode(InputUtil.readNonBlank(sc, "Ma coupon khong duoc de trong!"));

        System.out.print("Nhap phan tram giam (0 < x <= 100): ");
        coupon.setDiscountPercent(InputUtil.readDoubleRange(sc, 0.01, 100, "Phan tram giam phai lon hon 0 va khong qua 100!"));

        System.out.print("Nhap gia tri don toi thieu (>= 0): ");
        coupon.setMinOrderValue(InputUtil.readDoubleRange(sc, 0, Double.MAX_VALUE, "Gia tri don toi thieu khong hop le!"));

        System.out.println("Nhap han su dung theo dinh dang yyyy-MM-dd. He thong mac dinh 00:00.");
        LocalDateTime expiredDate = InputUtil.readDateAtStartOfDay(sc, "yyyy-MM-dd", "Sai dinh dang ngay, vui long nhap lai!");
        coupon.setExpiredDate(expiredDate);

        try {
            couponService.create(coupon);
            System.out.println("Tao coupon thanh cong!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Khong the tao coupon. Vui long kiem tra bang coupons trong database.");
        }
    }

    private static void show(List<Coupon> coupons) {
        if (coupons.isEmpty()) {
            System.out.println("Khong co coupon nao!");
            return;
        }

        System.out.println("--------------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-15s | %-10s | %-15s | %-16s | %-8s |\n",
                "ID", "Code", "Discount", "Min Order", "Expired", "Used");
        System.out.println("--------------------------------------------------------------------------------------");

        for (Coupon coupon : coupons) {
            System.out.printf("| %-5d | %-15s | %-9.2f%% | %-15.0f | %-16s | %-8s |\n",
                    coupon.getId(),
                    coupon.getCode(),
                    coupon.getDiscountPercent(),
                    coupon.getMinOrderValue(),
                    coupon.getExpiredDate().format(FORMATTER),
                    coupon.isUsed() ? "YES" : "NO");
        }

        System.out.println("--------------------------------------------------------------------------------------");
    }
}
