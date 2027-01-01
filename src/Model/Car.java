package Model;

public class Car extends Vehicle {

    public Car() {
        super();
    }

    @Override
    public double calculateRent(int hours) {
        return getPrice() * hours;
    }

    @Override
    public void displayInfo() {

        System.out.println("Car ID: " + getId());
        System.out.println("Brand: " + getBrand());
        System.out.println("Model: " + getModel());
        System.out.println("Color: " + getColor());
        System.out.println("Year: " + getYear());
        System.out.println("Price Per Hour: " + getPrice());
        System.out.println("Status: " + getStatus());
    }
}