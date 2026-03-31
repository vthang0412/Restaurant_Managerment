package dao;

import model.MenuItem;
import model.OrderItem;
import utils.DBConnection;

import java.sql.*;
import java.util.*;

public class OrderItemDAO {

    public void add(int orderId,int menuId,int qty){
        try(Connection c= DBConnection.openConnection()){

            c.setAutoCommit(false);

            PreparedStatement ps=c.prepareStatement(
                    "insert into order_items(order_id,menu_item_id,quantity,price_at_order) " +
                            "select ?,id,?,price from menu_items where id=?");

            ps.setInt(1,orderId);
            ps.setInt(2,qty);
            ps.setInt(3,menuId);
            ps.executeUpdate();

            PreparedStatement ps2 = c.prepareStatement(
                    "update menu_items set stock = stock - ? where id=?");

            ps2.setInt(1, qty);
            ps2.setInt(2, menuId);
            ps2.executeUpdate();

            c.commit();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public java.util.List<OrderItem> getByOrder(int orderId){
        java.util.List<OrderItem> list=new java.util.ArrayList<>();

        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select oi.id,m.name,oi.quantity,oi.status " +
                            "from order_items oi join menu_items m on oi.menu_item_id=m.id " +
                            "where oi.order_id=?");

            ps.setInt(1,orderId);
            ResultSet rs=ps.executeQuery();

            while(rs.next()){
                list.add(new OrderItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getString("status")
                ));
            }

        }catch(Exception e){e.printStackTrace();}

        return list;
    }

    public void update(int id,String st){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("update order_items set status=? where id=?");
            ps.setString(1,st);
            ps.setInt(2,id);
            ps.executeUpdate();
        }catch(Exception e){}
    }

    public OrderItem find(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select oi.id,m.name,oi.quantity,oi.status " +
                            "from order_items oi join menu_items m on oi.menu_item_id=m.id where oi.id=?");
            ps.setInt(1,id);
            ResultSet rs=ps.executeQuery();

            if(rs.next()){
                return new OrderItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getString("status")
                );
            }
        }catch(Exception e){e.printStackTrace();}
        return null;
    }

    public java.util.List<OrderItem> getAllPending(){
        java.util.List<OrderItem> list=new java.util.ArrayList<>();

        try(Connection c=DBConnection.openConnection()){
            ResultSet rs=c.createStatement().executeQuery(
                    "select oi.id,m.name,oi.quantity,oi.status " +
                            "from order_items oi join menu_items m on oi.menu_item_id=m.id " +
                            "where oi.status != 'SERVED'");

            while(rs.next()){
                list.add(new OrderItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getString("status")
                ));
            }

        }catch(Exception e){e.printStackTrace();}
        return list;
    }
    public void delete(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "delete from order_items where id=?");
            ps.setInt(1,id);
            ps.executeUpdate();
        }catch(Exception e){e.printStackTrace();}
    }

    public List<OrderItem> getByStatus(String status){
        List<OrderItem> list = new ArrayList<>();
        String sql = "select oi.id, m.name, oi.quantity, oi.status " +
                "from order_items oi join menu_items m on oi.menu_item_id = m.id " +
                "where oi.status = ?";

        try(Connection conn = DBConnection.openConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                OrderItem o = new OrderItem();
                o.setId(rs.getInt("id"));
                o.setName(rs.getString("name"));
                o.setQuantity(rs.getInt("quantity"));
                o.setStatus(rs.getString("status"));
                list.add(o);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }
}