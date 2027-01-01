package Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Rent {
    private int id;
    private User user;
    private Car car;
    private LocalDateTime dateTime;
    private int hours;
    private double totals;
    private String status;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public Rent(){
        dateTime = LocalDateTime.now();
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Car getCar() {
        return car;
    }
    public void setCar(Car car) {
        this.car = car;
    }
    public String getDateTime() {
        return dateTime.format(formatter);
    }
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
    public int getHours() {
        return hours;
    }
    public void setHours(int hours) {
        this.hours = hours;
    }
    public double getTotals() {
        return totals;
    }
    public void setTotals(double totals) {
        this.totals = totals;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }




}
