package service;

import dao.*;
import java.util.*;
import model.*;
import utils.PasswordUtil;

public class ManagerService {

    UserDAO userDAO = new UserDAO();
    OrderItemDAO itemDAO = new OrderItemDAO();
    MenuDAO menuDAO = new MenuDAO();
    CategoryDAO categoryDAO = new CategoryDAO();
    TableDAO tableDAO = new TableDAO();
    Scanner sc = new Scanner(System.in);

    public void menuManager() {
        while (true) {
            System.out.println("\n");
            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║          QUẢN LÝ MENU              ║");
            System.out.println("╠══════╦═════════════════════════════╣");
            System.out.println("║ 1    ║ Thêm món                    ║");
            System.out.println("║ 2    ║ Sửa món                     ║");
            System.out.println("║ 3    ║ Xóa món                     ║");
            System.out.println("║ 4    ║ Tìm kiếm                    ║");
            System.out.println("║ 5    ║ Hiển thị tất cả             ║");
            System.out.println("║ 6    ║ Hiển thị theo danh mục      ║");
            System.out.println("║ 0    ║ Thoát                       ║");
            System.out.println("╚══════╩═════════════════════════════╝");

            int c = sc.nextInt();

            switch (c) {

                case 1:
                    addMenu();
                    break;
                case 2:
                    updateMenu();
                    break;
                case 3:
                    deleteMenu();
                    break;
                case 4:
                    searchMenu();
                    break;
                case 5:
                    showMenu();
                    break;
                case 6:
                    showMenuByCategory();
                    break;
                default:
                    return;
            }
        }
    }

    public void addMenu() {
        sc.nextLine();

        // Get list of categories
        List<Category> categories = categoryDAO.getAll();
        if (categories.isEmpty()) {
            System.out.println("Không có danh mục nào. Vui lòng thêm danh mục trước.");
            return;
        }

        // Choose category
        int categoryId = -1;
        while (true) {
            System.out.println("\nChọn danh mục:");
            for (Category cat : categories) {
                System.out.println("| " + cat.getId() + " | " + cat.getName());
            }

            System.out.print("Lựa chọn danh mục: ");

            if (sc.hasNextInt()) {
                categoryId = sc.nextInt();

                if (categoryId <= 0) {
                    System.out.println("ID phải > 0, vui lòng nhập lại.");
                    continue;
                }

                Category found = null;
                for (Category cat : categories) {
                    if (cat.getId() == categoryId) {
                        found = cat;
                        break;
                    }
                }

                if (found != null) {
                    break;
                } else {
                    System.out.println("Danh mục không tồn tại, vui lòng nhập lại.");
                }

            } else {
                sc.next();
                System.out.println("Vui lòng nhập số nguyên hợp lệ.");
            }
        }

        sc.nextLine();

        String name = "";
        while (true) {
            System.out.print("Tên món: ");
            name = sc.nextLine();
            if (!name.trim().isEmpty()) {
                if (menuDAO.findByName(name) == null) {
                    break;
                } else {
                    System.out.println("Tên món đã tồn tại, vui lòng nhập lại.");
                }
            } else {
                System.out.println("Tên không hợp lệ, vui lòng nhập lại.");
            }
        }

        double price = 0;
        while (true) {
            System.out.print("Giá: ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Giá không được để trống, vui lòng nhập lại.");
                continue;
            }
            try {
                price = Double.parseDouble(line);
                if (price > 0) {
                    break;
                }
                System.out.println("Giá phải là số dương > 0, vui lòng nhập lại.");
            } catch (NumberFormatException e) {
                System.out.println("Giá phải là số hợp lệ, vui lòng nhập lại.");
            }
        }

