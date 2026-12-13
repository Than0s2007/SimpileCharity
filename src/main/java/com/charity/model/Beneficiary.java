package com.charity.model;

import java.util.List;
import java.util.ArrayList;

public class Beneficiary extends Person {

    // Attributes
    private String casteType;
    private String city;
    private String street;
    private String report;
    private List<String> phones;


    // Empty Constructor
    public Beneficiary() {
        this.phones = new ArrayList<>();
    }


    // Parameterized Constructor
    public Beneficiary(int id, String name, String casteType,
                       String city, String street, String report,
                       List<String> phones) {

        super(id, name);

        this.casteType = casteType;
        this.city = city;
        this.street = street;
        this.report = report;
        this.phones = phones;
    }


    // Getters and Setters

    public String getCasteType() {
        return casteType;
    }

    public void setCasteType(String casteType) {
        this.casteType = casteType;
    }


    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }


    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }


    public String getReport() {
        return report;
    }

    public void setReport(String report) {
        this.report = report;
    }


    public List<String> getPhones() {
        return phones;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }


    // toString Method
    @Override
    public String toString() {
        return "Beneficiary{" +
            "id=" + getId() +
            ", name='" + getName() + '\'' +
            ", casteType='" + casteType + '\'' +
            ", city='" + city + '\'' +
            ", street='" + street + '\'' +
            ", report='" + report + '\'' +
            ", phones=" + phones +
            '}';
    }

}