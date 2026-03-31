package service;

import dao.*;
import java.sql.*;
import java.util.*;
import model.MenuItem;
import model.OrderItem;
import utils.DBConnection;

public class CustomerService {
    OrderDAO orderDAO=new OrderDAO();
    OrderItemDAO itemDAO=new OrderItemDAO();
    MenuDAO menuDAO=new MenuDAO();
    TableDAO tableDAO=new TableDAO();
    PaymentDAO paymentDAO=new PaymentDAO();
//    ReviewDAO reviewDAO=new ReviewDAO();
    Scanner sc=new Scanner(System.in);

    public void showMenu(){
        List<MenuItem> list=menuDAO.getAll();
        System.out.println("\n");
        System.out.println("╔══════╦════════════════════╦════════════╦════════╗");
        System.out.println("║ ID   ║ TÊN MÓN            ║ GIÁ        ║ SL     ║");
        System.out.println("╠══════╬════════════════════╬════════════╬════════╣");

        for(MenuItem m:list){
            System.out.printf("║ %-4d ║ %-18s ║ %-10.2f ║ %-6d ║\n",
                    m.getId(),m.getName(),m.getPrice(),m.getStock());
        }

        System.out.println("╚══════╩════════════════════╩════════════╩════════╝");
    }

    public void showTables(){
        List<model.TableEntity> list = tableDAO.getAll();
        System.out.println("\n");
        System.out.println("╔══════╦══════════╦════════════╦══════════════╗");
        System.out.println("║ ID   ║ SỐ BÀN   ║ SỨC CHỨA   ║ TRẠNG THÁI   ║");
        System.out.println("╠══════╬══════════╬════════════╬══════════════╣");
        for(model.TableEntity t : list){
            System.out.printf("║ %-4d ║ %-8d ║ %-10d ║ %-12s ║\n",
                    t.getId(), t.getNumber(), t.getCapacity(), t.getStatus());
        }
        System.out.println("╚══════╩══════════╩════════════╩══════════════╝");
    }

