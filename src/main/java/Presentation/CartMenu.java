package Presentation;

import Models.CartItem;
import Models.User;
import Service.impl.CartServiceImpl;
import Service.interfaces.ICartService;

import java.util.List;
import java.util.Scanner;

public class CartMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final ICartService cartService = new CartServiceImpl();

    public static void menu(User user, ICartService cartService) {
        while (true) {
            List<CartItem> cart = cartService.getCart(user.getId());

            if (cart.isEmpty()) {
                System.out.println("Gio hang rong!");
                return;
            }

            System.out.println("\n===== GIO HANG =====");
            System.out.println("-------------------------------------------------------------");
            System.out.printf("| %-3s | %-20s | %-15s | %-5s |\n",
                    "Ma", "Ten", "Gia", "SL");
            System.out.println("-------------------------------------------------------------");

            double total = 0;

            for (CartItem item : cart) {
                String price = String.format("%,.0f", item.getPrice()).replace(",", ".") + " VND";

                System.out.printf("| %-3d | %-20s | %-15s | %-5d |\n",
                        item.getProductId(),
                        item.getProductName(),
                        price,
                        item.getQuantity()
                );

                total += item.getPrice() * item.getQuantity();
            }

            System.out.println("-------------------------------------------------------------");

            String totalStr = String.format("%,.0f", total).replace(",", ".") + " VND";
            System.out.println("Tong tien: " + totalStr);

            System.out.println("\n1. Xoa san pham");
            System.out.println("0. Thoat");

            System.out.print("Lua chon cua ban: ");
            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1 -> remove(user);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void remove(User user) {
        System.out.print("Nhap ID san pham can xoa: ");
        int productId = Integer.parseInt(sc.nextLine());

        cartService.remove(user.getId(), productId);
    }
}