package com.vodofone.spring;

public class Customer {
    private int ID;
    private String name;

    public Customer() {
    }

    public Customer(int ID, String name) {
        this.ID = ID;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }
}
