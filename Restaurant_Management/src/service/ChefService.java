package service;

import dao.OrderItemDAO;
import java.util.*;
import model.OrderItem;

public class ChefService {
    OrderItemDAO dao = new OrderItemDAO();
    Scanner sc = new Scanner(System.in);

    public void show(){
        List<OrderItem> list = dao.getAllPending();
        System.out.println("\n");
        System.out.println("╔══════╦════════════════════╦════════╦════════════╗");
        System.out.println("║ ID   ║ TÊN MÓN            ║ SL     ║ TRẠNG THÁI ║");
        System.out.println("╠══════╬════════════════════╬════════╬════════════╣");

        for(OrderItem o : list){
            System.out.printf("║ %-4d ║ %-18s ║ %-6d ║ %-10s ║\n",
                    o.getId(), o.getName(), o.getQuantity(), o.getStatus());
        }

        System.out.println("╚══════╩════════════════════╩════════╩════════════╝");
    }

    public void run(){
        while(true){
            List<OrderItem> pending = dao.getAllPending();
            if(pending.isEmpty()){
                System.out.println("Không có món nào đang chờ");
                return;
            }

            show();

            int id;
            while (true) {
                System.out.print("Nhập ID món: ");
                if (sc.hasNextInt()) {
                    id = sc.nextInt();
                    sc.nextLine();
                    if (id > 0) break;
                    System.out.println("ID phải là số nguyên dương");
                } else {
                    sc.nextLine();
                    System.out.println("ID phải là số nguyên, vui lòng nhập lại.");
                }
            }

            OrderItem o = dao.find(id);

            if(o == null){
                System.out.println("Không tồn tại");
                continue;
            }

            int c;
            while (true) {
                System.out.println("1. COOKING | 2. READY | 3. SERVED | 0. Thoát");
                if (sc.hasNextInt()) {
                    c = sc.nextInt();
                    sc.nextLine();
                    if (c >= 0 && c <= 3) break;
                } else {
                    sc.nextLine();
                }
                System.out.println("Vui lòng chọn 0-3.");
            }

            switch(c){
                case 1:
                    if("PENDING".equals(o.getStatus()))
                        dao.update(id,"COOKING");
                    else System.out.println("Sai trạng thái");
                    break;

                case 2:
                    if("COOKING".equals(o.getStatus()))
                        dao.update(id,"READY");
                    else System.out.println("Sai trạng thái");
                    break;

                case 3:
                    if("READY".equals(o.getStatus()))
                        dao.update(id,"SERVED");
                    else System.out.println("Sai trạng thái");
                    break;

                default:
                    return;
            }
        }
    }
}