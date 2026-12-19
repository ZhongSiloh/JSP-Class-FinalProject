package com.bean;

public class User {
    private String id;
    private String name;
    private String nicename;
    private String password;

    public User() {
    }

    public User(String id, String name, String nicename, String password) {
        this.id = id;
        this.name = name;
        this.nicename = nicename;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNicename() {
        return nicename;
    }

    public void setNicename(String nicename) {
        this.nicename = nicename;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
