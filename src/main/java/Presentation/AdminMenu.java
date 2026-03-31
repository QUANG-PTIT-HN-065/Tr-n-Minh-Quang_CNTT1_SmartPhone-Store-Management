package Presentation;

import java.util.Scanner;

public class AdminMenu {

    private static final Scanner sc = new Scanner(System.in);

    public static void menu() {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Quan ly san pham");
            System.out.println("2. Quan ly Danh muc");
            System.out.println("3. Quan ly don hang");
            System.out.println("4. Flash Sale");
            System.out.println("5. Ma giam gia (Coupon)");
            System.out.println("6. Thong ke Doanh thu");
            System.out.println("0. Dang xuat");

            System.out.print("Chon: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
                continue;
            }

            switch (choice) {
                case 1 -> ProductMenu.menu();
                case 2 -> CategoryMenu.menu();
                case 3 -> OrderMenu.menu();
                case 0 -> {
                    System.out.println("Đăng xuất...");
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }
}