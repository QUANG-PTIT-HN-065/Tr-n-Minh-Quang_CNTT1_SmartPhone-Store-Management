package Presentation;

import Models.User;
import Service.impl.AuthServiceImpl;
import Service.interfaces.IAuthService;

import java.util.Scanner;

public class AuthMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final IAuthService authService = new AuthServiceImpl();

    public static void menu() {
        while (true) {
            System.out.println("1. Dang nhap");
            System.out.println("2. Dang ky");
            System.out.println("0. Thoat");
            System.out.print("Nhap lua chon: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
                continue;
            }

            switch (choice) {
                case 1 -> login();
                case 2 -> register();
                case 0 -> System.exit(0);
            }
        }
    }

    private static void register() {
        User user = new User();

        String name;
        do {
            System.out.print("Tên: ");
            name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Tên không được để trống!");
            }
        } while (name.isEmpty());
        user.setName(name);

        String email;
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        do {
            System.out.print("Email: ");
            email = sc.nextLine().trim();
            if (!email.matches(emailRegex)) {
                System.out.println("Email không hợp lệ!");
            }
        } while (!email.matches(emailRegex));
        user.setEmail(email);

        String password;
        do {
            System.out.print("Password: ");
            password = sc.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("Password không được để trống!");
            }
        } while (password.isEmpty());
        user.setPassword(password);

        String phone;
        String phoneRegex = "^\\d{10}$";
        do {
            System.out.print("Phone: ");
            phone = sc.nextLine().trim();
            if (!phone.matches(phoneRegex)) {
                System.out.println("Số điện thoại phải đúng 10 chữ số!");
            }
        } while (!phone.matches(phoneRegex));
        user.setPhone(phone);

        String address;
        do {
            System.out.print("Address: ");
            address = sc.nextLine().trim();
            if (address.isEmpty()) {
                System.out.println("Địa chỉ không được để trống!");
            }
        } while (address.isEmpty());
        user.setAddress(address);

        boolean result = authService.register(user);

        if (result) {
            System.out.println("Đăng ký thành công!");
        } else {
            System.out.println("Đăng ký thất bại!");
        }
    }

    private static void login() {
        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = authService.login(email, password);

        if (user == null) {
            System.out.println("Sai tai khoan hoac mat khau!");
            return;
        }

        if (user.getRole() == User.Role.ADMIN) {
            System.out.println("Dang nhap ADMIN");
            AdminMenu.menu();
        } else {
            System.out.println("Dang nhap CUSTOMER");
            CustomerMenu.menu(user);
        }
    }
}