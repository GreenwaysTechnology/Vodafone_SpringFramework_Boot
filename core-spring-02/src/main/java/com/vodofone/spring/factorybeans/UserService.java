package com.vodofone.spring.factorybeans;

public class UserService {
    private UserService() {
    }
    public String getUserInfo() {
        return "User info";
    }
    public static UserService getInstance() {
        return new UserService();
    }
}
