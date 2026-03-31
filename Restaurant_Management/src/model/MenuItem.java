package model;

public class MenuItem {
    private int id;
    private String name;
    private double price;
    private int categoryId;
    private int stock;
    private boolean isAvailable;

    public MenuItem(int id, String name, double price, int categoryId, int stock, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.categoryId = categoryId;
        this.stock = stock;
        this.isAvailable = isAvailable;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public int getStock() {
        return stock;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}