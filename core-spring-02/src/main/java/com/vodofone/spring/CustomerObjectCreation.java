package com.vodofone.spring;

public class CustomerObjectCreation {
    public static void main(String[] args) {
        //suppliing values through setters
        Customer customer1 = new Customer();
        customer1.setID(1);
        customer1.setName("Murugan");
        System.out.println(customer1.getID() + customer1.getName());

        //suppling values through constructors
        Customer customer2 = new Customer(1,"Subramanian");
        System.out.println(customer2.getID() + customer2.getName());
    }
}
