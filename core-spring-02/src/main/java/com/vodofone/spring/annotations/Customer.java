package com.vodofone.spring.annotations;

import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

public class Customer {
    private  String name;


    @PostConstruct
    public void init(){
        System.out.println("Init");
    }

    @PreDestroy
    public void destory(){
        System.out.println("Destory");
    }

    @Autowired
    private Address address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }


}
