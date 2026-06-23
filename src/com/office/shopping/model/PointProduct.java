package com.office.shopping.model;

import java.sql.Timestamp;

/**
 * 积分商品模型类
 * 用于表示积分商品信息
 */
public class PointProduct {
    private int id;
    private String name;
    private String description;
    private int points;
    private int stock;
    private String tags;
    private String category;
    private int sellerId;
    private String status;
    private Timestamp shelfTime;
    private Timestamp unshelfTime;
    private String imagePath;

    public PointProduct() {
    }

    public PointProduct(int id, String name, String description, int points, int stock,
            String tags, String category, int sellerId, String status,
            Timestamp shelfTime, Timestamp unshelfTime, String imagePath) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.points = points;
        this.stock = stock;
        this.tags = tags;
        this.category = category;
        this.sellerId = sellerId;
        this.status = status;
        this.shelfTime = shelfTime;
        this.unshelfTime = unshelfTime;
        this.imagePath = imagePath;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getSellerId() {
        return sellerId;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getShelfTime() {
        return shelfTime;
    }

    public void setShelfTime(Timestamp shelfTime) {
        this.shelfTime = shelfTime;
    }

    public Timestamp getUnshelfTime() {
        return unshelfTime;
    }

    public void setUnshelfTime(Timestamp unshelfTime) {
        this.unshelfTime = unshelfTime;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isOnShelf() {
        return "on_shelf".equals(status);
    }
}
