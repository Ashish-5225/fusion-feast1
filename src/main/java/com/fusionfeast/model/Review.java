package com.fusionfeast.model;

import java.sql.Timestamp;

public class Review {
    private int       reviewId;
    private int       customerId;
    private Integer   orderId;
    private int       rating;
    private String    reviewText;
    private boolean   approved;
    private Timestamp createdAt;
    private String    customerName;
    private String    customerCity;

    public Review() {}

    public Review(int customerId, int rating, String reviewText) {
        this.customerId = customerId;
        this.rating     = rating;
        this.reviewText = reviewText;
    }

    public int getReviewId()               { return reviewId; }
    public void setReviewId(int v)         { this.reviewId = v; }

    public int getCustomerId()             { return customerId; }
    public void setCustomerId(int v)       { this.customerId = v; }

    public Integer getOrderId()            { return orderId; }
    public void setOrderId(Integer v)      { this.orderId = v; }

    public int getRating()                 { return rating; }
    public void setRating(int v)           { this.rating = v; }

    public String getReviewText()          { return reviewText; }
    public void setReviewText(String v)    { this.reviewText = v; }

    public boolean isApproved()            { return approved; }
    public void setApproved(boolean v)     { this.approved = v; }

    public Timestamp getCreatedAt()        { return createdAt; }
    public void setCreatedAt(Timestamp v)  { this.createdAt = v; }

    public String getCustomerName()        { return customerName; }
    public void setCustomerName(String v)  { this.customerName = v; }

    public String getCustomerCity()        { return customerCity; }
    public void setCustomerCity(String v)  { this.customerCity = v; }

    public String getStars() {
        return "★".repeat(Math.max(0, Math.min(rating, 5)))
             + "☆".repeat(Math.max(0, 5 - rating));
    }
}
