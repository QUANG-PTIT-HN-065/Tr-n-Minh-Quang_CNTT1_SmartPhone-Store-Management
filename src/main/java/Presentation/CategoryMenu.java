package Presentation;

import Models.Category;
import Service.impl.CategoryServiceImpl;
import Service.interfaces.ICategoryService;
import Ulity.InputUtil;

import java.util.List;
import java.util.Scanner;

public class CategoryMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final ICategoryService service = new CategoryServiceImpl();

    public static void menu() {
        while (true) {
            System.out.println("\n===== QUẢN LÝ DANH MỤC =====");
            System.out.println("1. Hien thi");
            System.out.println("2. Them");
            System.out.println("3. Sua");
            System.out.println("4. Xoa");
            System.out.println("0. Quay lại");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
                continue;
            }

            switch (choice) {
                case 1 -> show();
                case 2 -> add();
                case 3 -> update();
                case 4 -> delete();
                case 0 -> { return; }
            }
        }
    }

    private static void show() {
        List<Category> list = service.findAll();
        list.forEach(System.out::println);
    }

    private static void add() {
        System.out.print("Nhap ten hang: ");
        String name = InputUtil.readNonBlank(sc, "Ten hang khong duoc de trong!");

        Category c = new Category();
        c.setName(name);

        service.save(c);
        System.out.println("Them thanh cong!");
    }

    private static void update() {
        System.out.print("Nhap ID: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID hop le!");

        System.out.print("Ten moi: ");
        String name = InputUtil.readNonBlank(sc, "Ten moi khong duoc de trong!");

        Category c = new Category(id, name, true);
        service.update(c);

        System.out.println("Cap nhat thành công!");
    }

    private static void delete() {
        System.out.print("Nhap ID: ");
        int id = InputUtil.readIntMin(sc, 1, "Vui long nhap ID hop le!");

        System.out.print("Xac nhan xoa (Y/N): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("Y")) {
            service.delete(id);
            System.out.println("Da xoa!");
        }
    }
}
