package dao;

import java.sql.*;
import java.util.*;
import model.Category;
import utils.DBConnection;

public class CategoryDAO {

    public List<Category> getAll() {
        List<Category> list = new ArrayList<>();
        try (Connection c = DBConnection.openConnection()) {
            ResultSet rs = c.createStatement().executeQuery("select * from categories order by id asc");
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Category find(int id) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement("select * from categories where id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Category(
                        rs.getInt("id"),
                        rs.getString("name")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void add(String name) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement("insert into categories(name) values(?)");
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update(int id, String name) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement("update categories set name=? where id=?");
            ps.setString(1, name);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.openConnection()) {
            PreparedStatement ps = c.prepareStatement("delete from categories where id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
