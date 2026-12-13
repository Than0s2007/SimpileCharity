package com.charity.model;

public class Volunteer extends Person {
public enum Gender{
    MALE,
    FEMALE

};
    private Gender gender;
    private String phone;
    private String role;

    public Volunteer() {
    }

    public Volunteer(int id, String name,Gender gender,
                     String phone, String role) {

        super(id, name);
        this.gender = gender;
        this.phone = phone;
        this.role = role;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
public String toString() {
    return "Volunteer{" +
            "id=" + getId() +
            ", name='" + getName() + '\'' +
            ", gender=" + gender +
            ", role='" + role + '\'' +
            '}';
}
}