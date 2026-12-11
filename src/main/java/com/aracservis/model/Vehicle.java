package com.aracservis.model;

public class Vehicle extends BaseEntity {
    private int customerId;
    private String plate;
    private String brand;
    private String model;
    private int modelYear;
    private int mileage;

    public Vehicle(int id, int customerId, String plate, String brand, String model, int modelYear, int mileage) {
        this.id = id;
        this.customerId = customerId;
        this.plate = plate;
        this.brand = brand;
        this.model = model;
        this.modelYear = modelYear;
        this.mileage = mileage;
    }

    @Override
    public void validate() {
        if (plate == null || plate.isBlank()) throw new IllegalArgumentException("Plaka boş olamaz.");
        if (modelYear < 1950 || modelYear > 2027) throw new IllegalArgumentException("Geçersiz model yılı.");
        if (mileage < 0) throw new IllegalArgumentException("Kilometre negatif olamaz.");
    }

    public int getCustomerId() { return customerId; }
    public String getPlate() { return plate; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getModelYear() { return modelYear; }
    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }

    @Override
    public String toString() { return plate + " - " + brand + " " + model + " (" + modelYear + ")"; }
}