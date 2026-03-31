package model;

public class TableEntity {
    int id;
    int number;
    int capacity;
    String status;

    public TableEntity(int id,int number,int capacity,String status){
        this.id=id;
        this.number=number;
        this.capacity=capacity;
        this.status=status;
    }

    public int getId(){return id;}
    public int getNumber(){return number;}
    public int getCapacity(){return capacity;}
    public String getStatus(){return status;}
}