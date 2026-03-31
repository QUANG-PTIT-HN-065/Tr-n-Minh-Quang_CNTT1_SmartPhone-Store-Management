package Presentation;

import Models.Order;
import Models.OrderDetail;
import Service.impl.OrderServiceImpl;
import Service.interfaces.IOrderService;

import java.util.List;
import java.util.Scanner;

public class OrderMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final IOrderService service = new OrderServiceImpl();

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
        System.out.print("Nhap trang thai (PENDING/SHIPPING/DELIVERED/CANCELLED): ");
        String status = sc.nextLine();

        show(service.getOrdersByStatus(status));
    }

    private static void update() {
        System.out.print("Nhap ID don: ");
        int id = Integer.parseInt(sc.nextLine());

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
        int id = Integer.parseInt(sc.nextLine());

        List<OrderDetail> list = service.getOrderDetails(id);

        if (list.isEmpty()) {
            System.out.println("Khong co du lieu!");
            return;
        }

        double total = 0;

        System.out.println("\n===== CHI TIET DON =====");
        System.out.println("-----------------------------------------------------");
        System.out.printf("| %-5s | %-10s | %-5s |\n", "SP_ID", "Gia", "SL");
        System.out.println("-----------------------------------------------------");

        for (OrderDetail d : list) {
            double sum = d.getPrice() * d.getQuantity();
            total += sum;

            String price = String.format("%,.0f", d.getPrice()).replace(",", ".") + " VND";

            System.out.printf("| %-5d | %-10s | %-5d |\n",
                    d.getProductId(),
                    price,
                    d.getQuantity());
        }

        System.out.println("-----------------------------------------------------");

        String totalStr = String.format("%,.0f", total).replace(",", ".") + " VND";
        System.out.println("Tong tien: " + totalStr);
    }
}