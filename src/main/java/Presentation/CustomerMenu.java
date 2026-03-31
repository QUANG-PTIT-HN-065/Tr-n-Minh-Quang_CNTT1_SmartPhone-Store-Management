package Presentation;

import Models.Coupon;
import Models.Order;
import Models.OrderDetail;
import Models.Product;
import Models.User;
import Service.impl.CartServiceImpl;
import Service.impl.CouponServiceImpl;
import Service.impl.OrderServiceImpl;
import Service.impl.ProductServiceImpl;
import Service.interfaces.ICartService;
import Service.interfaces.ICouponService;
import Service.interfaces.IOrderService;
import Service.interfaces.IProductService;
import Ulity.InputUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CustomerMenu {
    private static final Scanner sc = new Scanner(System.in);
    private static final IProductService productService = new ProductServiceImpl();
    private static final ICartService cartService = new CartServiceImpl();
    private static final IOrderService orderService = new OrderServiceImpl();
    private static final ICouponService couponService = new CouponServiceImpl();

    public static void menu(User user) {
        while (true) {
            System.out.println("\n===== ONLINE PHONE STORE =====");
            System.out.println("1. Danh sach san pham");
            System.out.println("2. Them san pham vao gio hang");
            System.out.println("3. Chi tiet gio hang");
            System.out.println("4. Xac nhan dat hang");
            System.out.println("5. Lich su don hang");
            System.out.println("6. Tim kiem san pham");
            System.out.println("7. Xem ma giam gia kha dung");
            System.out.println("0. Dang xuat");

            System.out.print("Chon: ");
            int choice = InputUtil.readInt(sc, "Vui long nhap so hop le!");

            switch (choice) {
                case 1 -> {
                    List<Product> list = productService.findAll()
                            .stream()
                            .filter(p -> p.getStock() > 0)
                            .toList();
                    showProductsPaging(list);
                }
                case 2 -> addToCart(user);
                case 3 -> CartMenu.menu(user, cartService);
                case 4 -> checkout(user);
                case 5 -> orderHistory(user);
                case 6 -> search();
                case 7 -> showAvailableCoupons();
                case 0 -> {
                    System.out.println("Dang xuat...");
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void showProducts(List<Product> list, int page, int pageSize) {
        if (list.isEmpty()) {
            System.out.println("Khong co san pham nao!");
            return;
        }

        int totalPages = (int) Math.ceil((double) list.size() / pageSize);
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, list.size());

        System.out.println("\n===== DANH SACH SAN PHAM (Trang " + page + "/" + totalPages + ") =====");

        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-12s | %-15s | %-10s | %-10s | %-15s | %-8s | %-15s | %-15s | %-5s |\n",
                "Ma san pham", "Ten", "Dung luong", "Mau", "Gia goc", "Sale", "Gia sau sale", "Hang", "SL");
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");

        for (int i = start; i < end; i++) {
            Product p = list.get(i);

            String price = String.format("%,.0f", p.getPrice()).replace(",", ".") + " VND";
            String salePrice = String.format("%,.0f", p.getFinalPrice()).replace(",", ".") + " VND";
            String salePercent = p.hasActiveSale() ? String.format("%.2f%%", p.getDiscountPercent()) : "-";

            System.out.printf(
                    "| %-12d | %-15s | %-10s | %-10s | %-15s | %-8s | %-15s | %-15s | %-5d |\n",
                    p.getId(),
                    p.getName(),
                    p.getStorage() + " GB",
                    p.getColor(),
                    price,
                    salePercent,
                    salePrice,
                    p.getCategoryName(),
                    p.getStock()
            );
        }
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");
    }

    private static void showProductsPaging(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("Khong co san pham nao!");
            return;
        }

        int page = 1;
        int pageSize = 5;

        while (true) {
            showProducts(list, page, pageSize);

            System.out.println("n: next | p: prev | 0: thoat");
            String choice = sc.nextLine();

            int totalPages = (int) Math.ceil((double) list.size() / pageSize);

            switch (choice) {
                case "n" -> {
                    if (page < totalPages) page++;
                }
                case "p" -> {
                    if (page > 1) page--;
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void addToCart(User user) {
        System.out.print("Nhap ID san pham: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID san pham hop le!");

        Product p = productService.findById(id);

        if (p == null || p.getStock() <= 0) {
            System.out.println("San pham khong ton tai hoac het hang!");
            return;
        }

        System.out.print("Nhap so luong: ");
        int qty = InputUtil.readIntMin(sc, 1, "Vui long nhap so luong hop le!");

        if (qty > p.getStock()) {
            System.out.println("So luong khong hop le!");
            return;
        }

        cartService.add(user.getId(), p, qty);
    }

    private static void search() {
        System.out.println("1. Tim theo ten");
        System.out.println("2. Tim theo khoang gia");

        int choice = InputUtil.readIntMin(sc, 1, "Vui long nhap lua chon hop le!");
        List<Product> list = new ArrayList<>();

        switch (choice) {
            case 1 -> {
                System.out.print("Nhap ten: ");
                String name = InputUtil.readNonBlank(sc, "Ten tim kiem khong duoc de trong!");
                list = productService.searchByName(name);
            }
            case 2 -> {
                System.out.print("Gia min: ");
                double min = InputUtil.readDoubleRange(sc, 0, Double.MAX_VALUE, "Vui long nhap gia min hop le!");

                System.out.print("Gia max: ");
                double max = InputUtil.readDoubleRange(sc, 0, Double.MAX_VALUE, "Vui long nhap gia max hop le!");

                if (max < min) {
                    System.out.println("Gia max phai lon hon hoac bang gia min!");
                    return;
                }

                list = productService.searchByPrice(min, max);
            }
            default -> {
                System.out.println("Lua chon khong hop le!");
                return;
            }
        }

        showProductsPaging(list);
    }

    private static void checkout(User user) {
        String coupon = "";

        while (true) {
            System.out.print("Ban co muon nhap ma giam gia khong? (Y/N): ");
            String choice = sc.nextLine();

            if (choice.equalsIgnoreCase("N")) {
                break;
            }

            if (choice.equalsIgnoreCase("Y")) {
                System.out.print("Nhap ma giam gia: ");
                String input = sc.nextLine().trim().toUpperCase();

                boolean valid = couponService.isValid(input);

                if (valid) {
                    coupon = input;
                    break;
                } else {
                    System.out.println("Ma khong ton tai!");
                    System.out.println("1. Nhap lai");
                    System.out.println("2. Bo qua");

                    String c = sc.nextLine();
                    if (c.equals("2")) {
                        break;
                    }
                }
            } else {
                System.out.println("Lua chon khong hop le!");
            }
        }

        orderService.checkout(user, coupon);
    }

    private static void orderHistory(User user) {
        List<Order> list = orderService.getOrdersByUser(user.getId());

        if (list.isEmpty()) {
            System.out.println("Chua co don hang!");
            return;
        }

        int page = 1;
        int pageSize = 5;

        while (true) {
            showOrders(list, page, pageSize);

            System.out.println("1. Xem chi tiet");
            System.out.println("n: next | p: prev | 0: thoat");

            String choice = sc.nextLine();
            int total = (int) Math.ceil((double) list.size() / pageSize);

            switch (choice) {
                case "1" -> {
                    viewOrderDetail();
                    list = orderService.getOrdersByUser(user.getId());
                }
                case "n" -> {
                    if (page < total) page++;
                }
                case "p" -> {
                    if (page > 1) page--;
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void showOrders(List<Order> list, int page, int size) {
        int start = (page - 1) * size;
        int end = Math.min(start + size, list.size());

        System.out.println("\n=====LICH SU DON HANG =====");

        for (int i = start; i < end; i++) {
            Order o = list.get(i);
            String total = String.format("%,.0f", o.getTotalPrice()).replace(",", ".") + " VND";

            System.out.printf("ID: %-5d | Tong: %-15s | Trang thai: %-10s | Ngay: %-10s\n",
                    o.getId(), total, o.getStatus(), o.getCreatedAt());
        }
    }

    private static void viewOrderDetail() {
        System.out.print("Nhap ID don: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID don hop le!");

        List<OrderDetail> details = orderService.getOrderDetails(id);
        Order order = orderService.getOrderById(id);

        if (details.isEmpty() || order == null) {
            System.out.println("Khong co chi tiet!");
            return;
        }

        double subTotal = 0;

        System.out.println("\n===== CHI TIET DON =====");
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("| %-10s | %-20s | %-15s | %-5s | %-15s |\n",
                "Ma SP", "Ten SP", "Gia", "SL", "Thanh tien");
        System.out.println("--------------------------------------------------------------------------");

        for (OrderDetail d : details) {
            double total = d.getPrice() * d.getQuantity();
            subTotal += total;

            String price = String.format("%,.0f", d.getPrice()).replace(",", ".") + " VND";
            String totalStr = String.format("%,.0f", total).replace(",", ".") + " VND";

            Product product = productService.findById(d.getProductId());
            String productName = product != null ? product.getName() : "N/A";

            System.out.printf("| %-10d | %-20s | %-15s | %-5d | %-15s |\n",
                    d.getProductId(),
                    productName,
                    price,
                    d.getQuantity(),
                    totalStr
            );
        }

        System.out.println("--------------------------------------------------------------------------");

        double discountAmount = Math.max(0, subTotal - order.getTotalPrice());
        double discountPercent = subTotal > 0 ? (discountAmount / subTotal) * 100 : 0;

        String subTotalStr = String.format("%,.0f", subTotal).replace(",", ".") + " VND";
        String discountAmountStr = String.format("%,.0f", discountAmount).replace(",", ".") + " VND";
        String finalTotalStr = String.format("%,.0f", order.getTotalPrice()).replace(",", ".") + " VND";

        System.out.println("Tam tinh: " + subTotalStr);
        System.out.println("Giam gia: " + String.format("%.2f", discountPercent) + "%");
        System.out.println("Tien duoc giam: " + discountAmountStr);
        System.out.println("Tong gia don hang: " + finalTotalStr);

        System.out.println("1. Huy don");
        System.out.println("0. Quay lai");

        String c = sc.nextLine();

        if (c.equals("1")) {
            System.out.print("Xac nhan huy don (Y/N): ");
            String confirm = sc.nextLine();

            if (confirm.equalsIgnoreCase("Y")) {
                orderService.cancelOrder(id);

                Order updated = orderService.getOrderById(id);
                if (updated != null) {
                    System.out.println("Trang thai moi: " + updated.getStatus());
                }
            } else {
                System.out.println("Da huy thao tac!");
            }
        }
    }

    private static void showAvailableCoupons() {
        List<Coupon> coupons = couponService.findAvailableCoupons();

        if (coupons.isEmpty()) {
            System.out.println("Khong co ma giam gia kha dung!");
            return;
        }

        System.out.println("--------------------------------------------------------------------------------------");
        System.out.printf("| %-15s | %-10s | %-15s | %-16s |\n",
                "Code", "Discount", "Min Order", "Expired");
        System.out.println("--------------------------------------------------------------------------------------");

        for (Coupon coupon : coupons) {
            String expired = coupon.getExpiredDate().toLocalDate().toString();
            System.out.printf("| %-15s | %-9.2f%% | %-15.0f | %-16s |\n",
                    coupon.getCode(),
                    coupon.getDiscountPercent(),
                    coupon.getMinOrderValue(),
                    expired);
        }

        System.out.println("--------------------------------------------------------------------------------------");
    }
}
