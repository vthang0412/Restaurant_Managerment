package dao;

import utils.DBConnection;

import java.sql.*;

public class PaymentDAO {

    public double total(int orderId){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("select sum(quantity*price_at_order) from order_items where order_id=?");
            ps.setInt(1,orderId);
            ResultSet rs=ps.executeQuery();
            if(rs.next()) return rs.getDouble(1);
        }catch(Exception e){}
        return 0;
    }

    public void pay(int orderId,int tableId){
        try(Connection c= DBConnection.openConnection()){
            double total=total(orderId);
            PreparedStatement ps=c.prepareStatement("insert into payments(order_id,total_amount,paid_at,status) values(?,?,now(),'PAID')");
            ps.setInt(1,orderId);
            ps.setDouble(2,total);
            ps.executeUpdate();

            c.prepareStatement("update orders set status='CLOSED' where id="+orderId).executeUpdate();
            c.prepareStatement("update tables set status='EMPTY' where id="+tableId).executeUpdate();
        }catch(Exception e){}
    }
}
