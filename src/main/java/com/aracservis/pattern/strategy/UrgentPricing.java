package com.aracservis.pattern.strategy;

public class UrgentPricing implements PricingStrategy {
    @Override public double calculatePrice(double basePrice) { return basePrice * 1.25; }
    @Override public String getStrategyName() { return "Acil Servis (+%25)"; }
}