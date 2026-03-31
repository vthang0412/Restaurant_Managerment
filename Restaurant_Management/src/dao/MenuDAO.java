package dao;

import java.sql.*;
import java.util.*;
import model.MenuItem;
import utils.DBConnection;

public class MenuDAO {

    public void add(String name, double price, int categoryId, int stock, boolean isAvailable) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "insert into menu_items(name,price,category_id,stock,is_available) values(?,?,?,?,?)");
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, categoryId);
            ps.setInt(4, stock);
            ps.setBoolean(5, isAvailable);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public MenuItem find(int id) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "select * from menu_items where id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("category_id"),
                        rs.getInt("stock"),
                        rs.getBoolean("is_available")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void update(int id, String name, double price, int categoryId, int stock, boolean isAvailable) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "update menu_items set name=?,price=?,category_id=?,stock=?,is_available=? where id=?");
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, categoryId);
            ps.setInt(4, stock);
            ps.setBoolean(5, isAvailable);
            ps.setInt(6, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "delete from menu_items where id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<MenuItem> search(String key) {
        List<MenuItem> list = new ArrayList<>();
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "select * from menu_items where name like ?");
            ps.setString(1, "%" + key + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("category_id"),
                        rs.getInt("stock"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<MenuItem> getAll() {
        List<MenuItem> list = new ArrayList<>();
        try (Connection c = DBConnection.openConnection()) {
            ResultSet rs = c.createStatement().executeQuery("select * from menu_items");
            while (rs.next()) {
                list.add(new MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("category_id"),
                        rs.getInt("stock"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public MenuItem findByName(String name) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "select * from menu_items where name=?");
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("category_id"),
                        rs.getInt("stock"),
                        rs.getBoolean("is_available")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateStock(int id, int quantity) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "update menu_items set stock = stock + ? where id=?");
            ps.setInt(1, quantity);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<MenuItem> getByCategory(int categoryId) {
        List<MenuItem> list = new ArrayList<>();
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement("select * from menu_items where category_id=?");
            ps.setInt(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("category_id"),
                        rs.getInt("stock"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
