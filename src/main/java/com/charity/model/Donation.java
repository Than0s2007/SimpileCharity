package com.charity.model;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Donation {

public enum DonationType {
    FINANCIAL,
    IN_KIND
}
private int id;
private DonationType type;
private BigDecimal amount;
private String description;
private String paymentMethod;
private LocalDate date;
private int donorId;
private Integer volunteerId; 
private String donorName;
private String volunteerName;

public Donation(){}

public Donation(int id ,DonationType type,BigDecimal amount,String description, 
    String paymentMethod, LocalDate date, int donorId,
    Integer volunteerId, String donorName,String volunteerName)
{
    this.id=id;
    this.type=type;
    this.amount=amount;
    this.description=description;
    this.paymentMethod=paymentMethod;
    this.date=date;
    this.donorId=donorId;
    this.volunteerId=volunteerId;
    this.donorName=donorName;
    this.volunteerName=volunteerName;
}
public  void setid(int id){this.id=id;}
public int getid (){return id;}

public  void settype(DonationType type){this.type=type;}
public DonationType gettype (){return type;}

public  void setamount(BigDecimal amount){this.amount=amount;}
public BigDecimal getamount (){return amount;}

public  void setdescription(String description){this.description=description;}
public String getdescription (){return description;}

public  void setpaymentMethod(String paymentMethod){this.paymentMethod=paymentMethod;}
public String getpaymentMethod(){return paymentMethod;}

public void setdate( LocalDate date){this.date=date;}
public LocalDate getdate(){return date;}

public void setdonorId(int donorId){this.donorId=donorId;}
public int getdonorId(){return donorId;}

public void setvolunteerId(Integer volunteerId){this.volunteerId=volunteerId;}
public Integer getvolunteerID(){return volunteerId;}

public void setdonorName(String donorName){this.donorName=donorName;}
public String getdonorName(){return donorName;}

public void setvolunteerName(String volunteerName){this.volunteerName=volunteerName;}
public String getvolunteerName(){return volunteerName;}

@Override
public String toString() {
    return "Donation{" +
            "id=" + id +
           ", type=" + type +
            ", amount=" + amount +
            ", description='" + description + '\'' +
            ", paymentMethod='" + paymentMethod + '\'' +
            ", date=" + date +
            ", donorId=" + donorId +
            ", volunteerId=" + volunteerId +
            ", donorName='" + donorName + '\'' +
            ", volunteerName='" + volunteerName + '\'' +
            '}';
    }

//Validations

private void validateType() {
    if (type == null) {
        throw new IllegalArgumentException(
            "Donation type cannot be null"
        );
    }
}
private void validateAmount() {

    if (amount == null) {
        if (type == DonationType.FINANCIAL) {
            throw new IllegalArgumentException(
                "Financial donation amount is required"
            );
        }
        return;
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
            "Donation amount must be greater than zero"
        );
    }
}
public void validate() {

    validateType();
    validateAmount();

    if (date == null) {
        throw new IllegalArgumentException(
            "Donation date is required"
        );
    }

    if (donorId <= 0) {
        throw new IllegalArgumentException(
            "Invalid donor ID"
        );
    }

    if (volunteerId != null && volunteerId <= 0) {
        throw new IllegalArgumentException(
            "Invalid volunteer ID"
        );
    }
}

}