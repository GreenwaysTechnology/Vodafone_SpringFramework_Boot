package com.vodafone.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//http://localhost:8080/api
@RestController
@RequestMapping("/api")
@Tag(name = "Hello World", description = "Sample endpoints that return a greeting")
public class HelloWorldController {

    //GET http://localhost:8080/api/hello
    @GetMapping("/hello")
    @Operation(summary = "Say hello (GET)")
    public String hello() {
        return "Hello World";
    }

    //POST http://localhost:8080/api/hello
    @PostMapping("/hello")
    @Operation(summary = "Say hello (POST)")
    public String createHello() {
        return "Hello World - POST";
    }

    //PUT http://localhost:8080/api/hello
    @PutMapping("/hello")
    @Operation(summary = "Say hello (PUT)")
    public String updateHello() {
        return "Hello World - PUT";
    }

    //DELETE http://localhost:8080/api/hello
    @DeleteMapping("/hello")
    @Operation(summary = "Say hello (DELETE)")
    public String deleteHello() {
        return "Hello World - DELETE";
    }

}
