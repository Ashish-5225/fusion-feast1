package com.fusionfeast.model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

public class Reservation {
    public static final String STATUS_PENDING   = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_CANCELLED = "cancelled";
    public static final String STATUS_COMPLETED = "completed";

    private int       reservationId;
    private int       customerId;
    private Integer   tableId;
    private Date      reservationDate;
    private Time      reservationTime;
    private int       guestCount;
    private String    occasion;
    private String    specialRequests;
    private String    status;
    private Timestamp createdAt;
    private String    customerName;
    private String    customerEmail;
    private String    customerPhone;
    private String    tableNumber;

    public Reservation() {}

    public int getReservationId()              { return reservationId; }
    public void setReservationId(int v)        { this.reservationId = v; }

    public int getCustomerId()                 { return customerId; }
    public void setCustomerId(int v)           { this.customerId = v; }

    public Integer getTableId()                { return tableId; }
    public void setTableId(Integer v)          { this.tableId = v; }

    public Date getReservationDate()           { return reservationDate; }
    public void setReservationDate(Date v)     { this.reservationDate = v; }

    public Time getReservationTime()           { return reservationTime; }
    public void setReservationTime(Time v)     { this.reservationTime = v; }

    public int getGuestCount()                 { return guestCount; }
    public void setGuestCount(int v)           { this.guestCount = v; }

    public String getOccasion()                { return occasion; }
    public void setOccasion(String v)          { this.occasion = v; }

    public String getSpecialRequests()         { return specialRequests; }
    public void setSpecialRequests(String v)   { this.specialRequests = v; }

    public String getStatus()                  { return status; }
    public void setStatus(String v)            { this.status = v; }

    public Timestamp getCreatedAt()            { return createdAt; }
    public void setCreatedAt(Timestamp v)      { this.createdAt = v; }

    public String getCustomerName()            { return customerName; }
    public void setCustomerName(String v)      { this.customerName = v; }

    public String getCustomerEmail()           { return customerEmail; }
    public void setCustomerEmail(String v)     { this.customerEmail = v; }

    public String getCustomerPhone()           { return customerPhone; }
    public void setCustomerPhone(String v)     { this.customerPhone = v; }

    public String getTableNumber()             { return tableNumber; }
    public void setTableNumber(String v)       { this.tableNumber = v; }
}
