package com.vodafone.controllers;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//http://localhost:8080/api
@RestController
@RequestMapping("/api")
public class HelloWorldController {

    //GET http://localhost:8080/api/hello
    @GetMapping("/hello")
    public String hello() {
        return "Hello World";
    }

    //POST http://localhost:8080/api/hello
    @PostMapping("/hello")
    public String createHello() {
        return "Hello World - POST";
    }

    //PUT http://localhost:8080/api/hello
    @PutMapping("/hello")
    public String updateHello() {
        return "Hello World - PUT";
    }

    //DELETE http://localhost:8080/api/hello
    @DeleteMapping("/hello")
    public String deleteHello() {
        return "Hello World - DELETE";
    }

}
