package ui;

import java.util.Scanner;
import model.User;
import service.*;

public class Main {

    static void customerMenu(Scanner sc,int userId){
        CustomerService c=new CustomerService();

        while(true){
            System.out.println("\n");
            System.out.println("╔════════ CUSTOMER ═══════╗");
            System.out.println("║ 1. Xem menu             ║");
            System.out.println("║ 2. Gọi món              ║");
            System.out.println("║ 3. Xem món đã gọi       ║");
            System.out.println("║ 4. Hủy món              ║");
            System.out.println("║ 5. Thanh toán           ║");
            System.out.println("║ 0. Đăng xuất            ║");
            System.out.println("╚═════════════════════════╝");

            int x=sc.nextInt();

            switch(x){
                case 1: c.showMenu(); break;
                case 2: c.order(userId); break;
                case 3:
                    c.viewByUser(userId);
                    break;
                case 4: c.cancel(); break;
                case 5: c.pay(userId); break;
                default: return;
            }
        }
    }

    static void chefMenu(Scanner sc){
        ChefService chef=new ChefService();

        while(true){
            System.out.println("\n");
            System.out.println("╔════════ CHEF ═══════════╗");
            System.out.println("║ 1. Xem món              ║");
            System.out.println("║ 2. Cập nhật trạng thái  ║");
            System.out.println("║ 0. Đăng xuất            ║");
            System.out.println("╚═════════════════════════╝");
            int c=sc.nextInt();

            switch(c){
                case 1: chef.show(); break;
                case 2: chef.run(); break;
                default: return;
            }
        }
    }

    static void managerMenu(Scanner sc){
        ManagerService m=new ManagerService();

        while(true){
            System.out.println("\n");
            System.out.println("╔════════ MANAGER ════════╗");
            System.out.println("║ 1. Quản lý MENU         ║");
            System.out.println("║ 2. Quản lý bàn          ║");
            System.out.println("║ 3. Khóa user            ║");
            System.out.println("║ 4. Hiển thị user        ║");
            System.out.println("║ 5. Tạo tài khoản chef   ║");
            System.out.println("║ 0. Đăng xuất            ║");
            System.out.println("╚═════════════════════════╝");

            int c=sc.nextInt();

            switch(c){
                case 1: m.menuManager(); break;
                case 2: m.tableManager(); break;
                case 3: m.banUser(); break;
                case 4: m.showUsers(); break;
                case 5: m.createChef(); break;
                default: return;
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        AuthService auth=new AuthService();

        while(true){
            System.out.println("\n");
            System.out.println("╔═══ HỆ THỐNG NHÀ HÀNG ═══╗");
            System.out.println("║ 1. Đăng Ký              ║");
            System.out.println("║ 2. Đăng Nhập            ║");
            System.out.println("║ 0. Thoát                ║");
            System.out.println("╚═════════════════════════╝");

            int choice=sc.nextInt();
            sc.nextLine();

            switch(choice){

                case 1:
                    while(true){
                        String u;
                        while(true) {
                            System.out.print("Username: ");
                            u = sc.nextLine();
                            if (u == null || u.trim().isEmpty()) {
                                System.out.println("Username không được để trống");
                                continue;
                            }
                            break;
                        }

                        String p;
                        while(true) {
                            System.out.print("Password: ");
                            p = sc.nextLine();
                            if (p == null || p.trim().isEmpty()) {
                                System.out.println("Password không được để trống");
                                continue;
                            }
                            if (p.length() < 3) {
                                System.out.println("Password phải >= 3 ký tự");
                                continue;
                            }
                            break;
                        }

                        String fullName;
                        while(true) {
                            System.out.print("Full name: ");
                            fullName = sc.nextLine();
                            if (fullName == null || fullName.trim().isEmpty()) {
                                System.out.println("Full name không được để trống");
                                continue;
                            }
                            break;
                        }

                        String email;
                        while(true) {
                            System.out.print("Email: ");
                            email = sc.nextLine();
                            if (email == null || email.trim().isEmpty()) {
                                System.out.println("Email không được để trống");
                                continue;
                            }
                            if (!email.contains("@")) {
                                System.out.println("Email không hợp lệ");
                                continue;
                            }
                            break;
                        }

                        if(auth.register(u, p, fullName, email)) break;
                    }
                    break;

                case 2:
                    User user=null;

                    while(user==null){
                        System.out.print("Username: ");
                        String u=sc.nextLine();
                        System.out.print("Password: ");
                        String p=sc.nextLine();

                        user=auth.login(u,p);

                        if(user==null){
                            if (u == null || u.trim().isEmpty() || p == null || p.trim().isEmpty()) {
                                // Thông báo lỗi đã in trong AuthService
                                continue;
                            }
                            System.out.println("Sai tài khoản hoặc mật khẩu!");
                        }
                    }

                    System.out.println("Đăng nhập thành công");

                    switch(user.getRoleId()){
                        case 1: managerMenu(sc); break;
                        case 2: chefMenu(sc); break;
                        case 3: customerMenu(sc,user.getId()); break;
                    }
                    break;
                default:
//                    System.out.println("");
                    return;
            }
        }
    }
}