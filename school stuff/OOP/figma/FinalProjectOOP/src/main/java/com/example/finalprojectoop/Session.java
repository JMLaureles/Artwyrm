package com.example.finalprojectoop;

public class Session {
    private static Session instance;
    private String username;
    private String email;

    private Session() {} // private constructor

    public static Session getInstance() {
        if (instance == null) instance = new Session();
        return instance;
    }

    public void setUser(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }

    public void clear(){
        username = null;
        email = null;
    }
}

