package dao;

import java.sql.*;
import java.util.*;
import model.TableEntity;
import utils.DBConnection;

public class TableDAO {

    public void add(int number,int capacity){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "insert into tables(table_number,capacity) values(?,?)");
            ps.setInt(1,number);
            ps.setInt(2,capacity);
            ps.executeUpdate();
        }catch(Exception e){e.printStackTrace();}
    }

    public List<TableEntity> getAll(){
        List<TableEntity> list=new ArrayList<>();
        try(Connection c=DBConnection.openConnection()){
            ResultSet rs=c.createStatement().executeQuery("select * from tables");
            while(rs.next()){
                list.add(new TableEntity(
                        rs.getInt("id"),
                        rs.getInt("table_number"),
                        rs.getInt("capacity"),
                        rs.getString("status")
                ));
            }
        }catch(Exception e){e.printStackTrace();}
        return list;
    }

    public TableEntity find(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select * from tables where id=?");
            ps.setInt(1,id);
            ResultSet rs=ps.executeQuery();

            if(rs.next()){
                return new TableEntity(
                        rs.getInt("id"),
                        rs.getInt("table_number"),
                        rs.getInt("capacity"),
                        rs.getString("status")
                );
            }
        }catch(Exception e){e.printStackTrace();}
        return null;
    }

    public void update(int id,int number,int capacity){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "update tables set table_number=?,capacity=? where id=?");
            ps.setInt(1,number);
            ps.setInt(2,capacity);
            ps.setInt(3,id);
            ps.executeUpdate();
        }catch(Exception e){e.printStackTrace();}
    }

    public void delete(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "delete from tables where id=?");
            ps.setInt(1,id);
            ps.executeUpdate();
        }catch(Exception e){e.printStackTrace();}
    }

    public boolean exists(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("select id from tables where id=?");
            ps.setInt(1,id);
            return ps.executeQuery().next();
        }catch(Exception e){return false;}
    }

    public boolean isEmpty(int id){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("select status from tables where id=?");
            ps.setInt(1,id);
            ResultSet rs=ps.executeQuery();
            if(rs.next()) return rs.getString("status").equals("EMPTY");
        }catch(Exception e){}
        return false;
    }

    public void setStatus(int id, String status){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement("update tables set status=? where id=?");
            ps.setString(1,status);
            ps.setInt(2,id);
            ps.executeUpdate();
        }catch(Exception e){e.printStackTrace();}
    }

    public TableEntity findByNumber(int number){
        try(Connection c=DBConnection.openConnection()){
            PreparedStatement ps=c.prepareStatement(
                    "select * from tables where table_number=?");
            ps.setInt(1,number);
            ResultSet rs=ps.executeQuery();

            if(rs.next()){
                return new TableEntity(
                        rs.getInt("id"),
                        rs.getInt("table_number"),
                        rs.getInt("capacity"),
                        rs.getString("status")
                );
            }
        }catch(Exception e){e.printStackTrace();}
        return null;
    }
}