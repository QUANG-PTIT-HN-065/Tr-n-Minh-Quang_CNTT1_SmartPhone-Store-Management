package Presentation;

import Models.Product;
import Service.impl.ProductServiceImpl;
import Service.interfaces.IProductService;
import Service.impl.CategoryServiceImpl;
import Service.interfaces.ICategoryService;

import java.util.List;
import java.util.Scanner;

public class ProductMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final IProductService service = new ProductServiceImpl();
    private static final ICategoryService categoryService = new CategoryServiceImpl();

    public static void menu() {
        while (true) {
            int choice;
            System.out.println("\n===== PRODUCT =====");
            System.out.println("1. Hien thi");
            System.out.println("2. Them");
            System.out.println("3. Sua");
            System.out.println("4. Xoa");
            System.out.println("5. Tim kiem");
            System.out.println("0. Quay lai");
            System.out.print("Lua chon: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
                continue;
            }
            switch (choice) {
                case 1 -> show(service.findAll());
                case 2 -> add();
                case 3 -> update();
                case 4 -> delete();
                case 5 -> search();
                case 0 -> { return; }
            }
        }
    }

    private static void printHeader() {
        System.out.println("---------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-3s | %-15s | %-10s | %-10s | %-15s | %-15s | %-5s | %-20s |\n",
                "ID", "Ten", "Dung luong", "Mau", "Gia", "Hang", "SL", "Mo ta");
        System.out.println("---------------------------------------------------------------------------------------------------------------");
    }

    private static void show(List<Product> list) {
        printHeader();
        list.forEach(System.out::println);
        System.out.println("---------------------------------------------------------------------------------------------------------------");
    }

    private static int chooseCategory() {
        System.out.println("\n=== DANH SACH HANG ===");
        categoryService.findAll().forEach(System.out::println);

        System.out.print("Nhap categoryId: ");
        return Integer.parseInt(sc.nextLine());
    }

    private static void add() {
        Product p = inputProduct(new Product());

        service.save(p);
    }

    private static void update() {
        System.out.print("Nhap ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Product old = service.findById(id);
        if (old == null) {
            System.out.println("Khong tim thay!");
            return;
        }

        System.out.println("\n--- THONG TIN CU ---");
        show(List.of(old));

        Product newP = inputProduct(new Product());
        newP.setId(id);

        System.out.println("\n--- THONG TIN MOI ---");
        showPreview(newP);

        System.out.print("Xac nhan cap nhat (Y/N): ");
        if (sc.nextLine().equalsIgnoreCase("Y")) {
            service.update(newP);
            System.out.println("Cap nhat thanh cong!");
        } else {
            System.out.println("Da huy!");
        }
    }

    private static void delete() {
        System.out.print("Nhap ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Product p = service.findById(id);
        if (p == null) {
            System.out.println("Khong tim thay!");
            return;
        }

        System.out.println("\n--- SAN PHAM SE XOA ---");
        show(List.of(p));

        System.out.print("Xac nhan xoa (Y/N): ");
        if (sc.nextLine().equalsIgnoreCase("Y")) {
            service.delete(id);
            System.out.println("Da xoa!");
        } else {
            System.out.println("Da huy!");
        }
    }

    private static void search() {
        System.out.print("Ten can tim: ");
        String name = sc.nextLine();

        show(service.search(name));
    }

    private static Product inputProduct(Product p) {
        System.out.print("Ten: ");
        p.setName(sc.nextLine());

        p.setCategoryId(chooseCategory());

        System.out.print("Dung luong: ");
        p.setStorage(sc.nextLine());

        System.out.print("Mau: ");
        p.setColor(sc.nextLine());

        while (true) {
            double price;
            try {
                System.out.print("Gia: ");
                price = Double.parseDouble(sc.nextLine());
                p.setPrice(price);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap gia hop le!");
            }
        }


        System.out.print("So luong: ");
        p.setStock(Integer.parseInt(sc.nextLine()));

        System.out.print("Mo ta: ");
        p.setDescription(sc.nextLine());

        return p;
    }

    private static void showPreview(Product p) {
        printHeader();

        String categoryName = "N/A";

        try {
            categoryName = categoryService
                    .findAll()
                    .stream()
                    .filter(c -> c.getId() == p.getCategoryId())
                    .findFirst()
                    .map(c -> c.getName())
                    .orElse("N/A");
        } catch (Exception e) {
            // ignore
        }

        System.out.printf(
                "| %-3d | %-15s | %-10s | %-10s | %-15.0f | %-15s | %-5d | %-20s |\n",
                p.getId(),
                p.getName(),
                p.getStorage(),
                p.getColor(),
                p.getPrice(),
                categoryName,
                p.getStock(),
                p.getDescription()
        );

        System.out.println("---------------------------------------------------------------------------------------------------------------");
    }
}