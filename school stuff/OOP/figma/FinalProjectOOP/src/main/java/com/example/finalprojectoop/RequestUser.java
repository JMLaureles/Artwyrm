package com.example.finalprojectoop;

public class RequestUser {

    private static RequestUser instance;

    private String username;
    private int userId;

    private RequestUser() {}

    public static RequestUser getInstance() {
        if (instance == null) instance = new RequestUser();
        return instance;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
