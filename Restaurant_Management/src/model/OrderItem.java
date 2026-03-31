package model;

public class OrderItem {
    int id;
    public String name;
    public int quantity;
    String status;

    public OrderItem(){}

    public OrderItem(int id,String name,int quantity,String status){
        this.id=id;
        this.name=name;
        this.quantity=quantity;
        this.status=status;
    }
    public void setId(int id){ this.id = id; }
    public void setName(String name){ this.name = name; }
    public void setQuantity(int quantity){ this.quantity = quantity; }
    public void setStatus(String status){ this.status = status; }

    public int getId(){return id;}
    public String getName(){return name;}
    public int getQuantity(){return quantity;}
    public String getStatus(){return status;}
}