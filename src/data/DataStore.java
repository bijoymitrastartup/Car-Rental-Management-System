package data;

import Model.Car;
import Model.Customer;
import Model.Payment;
import Model.Rental;
import Model.VehicleStatus;

import java.util.ArrayList;

// Keeps all records of the shop in memory while the program runs.
// Only one DataStore object is made, and every part of the program uses the same one.
public class DataStore {

    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<Car> cars = new ArrayList<>();
    private ArrayList<Rental> rentals = new ArrayList<>();
    private ArrayList<Payment> payments = new ArrayList<>();

    // ---------- Lists ----------

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public ArrayList<Car> getCars() {
        return cars;
    }

    public ArrayList<Rental> getRentals() {
        return rentals;
    }

    public ArrayList<Payment> getPayments() {
        return payments;
    }

    // ---------- Add: a new record without an ID gets the next free ID ----------

    public void addCustomer(Customer customer) {
        if (customer.getId() == 0) {
            customer.setId(nextCustomerId());
        }
        customers.add(customer);
    }

    public void addCar(Car car) {
        if (car.getId() == 0) {
            car.setId(nextCarId());
        }
        cars.add(car);
    }

    public void addRental(Rental rental) {
        if (rental.getId() == 0) {
            rental.setId(nextRentalId());
        }
        rentals.add(rental);
    }

    public void addPayment(Payment payment) {
        if (payment.getId() == 0) {
            payment.setId(nextPaymentId());
        }
        payments.add(payment);
    }

    // ---------- Find: returns null when no record has the ID ----------

    public Customer findCustomer(int id) {
        for (Customer customer : customers) {
            if (customer.getId() == id) {
                return customer;
            }
        }
        return null;
    }

    public Car findCar(int id) {
        for (Car car : cars) {
            if (car.getId() == id) {
                return car;
            }
        }
        return null;
    }

    public Rental findRental(int id) {
        for (Rental rental : rentals) {
            if (rental.getId() == id) {
                return rental;
            }
        }
        return null;
    }

    public Payment findPayment(int id) {
        for (Payment payment : payments) {
            if (payment.getId() == id) {
                return payment;
            }
        }
        return null;
    }

    // ---------- Records that belong together ----------

    public ArrayList<Car> getAvailableCars() {
        ArrayList<Car> result = new ArrayList<>();
        for (Car car : cars) {
            if (car.getStatus() == VehicleStatus.Available) {
                result.add(car);
            }
        }
        return result;
    }

    public ArrayList<Rental> getRentalsOf(Customer customer) {
        ArrayList<Rental> result = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.getCustomer() == customer) {
                result.add(rental);
            }
        }
        return result;
    }

    public ArrayList<Payment> getPaymentsOf(Rental rental) {
        ArrayList<Payment> result = new ArrayList<>();
        for (Payment payment : payments) {
            if (payment.getRental() == rental) {
                result.add(payment);
            }
        }
        return result;
    }

    // ---------- Next free ID = biggest ID + 1 ----------

    public int nextCustomerId() {
        int max = 0;
        for (Customer customer : customers) {
            max = Math.max(max, customer.getId());
        }
        return max + 1;
    }

    public int nextCarId() {
        int max = 0;
        for (Car car : cars) {
            max = Math.max(max, car.getId());
        }
        return max + 1;
    }

    public int nextRentalId() {
        int max = 0;
        for (Rental rental : rentals) {
            max = Math.max(max, rental.getId());
        }
        return max + 1;
    }

    public int nextPaymentId() {
        int max = 0;
        for (Payment payment : payments) {
            max = Math.max(max, payment.getId());
        }
        return max + 1;
    }
}
