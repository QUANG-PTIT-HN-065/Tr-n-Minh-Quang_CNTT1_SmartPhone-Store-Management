package Presentation;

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
            int choice = 0;
            System.out.println("\n===== ONLINE PHONE STORE =====");
            System.out.println("1. Danh sach san pham");
            System.out.println("2. Them san pham vao gio hang");
            System.out.println("3. chi tiet gio hang");
            System.out.println("4. Xac nhan dat hang");
            System.out.println("5. lich su don hang");
            System.out.println("6. Tim kiem san pham");
            System.out.println("0. Dang xuat");

            System.out.print("Chon: ");
            try {choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
                continue;
            }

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
                case 0 -> {
                    System.out.println("Đăng xuất...");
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

        System.out.println("---------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-15s | %-15s | %-10s | %-10s | %-15s | %-15s | %-5s |\n",
                "Ma san pham", "Ten", "Dung luong", "Mau", "Gia", "Hang", "SL");
        System.out.println("---------------------------------------------------------------------------------------------------------------");

        for (int i = start; i < end; i++) {
            Product p = list.get(i);

            String price = String.format("%,.0f", p.getPrice()).replace(",", ".") + " VND";

            System.out.printf(
                    "| %-15d | %-15s | %-10s | %-10s | %-15s | %-15s | %-5d |\n",
                    p.getId(),
                    p.getName(),
                    p.getStorage() + " GB",
                    p.getColor(),
                    price,
                    p.getCategoryName(),
                    p.getStock()
            );
        }
        System.out.println("---------------------------------------------------------------------------------------------------------------");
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
            }
        }
    }

    private static void addToCart(User user) {
        List<Product> list = productService.findAll()
                .stream()
                .filter(p -> p.getStock() > 0)
                .toList();

        System.out.print("Nhap ID san pham: ");
        int id = Integer.parseInt(sc.nextLine());

        Product p = productService.findById(id);

        if (p == null || p.getStock() <= 0) {
            System.out.println("San pham khong ton tai hoac het hang!");
            return;
        }

        System.out.print("Nhap so luong: ");
        int qty = Integer.parseInt(sc.nextLine());

        if (qty <= 0 || qty > p.getStock()) {
            System.out.println("So luong khong hop le!");
            return;
        }

        cartService.add(user.getId(), p, qty);
    }
    // case 5
    private static void search() {
        System.out.println("1. Tim theo ten");
        System.out.println("2. Tim theo khoang gia");

        int choice = Integer.parseInt(sc.nextLine());

        List<Product> list = new ArrayList<>();

        switch (choice) {
            case 1 -> {
                System.out.print("Nhap ten: ");
                String name = sc.nextLine();
                list = productService.searchByName(name);
            }
            case 2 -> {
                System.out.print("Gia min: ");
                double min = Double.parseDouble(sc.nextLine());

                System.out.print("Gia max: ");
                double max = Double.parseDouble(sc.nextLine());

                list = productService.searchByPrice(min, max);
            }
        }

        showProductsPaging(list);
    }

    // case 4
    private static void checkout(User user) {
//        CartMenu.menu(user, CustomerMenu.cartService);
        String coupon = "";

        while (true) {
            System.out.print("Ban co muon nhap ma giam gia khong? (Y/N): ");
            String choice = sc.nextLine();

            if (choice.equalsIgnoreCase("N")) {
                break;
            }

            if (choice.equalsIgnoreCase("Y")) {
                System.out.print("Nhap ma giam gia: ");
                String input = sc.nextLine();

                boolean valid = couponService.isValid(input);

                if (valid) {
                    coupon = input;
                    break;
                } else {
                    System.out.println("Ma khong ton tai!");
                    System.out.println("1. Nhap lai");
                    System.out.println("2. Bo qua");

                    String c = sc.nextLine();
                    if (c.equals("2")) break;
                }
            } else {
                System.out.println("Lua chon khong hop le!");
            }
        }

        orderService.checkout(user, coupon);
    }

    // case 5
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
                case "n" -> { if (page < total) page++; }
                case "p" -> { if (page > 1) page--; }
                case "0" -> { return; }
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
        int id = Integer.parseInt(sc.nextLine());

        List<OrderDetail> details = orderService.getOrderDetails(id);

        if (details.isEmpty()) {
            System.out.println("Khong co chi tiet!");
            return;
        }

        double sum = 0;

        System.out.println("\n===== CHI TIET DON =====");

        for (OrderDetail d : details) {
            double total = d.getPrice() * d.getQuantity();
            sum += total;

            String price = String.format("%,.0f", d.getPrice()).replace(",", ".") + " VND";

            System.out.printf("SP: %d | Gia: %s | SL: %d\n",
                    d.getProductId(), price, d.getQuantity());
        }

        String totalStr = String.format("%,.0f", sum).replace(",", ".") + " VND";
        System.out.println("Tong: " + totalStr);

        System.out.println("1. Huy don");
        System.out.println("0. Quay lai");

        String c = sc.nextLine();

        if (c.equals("1")) {
            orderService.cancelOrder(id);

            Order updated = orderService.getOrderById(id);
            System.out.println("Trang thai moi: " + updated.getStatus());
        }
    }}