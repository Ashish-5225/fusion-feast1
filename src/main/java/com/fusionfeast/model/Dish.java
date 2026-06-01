package com.fusionfeast.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Dish {
    private int        dishId;
    private int        categoryId;
    private String     categoryName;
    private String     name;
    private String     description;
    private BigDecimal price;
    private String     icon;
    private String     tag;
    private String     tagLabel;
    private boolean    available;
    private boolean    featured;
    private Integer    calories;
    private Timestamp  createdAt;

    public Dish() {}

    public int getDishId()                  { return dishId; }
    public void setDishId(int v)            { this.dishId = v; }

    public int getCategoryId()              { return categoryId; }
    public void setCategoryId(int v)        { this.categoryId = v; }

    public String getCategoryName()         { return categoryName; }
    public void setCategoryName(String v)   { this.categoryName = v; }

    public String getName()                 { return name; }
    public void setName(String v)           { this.name = v; }

    public String getDescription()          { return description; }
    public void setDescription(String v)    { this.description = v; }

    public BigDecimal getPrice()            { return price; }
    public void setPrice(BigDecimal v)      { this.price = v; }

    public String getIcon()                 { return icon; }
    public void setIcon(String v)           { this.icon = v; }

    public String getTag()                  { return tag; }
    public void setTag(String v)            { this.tag = v; }

    public String getTagLabel()             { return tagLabel; }
    public void setTagLabel(String v)       { this.tagLabel = v; }

    public boolean isAvailable()            { return available; }
    public void setAvailable(boolean v)     { this.available = v; }

    public boolean isFeatured()             { return featured; }
    public void setFeatured(boolean v)      { this.featured = v; }

    public Integer getCalories()            { return calories; }
    public void setCalories(Integer v)      { this.calories = v; }

    public Timestamp getCreatedAt()         { return createdAt; }
    public void setCreatedAt(Timestamp v)   { this.createdAt = v; }

    public String getFormattedPrice() {
        return price != null ? "₹" + price.toPlainString() : "N/A";
    }
}
