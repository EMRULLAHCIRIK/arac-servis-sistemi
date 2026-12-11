package com.aracservis.model;

public abstract class BaseEntity {
    protected int id;
    protected String createdAt;

    public BaseEntity() {}

    public BaseEntity(int id, String createdAt) {
        this.id = id;
        this.createdAt = createdAt;
    }

    public abstract void validate() throws IllegalArgumentException;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}