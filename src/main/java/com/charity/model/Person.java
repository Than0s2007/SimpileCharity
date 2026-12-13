package com.charity.model;

public abstract class Person {
    private int id;
    private String name;

    protected Person(int id, String name) {
        this.id = id;
        this.name = name;
    }
    protected Person(){

    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }


    public abstract String toString();
}