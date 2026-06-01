package com.fusionfeast.model;

import java.sql.Timestamp;

public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String city;
    private int loyaltyPts;
    private Timestamp registeredAt;

    public Customer() {}

    public Customer(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.phone     = phone;
    }

    public int getCustomerId()         { return customerId; }
    public void setCustomerId(int v)   { this.customerId = v; }

    public String getFirstName()       { return firstName; }
    public void setFirstName(String v) { this.firstName = v; }

    public String getLastName()        { return lastName; }
    public void setLastName(String v)  { this.lastName = v; }

    public String getFullName()        { return firstName + " " + lastName; }

    public String getEmail()           { return email; }
    public void setEmail(String v)     { this.email = v; }

    public String getPhone()           { return phone; }
    public void setPhone(String v)     { this.phone = v; }

    public String getCity()            { return city; }
    public void setCity(String v)      { this.city = v; }

    public int getLoyaltyPts()         { return loyaltyPts; }
    public void setLoyaltyPts(int v)   { this.loyaltyPts = v; }

    public Timestamp getRegisteredAt()        { return registeredAt; }
    public void setRegisteredAt(Timestamp v)  { this.registeredAt = v; }
}
