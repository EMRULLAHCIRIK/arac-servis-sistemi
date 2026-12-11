package com.aracservis.pattern.strategy;

public class DiscountPricing implements PricingStrategy {
    @Override public double calculatePrice(double basePrice) { return basePrice * 0.85; }
    @Override public String getStrategyName() { return "Sadık Müşteri İndirimi (-%15)"; }
}