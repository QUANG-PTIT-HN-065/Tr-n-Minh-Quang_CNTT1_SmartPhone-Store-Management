package Presentation;

import Models.FlashSale;
import Models.Product;
import Service.impl.FlashSaleServiceImpl;
import Service.impl.ProductServiceImpl;
import Service.interfaces.IFlashSaleService;
import Service.interfaces.IProductService;
import Ulity.InputUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class FlashSaleMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final IFlashSaleService flashSaleService = new FlashSaleServiceImpl();
    private static final IProductService productService = new ProductServiceImpl();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void menu() {
        while (true) {
            System.out.println("\n===== FLASH SALE =====");
            System.out.println("1. Tao flash sale");
            System.out.println("2. Danh sach tat ca flash sale");
            System.out.println("3. Danh sach flash sale dang hoat dong");
            System.out.println("0. Quay lai");
            System.out.print("Nhap lua chon: ");

            int choice = InputUtil.readInt(sc, "Vui long nhap so hop le!");

            switch (choice) {
                case 1 -> create();
                case 2 -> show(flashSaleService.findAll());
                case 3 -> show(flashSaleService.findActive());
                case 0 -> {
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void create() {
        showProducts();

        FlashSale flashSale = new FlashSale();

        System.out.print("Nhap ID san pham: ");
        int productId = InputUtil.readIntMin(sc, 1, "ID san pham phai la so nguyen duong!");
        Product product = productService.findById(productId);
        if (product == null || !product.isStatus()) {
            System.out.println("Khong tim thay san pham hop le!");
            return;
        }

        System.out.print("Nhap phan tram giam (0 < x <= 100): ");
        double discount = InputUtil.readDoubleRange(sc, 0.01, 100, "Phan tram giam phai lon hon 0 va khong qua 100!");

        System.out.println("Nhap ngay bat dau theo dinh dang yyyy-MM-dd. He thong mac dinh 00:00.");
        LocalDateTime startTime = InputUtil.readDateAtStartOfDay(sc, "yyyy-MM-dd", "Sai dinh dang ngay, vui long nhap lai!");

        System.out.println("Nhap ngay ket thuc theo dinh dang yyyy-MM-dd. He thong mac dinh 00:00.");
        LocalDateTime endTime = InputUtil.readDateAtStartOfDay(sc, "yyyy-MM-dd", "Sai dinh dang ngay, vui long nhap lai!");

        flashSale.setProductId(productId);
        flashSale.setDiscountPercent(discount);
        flashSale.setStartTime(startTime);
        flashSale.setEndTime(endTime);

        try {
            flashSaleService.create(flashSale);
            System.out.println("Tao flash sale thanh cong!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Khong the tao flash sale. Vui long kiem tra bang flash_sales trong database.");
        }
    }

    private static void show(List<FlashSale> flashSales) {
        if (flashSales.isEmpty()) {
            System.out.println("Khong co flash sale nao!");
            return;
        }

        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-10s | %-10s | %-16s | %-16s | %-8s |\n",
                "ID", "Product ID", "Discount", "Start", "End", "Status");
        System.out.println("------------------------------------------------------------------------------------------");

        for (FlashSale flashSale : flashSales) {
            System.out.printf("| %-5d | %-10d | %-9.2f%% | %-16s | %-16s | %-8s |\n",
                    flashSale.getId(),
                    flashSale.getProductId(),
                    flashSale.getDiscountPercent(),
                    flashSale.getStartTime().format(FORMATTER),
                    flashSale.getEndTime().format(FORMATTER),
                    flashSale.isActive() ? "ACTIVE" : "INACTIVE");
        }

        System.out.println("------------------------------------------------------------------------------------------");
    }

    private static void showProducts() {
        List<Product> products = productService.findAll();
        if (products.isEmpty()) {
            System.out.println("Khong co san pham nao de tao flash sale!");
            return;
        }

        System.out.println("\n===== SAN PHAM HIEN CO =====");
        ProductMenu.show(products);
    }
}