        int stock = 0;
        while (true) {
            System.out.print("Số lượng tồn kho: ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Số lượng không được để trống, vui lòng nhập lại.");
                continue;
            }
            try {
                stock = Integer.parseInt(line);
                if (stock >= 0) {
                    break;
                }
                System.out.println("Số lượng phải là số nguyên >= 0, vui lòng nhập lại.");
            } catch (NumberFormatException e) {
                System.out.println("Số lượng phải là số nguyên hợp lệ, vui lòng nhập lại.");
            }
        }

        menuDAO.add(name, price, categoryId, stock, true);
        System.out.println("Thêm thành công");
    }

    public void updateMenu() {
        int id = -1;
        MenuItem oldItem = null;
        while (true) {
            System.out.print("Nhập ID: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                oldItem = menuDAO.find(id);
                if (oldItem != null) {
                    System.out.println("Thông tin cũ:");
                    System.out.println(oldItem.getId() + " " + oldItem.getName() + " " + oldItem.getPrice());
                    break;
                } else {
                    System.out.println("Không tồn tại, vui lòng nhập lại ID.");
                }
            } else {
                sc.next();
                System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
            }
        }

        if (oldItem == null) {
            return;
        }

        sc.nextLine();

        List<Category> categories = categoryDAO.getAll();
        int categoryId = oldItem.getCategoryId();
        if (!categories.isEmpty()) {
            System.out.println("\nChọn danh mục mới (hiện tại: ID " + oldItem.getCategoryId() + "):");
            for (Category cat : categories) {
                System.out.println("| " + cat.getId() + " | " + cat.getName());
            }
            System.out.println("| 0 | Giữ nguyên");
            System.out.print("Lựa chọn danh mục: ");
            if (sc.hasNextInt()) {
                int choice = sc.nextInt();
                if (choice != 0) {
                    for (Category cat : categories) {
                        if (cat.getId() == choice) {
                            categoryId = choice;
                            break;
                        }
                    }
                }
            } else {
                sc.next();
            }

            sc.nextLine();
        }

        String name = "";
        while (true) {
            System.out.print("Tên mới (hiện tại: " + oldItem.getName() + "): ");
            name = sc.nextLine();
            if (!name.trim().isEmpty()) {
                MenuItem existing = menuDAO.findByName(name);
                if (existing == null || existing.getId() == id) {
                    break;
                } else {
                    System.out.println("Tên món đã tồn tại, vui lòng nhập lại.");
                }
            } else {
                System.out.println("Tên không hợp lệ, vui lòng nhập lại.");
            }
        }

        double price = 0;
        while (true) {
            System.out.print("Giá mới (hiện tại: " + oldItem.getPrice() + "): ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Giá không được để trống, vui lòng nhập lại.");
                continue;
            }
            try {
                price = Double.parseDouble(line);
                if (price > 0) {
                    break;
                }
                System.out.println("Giá phải là số dương > 0, vui lòng nhập lại.");
            } catch (NumberFormatException e) {
                System.out.println("Giá phải là số hợp lệ, vui lòng nhập lại.");
            }
        }

        int stock = 0;
        while (true) {
            System.out.print("Số lượng tồn kho (hiện tại: " + oldItem.getStock() + "): ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Số lượng không được để trống, vui lòng nhập lại.");
                continue;
            }
            try {
                stock = Integer.parseInt(line);
                if (stock >= 0) {
                    break;
                }
                System.out.println("Số lượng phải là số nguyên >= 0, vui lòng nhập lại.");
            } catch (NumberFormatException e) {
                System.out.println("Số lượng phải là số nguyên hợp lệ, vui lòng nhập lại.");
            }
        }

        menuDAO.update(id, name, price, categoryId, stock, true);
        System.out.println("Sửa thành công");
    }

    public void deleteMenu() {
        int id = -1;
        while (true) {
            System.out.print("Nhập ID: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                MenuItem m = menuDAO.find(id);
                if (m != null) {
                    break;
                } else {
                    System.out.println("Không tồn tại, vui lòng nhập lại ID.");
                }
            } else {
                sc.next();
                System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
            }
        }

        System.out.println("Bạn có chắc muốn xóa?");
        System.out.println("1. Có | 0. Không");

        int confirm = -1;
        while (true) {
            if (sc.hasNextInt()) {
                confirm = sc.nextInt();
                if (confirm == 1 || confirm == 0) {
                    break;
                }
            } else {
                sc.next();
            }
            System.out.println("Vui lòng nhập 1 để xác nhận hoặc 0 để hủy.");
        }

        if (confirm == 1) {
            menuDAO.delete(id);
            System.out.println("Đã xóa");
        }
    }

    public void searchMenu() {
        sc.nextLine();
        System.out.print("Nhập tên: ");
        String key = sc.nextLine();

        List<MenuItem> list = menuDAO.search(key);

        if (list.isEmpty()) {
            System.out.println("Không tìm thấy");
            return;
        }

        printMenuTable(list);
    }

    public void showMenu() {
        List<MenuItem> list = menuDAO.getAll();

        if (list.isEmpty()) {
            System.out.println("Không có dữ liệu");
            return;
        }

        printMenuTable(list);
    }

    public void showMenuByCategory() {
        List<Category> categories = categoryDAO.getAll();
        if (categories.isEmpty()) {
            System.out.println("Không có danh mục nào");
            return;
        }

        System.out.println("\nChọn danh mục:");
        for (Category cat : categories) {
            System.out.println("| " + cat.getId() + " | " + cat.getName());
        }
        System.out.print("Lựa chọn danh mục: ");

        int categoryId = -1;
        if (sc.hasNextInt()) {
            categoryId = sc.nextInt();
            Category cat = categoryDAO.find(categoryId);
            if (cat == null) {
                System.out.println("Danh mục không tồn tại");
                return;
            }
        } else {
            sc.next();
            return;
        }

        List<MenuItem> filteredList = menuDAO.getByCategory(categoryId);

        if (filteredList.isEmpty()) {
            System.out.println("Không có món trong danh mục này");
            return;
        }

        String categoryName = "";
        for (Category cat : categories) {
            if (cat.getId() == categoryId) {
                categoryName = cat.getName();
                break;
            }
        }

        System.out.println("\n========== DANH SÁCH " + categoryName.toUpperCase() + " ==========");
        printMenuTable(filteredList);
    }

    private void printMenuTable(List<MenuItem> list) {

        System.out.println("╔══════╦════════════════════╦════════════╦════════════════╦════════╗");
        System.out.println("║ ID   ║ TÊN MÓN            ║ GIÁ        ║ DANH MỤC       ║ SL     ║");
        System.out.println("╠══════╬════════════════════╬════════════╬════════════════╬════════╣");

        for (MenuItem m : list) {
            Category cat = categoryDAO.find(m.getCategoryId());
            String categoryName = cat != null ? cat.getName() : "N/A";
            System.out.printf("║ %-4d ║ %-18s ║ %-10.2f ║ %-14s ║ %-6d ║\n",
                    m.getId(),
                    m.getName(),
                    m.getPrice(),
                    categoryName,
                    m.getStock());
        }

        System.out.println("╚══════╩════════════════════╩════════════╩════════════════╩════════╝");
    }

    public void tableManager() {
        while (true) {
            System.out.println("╔══════════════════════════════╗");
            System.out.println("║        QUẢN LÝ BÀN           ║");
            System.out.println("╠══════════════════════════════╣");
            System.out.println("║ 1. Thêm bàn                  ║");
            System.out.println("║ 2. Sửa bàn                   ║");
            System.out.println("║ 3. Xóa bàn                   ║");
            System.out.println("║ 4. Hiển thị                  ║");
            System.out.println("║ 0. Thoát                     ║");
            System.out.println("╚══════════════════════════════╝");

            int c = sc.nextInt();

            switch (c) {

                case 1:
                    addTable();
                    break;

                case 2:
                    updateTable();
                    break;

                case 3:
                    deleteTable();
                    break;

                case 4:
                    showTable();
                    break;

                default:
                    return;
            }
        }
    }

    public void addTable() {
        int number = 0;
        while (true) {
            System.out.print("Số bàn: ");
            if (sc.hasNextInt()) {
                number = sc.nextInt();
                if (number > 0) {
                    if (tableDAO.findByNumber(number) == null) {
                        break;
                    } else {
                        System.out.println("Số bàn đã tồn tại, vui lòng nhập lại.");
                    }
                }
            } else {
                sc.next();
            }
            System.out.println("Số bàn phải là số nguyên dương, vui lòng nhập lại.");
        }

        int capacity = 0;
        while (true) {
            System.out.print("Sức chứa: ");
            if (sc.hasNextInt()) {
                capacity = sc.nextInt();
                if (capacity > 0) {
                    break;
                }
            } else {
                sc.next();
            }
            System.out.println("Sức chứa phải là số nguyên dương, vui lòng nhập lại.");
        }

        tableDAO.add(number, capacity);
        System.out.println("Thêm bàn thành công");
    }

    public void updateTable() {
        int id = -1;
        TableEntity found = null;
        while (true) {
            System.out.print("Nhập ID: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                List<TableEntity> list = tableDAO.getAll();
                for (TableEntity t : list) {
                    if (t.getId() == id) {
                        found = t;
                        break;
                    }
                }
                if (found != null) {
                    break;
                } else {
                    System.out.println("Không tồn tại, vui lòng nhập lại ID.");
                }
            } else {
                sc.next();
                System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
            }
        }

        int num = 0;
        while (true) {
            System.out.print("Số bàn mới: ");
            if (sc.hasNextInt()) {
                num = sc.nextInt();
                if (num > 0) {
                    TableEntity existing = tableDAO.findByNumber(num);
                    if (existing == null || existing.getId() == id) {
                        break;
                    } else {
                        System.out.println("Số bàn đã tồn tại, vui lòng nhập lại.");
                    }
                }
            } else {
                sc.next();
            }
            System.out.println("Số bàn phải là số nguyên dương, vui lòng nhập lại.");
        }

        int cap = 0;
        while (true) {
            System.out.print("Sức chứa: ");
            if (sc.hasNextInt()) {
                cap = sc.nextInt();
                if (cap > 0) {
                    break;
                }
            } else {
                sc.next();
            }
            System.out.println("Sức chứa phải là số nguyên dương, vui lòng nhập lại.");
        }

        tableDAO.update(id, num, cap);
        System.out.println("Đã sửa");
    }

    public void deleteTable() {
        int id = -1;
        while (true) {
            System.out.print("Nhập ID: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                break;
            } else {
                sc.next();
                System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
            }
        }

        System.out.println("1. Xác nhận | 0. Hủy");
        int confirm = -1;
        while (true) {
            if (sc.hasNextInt()) {
                confirm = sc.nextInt();
                if (confirm == 1 || confirm == 0) {
                    break;
                }
            } else {
                sc.next();
            }
            System.out.println("Vui lòng nhập 1 để xác nhận hoặc 0 để hủy.");
        }

        if (confirm == 1) {
            tableDAO.delete(id);
            System.out.println("Đã xóa");
        }
    }

    public void showTable() {
        List<TableEntity> list = tableDAO.getAll();

        System.out.println("╔══════╦══════════╦════════════╦══════════════╗");
        System.out.println("║ ID   ║ SỐ BÀN   ║ SỨC CHỨA   ║ TRẠNG THÁI   ║");
        System.out.println("╠══════╬══════════╬════════════╬══════════════╣");

        for (TableEntity t : list) {
            System.out.printf("║ %-4d ║ %-8d ║ %-10d ║ %-12s ║\n",
                    t.getId(),
                    t.getNumber(),
                    t.getCapacity(),
                    t.getStatus());
        }

        System.out.println("╚══════╩══════════╩════════════╩══════════════╝");
    }

    public void banUser(){
        int id = -1;
        User target = null;
        while (true) {
            System.out.print("Nhập ID user: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                List<User> users = userDAO.getAllUsers();
                int managerCount = 0;
                for(User u : users){
                    if(u.getRoleId() == 1 && u.getStatus().equals("ACTIVE")) managerCount++;
                    if(u.getId() == id) target = u;
                }
                if(target != null){
                    if(target.getRoleId() == 1 && managerCount <= 1){
                        System.out.println("Không thể khóa quản lý cuối cùng, vui lòng nhập ID khác.");
                        continue;
                    }
                    break;
                } else {
                    System.out.println("User không tồn tại, vui lòng nhập lại ID.");
                }
            } else {
                sc.next();
                System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
            }
        }

        userDAO.ban(id);
        System.out.println("Đã khóa user");
    }

    public void showUsers(){
        List<User> list = userDAO.getAllUsers();
        System.out.println("\n");
        System.out.println("╔══════╦════════════════════╦════════════╦══════════════╗");
        System.out.println("║ ID   ║ USERNAME           ║ ROLE       ║ STATUS       ║");
        System.out.println("╠══════╬════════════════════╬════════════╬══════════════╣");

        for(User u : list){
            String role = "";
            switch(u.getRoleId()){
                case 1: role = "MANAGER"; break;
                case 2: role = "CHEF"; break;
                case 3: role = "CUSTOMER"; break;
            }
            System.out.printf("║ %-4d ║ %-18s ║ %-10s ║ %-12s ║\n",
                    u.getId(), u.getUsername(), role, u.getStatus());
        }

        System.out.println("╚══════╩════════════════════╩════════════╩══════════════╝");
    }

    public void createChef(){
//        sc.nextLine();
        String username = "";
        while (true) {
            System.out.print("Username: ");
            username = sc.nextLine();
            if (!username.trim().isEmpty()) {
                if (!userDAO.checkUsername(username)) {
                    break;
                } else {
                    System.out.println("Username đã tồn tại, vui lòng nhập lại.");
                }
            } else {
                System.out.println("Username không hợp lệ, vui lòng nhập lại.");
            }
        }

        String password = "";
        while (true) {
            System.out.print("Password: ");
            password = sc.nextLine();
            if (!password.trim().isEmpty()) {
                break;
            }
            System.out.println("Password không hợp lệ, vui lòng nhập lại.");
        }

        String fullName = "";
        while (true) {
            System.out.print("Full name: ");
            fullName = sc.nextLine();
            if (!fullName.trim().isEmpty()) {
                break;
            }
            System.out.println("Full name không hợp lệ, vui lòng nhập lại.");
        }

        String email = "";
        while (true) {
            System.out.print("Email: ");
            email = sc.nextLine();
            if (!email.trim().isEmpty() && email.contains("@")) {
                if (!userDAO.checkEmail(email)) {
                    break;
                } else {
                    System.out.println("Email đã tồn tại, vui lòng nhập lại.");
                }
            } else {
                System.out.println("Email không hợp lệ, vui lòng nhập lại.");
            }
        }

        String hashed = PasswordUtil.hashPassword(password);
        userDAO.insertChef(username, hashed, fullName, email);
        System.out.println("Tạo tài khoản đầu bếp thành công");
    }
}