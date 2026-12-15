package com.vodofone.spring.autowire;

public class Order {

    private double OrderValue;

    public Order() {
    }

    public Order(double orderValue) {
        OrderValue = orderValue;
    }

    public double getOrderValue() {
        return OrderValue;
    }

    public void setOrderValue(double orderValue) {
        OrderValue = orderValue;
    }

    @Override
    public String toString() {
        return "Order{" +
                "OrderValue=" + OrderValue +
                '}';
    }
}
