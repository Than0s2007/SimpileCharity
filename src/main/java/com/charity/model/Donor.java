
package com.charity.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Donor extends Person {

    private String country;
    private String city;
    private final List<String> phones;

    public Donor(int id, String name, String country, String city, List<String> phones) {

        super(id, name);

        setCountry(country);
        setCity(city);

        this.phones = new ArrayList<>();
        if (phones != null) {
            for (String phone : phones) {
                addPhone(phone);
            }
        }
        
    }
    public Donor() {
        super();
        this.phones = new ArrayList<>();
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public List<String> getPhones() {
        return Collections.unmodifiableList(phones);
    }

    public void setCountry(String country) {
        this.country = requireNonBlank(country, "country");
    }

    public void setCity(String city) {
        this.city = requireNonBlank(city, "city");
    }

    public void addPhone(String phone) {
        
        phone = requireNonBlank(phone, "phone");

        if (phones.contains(phone)) {
            throw new IllegalArgumentException("Phone already exists");
        }

        phones.add(phone);
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be null or blank"
            );
        }

        return value;
    }

    @Override
    public String toString() {
        return "Donor{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", country='" + country + '\'' +
                ", city='" + city + '\'' +
                ", phones=" + phones +
                '}';
    }
}
