package com.example.cityguide.model;

// user class, keeps the login info of one account
public class User {
    private String id;
    private String username;
    private String email;
    // plain text, its only a course project
    private String password;

    public User(String id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
