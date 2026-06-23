package com.carrental;

public record Car(int id, String brand, String model, String registration, String category, double rate, boolean available) {
    public String displayName() { return brand + " " + model + " (" + registration + ")"; }
}
