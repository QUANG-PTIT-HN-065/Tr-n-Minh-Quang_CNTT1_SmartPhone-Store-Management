package Presentation;

import Models.Category;
import Models.Product;
import Service.impl.ProductServiceImpl;
import Service.interfaces.IProductService;
import Service.impl.CategoryServiceImpl;
import Service.interfaces.ICategoryService;
import Ulity.InputUtil;
import Ulity.Validator;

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
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-3s | %-15s | %-10s | %-10s | %-15s | %-8s | %-15s | %-15s | %-5s | %-20s |\n",
                "ID", "Ten", "Dung luong", "Mau", "Gia goc", "Sale", "Gia sau sale", "Hang", "SL", "Mo ta");
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------");
    }

    public static void show(List<Product> list) {
        printHeader();
        list.forEach(System.out::println);
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------");
    }

    private static int chooseCategory() {
        List<Models.Category> categories = categoryService.findAll();
        System.out.println("\n=== DANH SACH HANG ===");
        categories.forEach(System.out::println);

        while (true) {
            System.out.print("Nhap categoryId: ");
            int categoryId = InputUtil.readIntMin(sc, 1, "Vui long nhap categoryId hop le!");
            boolean exists = categories.stream().anyMatch(c -> c.getId() == categoryId);
            if (exists) {
                return categoryId;
            }
            System.out.println("Category khong ton tai!");
        }
    }

    private static void add() {
        try {
            Product p = inputProduct(new Product());
            service.save(p);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void update() {
        System.out.print("Nhap ID: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID hop le!");

        Product old = service.findById(id);
        if (old == null) {
            System.out.println("Khong tim thay!");
            return;
        }

        System.out.println("\n--- THONG TIN CU ---");
        show(List.of(old));

        try {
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
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void delete() {
        System.out.print("Nhap ID: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID hop le!");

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
        String name = InputUtil.readNonBlank(sc, "Ten can tim khong duoc de trong!");

        show(service.search(name));
    }

    private static Product inputProduct(Product p) {
        System.out.print("Ten: ");
        p.setName(InputUtil.readNonBlank(sc, "Ten khong duoc de trong!"));

        p.setCategoryId(chooseCategory());

        System.out.print("Dung luong: ");
        p.setStorage(InputUtil.readNonBlank(sc, "Dung luong khong duoc de trong!"));

        System.out.print("Mau: ");
        p.setColor(InputUtil.readNonBlank(sc, "Mau khong duoc de trong!"));

        System.out.print("Gia: ");
        p.setPrice(InputUtil.readDoubleRange(sc, 0.01, Double.MAX_VALUE, "Gia phai lon hon 0!"));


        System.out.print("So luong: ");
        p.setStock(InputUtil.readIntMin(sc, 1, "So luong phai lon hon 0!"));

        System.out.print("Mo ta: ");
        p.setDescription(InputUtil.readNonBlank(sc, "Mo ta khong duoc de trong!"));

        if (!Validator.isNotBlank(p.getName()) || !Validator.isNotBlank(p.getStorage())
                || !Validator.isNotBlank(p.getColor()) || !Validator.isNotBlank(p.getDescription())) {
            throw new IllegalArgumentException("Thong tin san pham khong hop le!");
        }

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
                    .map(Category::getName)
                    .orElse("N/A");
        } catch (Exception e) {
            // ignore
        }

        System.out.printf(
                "| %-3d | %-15s | %-10s | %-10s | %-15.0f | %-8s | %-15.0f | %-15s | %-5d | %-20s |\n",
                p.getId(),
                p.getName(),
                p.getStorage(),
                p.getColor(),
                p.getPrice(),
                p.hasActiveSale() ? String.format("%.2f%%", p.getDiscountPercent()) : "-",
                p.getFinalPrice(),
                categoryName,
                p.getStock(),
                p.getDescription()
        );

        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------");
    }
}
