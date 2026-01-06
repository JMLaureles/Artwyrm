package com.example.finalprojectoop;

public class Session {
    private static Session instance;
    private String username;
    private String email;
    private int id;

    private Session() {} // private constructor

    public static Session getInstance() {
        if (instance == null) instance = new Session();
        return instance;
    }

    public void setUser(String username, String email, int id) {
        this.username = username;
        this.email = email;
        this.id = id;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public int getId() { return id; }

    public void clear(){
        username = null;
        email = null;
    }
}

