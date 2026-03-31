package dao;

import java.sql.*;
import utils.DBConnection;

public class OrderDAO {

    public int create(int userId,int tableId){
        try(Connection c= DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("insert into orders(user_id,table_id) values(?,?)",Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1,userId);
            ps.setInt(2,tableId);
            ps.executeUpdate();
            ResultSet rs=ps.getGeneratedKeys();
            if(rs.next()) return rs.getInt(1);
        }catch(Exception e){}
        return -1;
    }

    public void close(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("update orders set status='CLOSED' where id=?");
            ps.setInt(1,id);
            ps.executeUpdate();
        }catch(Exception e){}
    }
    public int getLatestOrder(int userId){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select id from orders where user_id=? order by id desc limit 1");

            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery();

            if(rs.next()) return rs.getInt("id");

        }catch(Exception e){e.printStackTrace();}
        return -1;
    }

    public java.util.List<Integer> getOrdersByUser(int userId){
        java.util.List<Integer> list=new java.util.ArrayList<>();
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select id from orders where user_id=? order by id asc");
            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery();
            while(rs.next()){
                list.add(rs.getInt("id"));
            }
        }catch(Exception e){e.printStackTrace();}
        return list;
    }

    public java.util.List<Integer> getOpenOrdersByUser(int userId){
        java.util.List<Integer> list=new java.util.ArrayList<>();
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select id from orders where user_id=? and status!='CLOSED' order by id asc");
            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery();
            while(rs.next()){
                list.add(rs.getInt("id"));
            }
        }catch(Exception e){e.printStackTrace();}
        return list;
    }

    public int getTableId(int orderId){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("select table_id from orders where id=?");
            ps.setInt(1,orderId);
            ResultSet rs=ps.executeQuery();
            if(rs.next()) return rs.getInt("table_id");
        }catch(Exception e){e.printStackTrace();}
        return -1;
    }

    public String getStatus(int orderId){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("select status from orders where id=?");
            ps.setInt(1,orderId);
            ResultSet rs=ps.executeQuery();
            if(rs.next()) return rs.getString("status");
        }catch(Exception e){e.printStackTrace();}
        return null;
    }
}

