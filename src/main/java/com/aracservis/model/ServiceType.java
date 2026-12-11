package com.aracservis.model;

public class ServiceType extends BaseEntity {
    private String name;
    private double basePrice;

    public ServiceType(int id, String name, double basePrice) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
    }

    @Override
    public void validate() {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Servis türü adı boş olamaz.");
        if (basePrice < 0) throw new IllegalArgumentException("Fiyat negatif olamaz.");
    }

    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }

    @Override
    public String toString() { return name + " (" + basePrice + " TL)"; }
}