package Presentation;

import Models.Order;
import Models.OrderDetail;
import Models.Product;
import Service.impl.OrderServiceImpl;
import Service.impl.ProductServiceImpl;
import Service.interfaces.IOrderService;
import Service.interfaces.IProductService;
import Ulity.InputUtil;

import java.util.List;
import java.util.Scanner;

public class OrderMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final IOrderService service = new OrderServiceImpl();
    private static final IProductService productService = new ProductServiceImpl();

    public static void menu() {
        while (true) {
            System.out.println("\n===== QUAN LY DON HANG =====");
            System.out.println("1. Tat ca don hang");
            System.out.println("2. Loc theo trang thai");
            System.out.println("3. Cap nhat trang thai");
            System.out.println("4. Xem chi tiet");
            System.out.println("0. Quay lai");
            System.out.print("Nhap lua chon: ");


            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> show(service.getAllOrders());
                case "2" -> filter();
                case "3" -> update();
                case "4" -> viewDetail();
                case "0" -> { return; }
            }
        }
    }

    private static void show(List<Order> list) {
        if (list.isEmpty()) {
            System.out.println("Khong co don hang!");
            return;
        }

        list.forEach(o -> {
            String total = String.format("%,.0f", o.getTotalPrice()).replace(",", ".") + " VND";
            System.out.printf("ID: %d | User: %d | Tong: %s | Trang thai: %s | Ngay: %s\n",
                    o.getId(), o.getUserId(), total, o.getStatus(), o.getCreatedAt());
        });
    }

    private static void filter() {
        System.out.println("Chon trang thai:");
        System.out.println("1. PENDING");
        System.out.println("2. SHIPPING");
        System.out.println("3. DELIVERED");
        System.out.println("4. CANCELLED");

        String choice = sc.nextLine();

        String status = switch (choice) {
            case "1" -> "PENDING";
            case "2" -> "SHIPPING";
            case "3" -> "DELIVERED";
            case "4" -> "CANCELLED";
            default -> {
                System.out.println("Lua chon khong hop le!");
                yield null;
            }
        };

        if (status != null) {
            show(service.getOrdersByStatus(status));
        }
    }

    private static void update() {
        System.out.print("Nhap ID don: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID don hop le!");

        System.out.println("Chon trang thai:");
        System.out.println("1. PENDING");
        System.out.println("2. SHIPPING");
        System.out.println("3. DELIVERED");
        System.out.println("4. CANCELLED");

        String choice = sc.nextLine();
        String status = switch (choice) {
            case "1" -> "PENDING";
            case "2" -> "SHIPPING";
            case "3" -> "DELIVERED";
            case "4" -> "CANCELLED";
            default -> {
                System.out.println("Lua chon khong hop le!");
                yield null;
            }
        };

        if (status != null) {
            service.updateStatus(id, status);
        }
    }
    private static void viewDetail() {
        System.out.print("Nhap ID don: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID don hop le!");

        List<OrderDetail> list = service.getOrderDetails(id);
        Order order = service.getOrderById(id);

        if (list.isEmpty() || order == null) {
            System.out.println("Khong co du lieu!");
            return;
        }

        double subTotal = 0;

        System.out.println("\n===== CHI TIET DON =====");
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("| %-10s | %-20s | %-15s | %-5s | %-15s |\n",
                "Ma SP", "Ten SP", "Gia", "SL", "Thanh tien");
        System.out.println("--------------------------------------------------------------------------");

        for (OrderDetail d : list) {
            double lineTotal = d.getPrice() * d.getQuantity();
            subTotal += lineTotal;

            String price = String.format("%,.0f", d.getPrice()).replace(",", ".") + " VND";
            String lineTotalStr = String.format("%,.0f", lineTotal).replace(",", ".") + " VND";
            Product product = productService.findById(d.getProductId());
            String productName = product != null ? product.getName() : "N/A";

            System.out.printf("| %-10d | %-20s | %-15s | %-5d | %-15s |\n",
                    d.getProductId(),
                    productName,
                    price,
                    d.getQuantity(),
                    lineTotalStr);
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
    }
}