    public void order(int userId){
        java.util.List<Integer> openOrders = orderDAO.getOpenOrdersByUser(userId);
        int orderId = -1;
        int tableId = -1;

        if(!openOrders.isEmpty()){
            System.out.println("Bạn có đơn đang mở:");
            for(int id : openOrders){
                int table = orderDAO.getTableId(id);
                String status = orderDAO.getStatus(id);
                System.out.println("Đơn #"+id+" (Bàn #"+table+") - " + status);
            }

            System.out.println("1. Thêm món vào đơn đang mở | 2. Tạo đơn mới");
            int choice;
            while(true){
                System.out.print("Lựa chọn: ");
                if(sc.hasNextInt()){
                    choice = sc.nextInt();
                    sc.nextLine();
                    if(choice==1 || choice==2) break;
                } else {
                    sc.nextLine();
                }
                System.out.println("Hãy chọn 1 hoặc 2.");
            }

            if(choice==1){
                while(true){
                    System.out.print("Nhập ID đơn đang mở: ");
                    if(sc.hasNextInt()){
                        orderId = sc.nextInt();
                        sc.nextLine();
                        if(openOrders.contains(orderId)){
                            tableId = orderDAO.getTableId(orderId);
                            break;
                        }
                        System.out.println("Đơn không hợp lệ, vui lòng nhập lại.");
                    } else {
                        sc.nextLine();
                        System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
                    }
                }
            }
        }

        if(orderId==-1){
            System.out.println("Danh sách bàn hiện tại:");
            showTables();

            while (true) {
                System.out.print("Nhập ID bàn: ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("ID bàn không được để trống, vui lòng nhập lại.");
                    continue;
                }
                try {
                    tableId = Integer.parseInt(line);
                    if (tableId <= 0) {
                        System.out.println("ID bàn phải là số nguyên dương");
                        continue;
                    }
                    if (!tableDAO.exists(tableId)) {
                        System.out.println("Bàn không tồn tại");
                        continue;
                    }
                    if (!tableDAO.isEmpty(tableId)) {
                        System.out.println("Bàn đã có người, vui lòng chọn bàn khác.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("ID bàn phải là số nguyên, vui lòng nhập lại.");
                }
            }

            orderId=orderDAO.create(userId,tableId);

            if(orderId==-1){
                System.out.println("Tạo đơn thất bại");
                return;
            }

            tableDAO.setStatus(tableId, "OCCUPIED");

            System.out.println("Mã đơn: "+orderId);
        }

        while(true){
            showMenu();

            int menuId;
            while (true) {
                System.out.print("Nhập ID món: ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("ID món không được để trống, vui lòng nhập lại.");
                    continue;
                }
                try {
                    menuId = Integer.parseInt(line);
                    if (menuId <= 0) {
                        System.out.println("ID món phải là số nguyên dương");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("ID món phải là số nguyên, vui lòng nhập lại.");
                }
            }

            MenuItem m = menuDAO.find(menuId);
            if(m == null){
                System.out.println("Món không tồn tại");
                continue;
            }

            int qty;
            while (true){
                System.out.print("Số lượng: ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("Số lượng không được để trống, vui lòng nhập lại.");
                    continue;
                }
                try {
                    qty = Integer.parseInt(line);
                    if (qty <= 0) {
                        System.out.println("Số lượng phải lớn hơn 0");
                        continue;
                    }
                    if(qty > m.getStock()){
                        System.out.println("Vượt quá tồn kho ("+m.getStock()+")");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Số lượng phải là số nguyên, vui lòng nhập lại.");
                }
            }

            itemDAO.add(orderId,menuId,qty);

            int next;
            while (true) {
                System.out.print("1. Tiếp tục | 0. Dừng: ");
                if (sc.hasNextInt()) {
                    next = sc.nextInt();
                    sc.nextLine();
                    if (next == 0 || next == 1) break;
                } else {
                    sc.nextLine();
                }
                System.out.println("Vui lòng nhập 1 hoặc 0.");
            }
            if(next == 0) break;
        }

        System.out.println("Đặt món thành công");
    }

    public void viewByUser(int userId){
        java.util.List<Integer> orders = orderDAO.getOrdersByUser(userId);

        if(orders.isEmpty()){
            System.out.println("Chưa có đơn nào");
            return;
        }

        for(int orderId : orders){
            String status = orderDAO.getStatus(orderId);
            int tableId = orderDAO.getTableId(orderId);
            System.out.println("\n--- Đơn #"+orderId+" | Bàn #"+tableId+" | Trạng thái: "+(status==null?"UNKNOWN":status)+" ---");
            view(orderId);
        }
    }

    public void viewOpenOrders(int userId){
        java.util.List<Integer> orders = orderDAO.getOpenOrdersByUser(userId);

        if(orders.isEmpty()){
            System.out.println("Không có đơn mở");
            return;
        }

        for(int orderId : orders){
            String status = orderDAO.getStatus(orderId);
            int tableId = orderDAO.getTableId(orderId);
            System.out.println("\n--- Đơn #"+orderId+" | Bàn #"+tableId+" | Trạng thái: "+(status==null?"UNKNOWN":status)+" ---");
            view(orderId);
        }
    }

    public void view(int orderId){
        List<OrderItem> list=itemDAO.getByOrder(orderId);

        if(list.isEmpty()){
            System.out.println("Không có món nào");
            return;
        }

        System.out.println("\n");
        System.out.println("╔══════╦════════════════════╦════════╦════════════╗");
        System.out.println("║ ID   ║ TÊN MÓN            ║ SL     ║ TRẠNG THÁI ║");
        System.out.println("╠══════╬════════════════════╬════════╬════════════╣");

        for(OrderItem o:list){
            System.out.printf("║ %-4d ║ %-18s ║ %-6d ║ %-10s ║\n",
                    o.getId(),o.getName(),o.getQuantity(),o.getStatus());
        }

        System.out.println("╚══════╩════════════════════╩════════╩════════════╝");
    }

    public void cancel(){
        int id;
        while (true) {
            System.out.print("Nhập ID món muốn hủy: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                sc.nextLine();
                if (id <= 0) {
                    System.out.println("ID phải là số nguyên dương");
                    continue;
                }
                break;
            } else {
                sc.nextLine();
                System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
            }
        }

        OrderItem o=itemDAO.find(id);

        if(o==null){
            System.out.println("Không tồn tại");
            return;
        }

        if(!o.getStatus().equals("PENDING")){
            System.out.println("Chỉ hủy được khi trạng thái là PENDING");
            return;
        }

        int menuId = -1;
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("select menu_item_id from order_items where id=?");
            ps.setInt(1,id);
            ResultSet rs=ps.executeQuery();
            if(rs.next()){
                menuId = rs.getInt("menu_item_id");
            }
        }catch(Exception e){
            System.out.println("Lỗi khi lấy menuId");
            return;
        }

        if(menuId != -1){
            menuDAO.updateStock(menuId, o.getQuantity());
        }

        itemDAO.delete(id);

        System.out.println("Đã hủy món");
    }

    public void pay(int userId){
        java.util.List<Integer> openOrders = orderDAO.getOpenOrdersByUser(userId);

        if(openOrders.isEmpty()){
            System.out.println("Chưa có đơn mở nào để thanh toán");
            return;
        }

        int orderId;
        if(openOrders.size()==1){
            orderId=openOrders.get(0);
        } else {
            System.out.println("Danh sách đơn mở:");
            for(int id : openOrders){
                int tableId = orderDAO.getTableId(id);
                String status = orderDAO.getStatus(id);
                System.out.println("Đơn #"+id+" | Bàn #"+tableId+" | Trạng thái: "+status);
            }
            while(true){
                System.out.print("Nhập ID đơn muốn thanh toán: ");
                if(sc.hasNextInt()){
                    orderId=sc.nextInt();
                    sc.nextLine();
                    if(openOrders.contains(orderId)) break;
                    System.out.println("ID đơn không hợp lệ hoặc đã đóng, vui lòng nhập lại.");
                } else {
                    sc.nextLine();
                    System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
                }
            }
        }

        List<OrderItem> list=itemDAO.getByOrder(orderId);

        if(list.isEmpty()){
            System.out.println("Không có món nào");
            return;
        }

        boolean allServed = true;
        for(OrderItem o : list){
            if(!"SERVED".equals(o.getStatus())){
                allServed = false;
                break;
            }
        }

        if(!allServed){
            System.out.println("Chưa phục vụ xong tất cả món");
            return;
        }

        double total = paymentDAO.total(orderId);
        System.out.println("Tổng tiền: " + total);

        int confirm;
        while (true) {
            System.out.print("Xác nhận thanh toán? (1.Có 0.Không): ");
            if (sc.hasNextInt()) {
                confirm = sc.nextInt();
                sc.nextLine();
                if (confirm == 0 || confirm == 1) break;
            } else {
                sc.nextLine();
            }
            System.out.println("Vui lòng nhập 1 hoặc 0.");
        }

        if(confirm == 1){
            try(Connection c=DBConnection.openConnection()){
                PreparedStatement ps=c.prepareStatement("select table_id from orders where id=?");
                ps.setInt(1,orderId);
                ResultSet rs=ps.executeQuery();
                if(rs.next()){
                    int tableId = rs.getInt("table_id");
                    paymentDAO.pay(orderId, tableId);
                    System.out.println("Thanh toán thành công");
                }
            }catch(Exception e){
                System.out.println("Lỗi thanh toán");
            }
        }
    }


}