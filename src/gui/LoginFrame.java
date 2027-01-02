package gui;

import Model.Admin;
import Model.Car;
import Model.Customer;
import Model.Payment;
import Model.Rental;
import Model.User;
import Model.VehicleStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.ArrayList;

// First window: the admin and the customers log in here
public class LoginFrame extends JFrame implements ActionListener {

    private ArrayList<Customer> customers;
    private ArrayList<Car> cars;
    private ArrayList<Rental> rentals;
    private ArrayList<Payment> payments;
    private Admin admin = new Admin();

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;

    // The four lists come from outside, so the GUI doesn't care where the records are kept
    public LoginFrame(ArrayList<Customer> customers, ArrayList<Car> cars,
                      ArrayList<Rental> rentals, ArrayList<Payment> payments) {
        this.customers = customers;
        this.cars = cars;
        this.rentals = rentals;
        this.payments = payments;

        admin.setFirstname("Shop");
        admin.setLastname("Admin");
        admin.setEmail("admin@carrental.com");
        admin.setPassword("admin123");

        setStyle(); // must run before the buttons and fields are made
        emailField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Log in");

        JLabel title = new JLabel("Car Rental Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(DashboardFrame.DARK);
        top.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));
        top.add(title, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Password"));
        form.add(passwordField);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 30, 24, 30));
        bottom.add(loginButton, BorderLayout.CENTER);

        loginButton.addActionListener(this);
        passwordField.addActionListener(this); // Enter key also logs in

        add(top, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setTitle("Log in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 340);
        setResizable(false);
        setLocationRelativeTo(null); // middle of the monitor
    }

    // Colours and font of the whole program
    private void setStyle() {
        try {
            UIManager.put("control", new Color(245, 247, 250));
            UIManager.put("nimbusBase", new Color(30, 95, 105));
            UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 14));
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Nimbus style not found, so the normal style is used.");
        }
    }

    // Returns an Admin object or a Customer object. Both are Users.
    private User findUser(String email, String password) {
        if (admin.getEmail().equalsIgnoreCase(email) && admin.getPassword().equals(password)) {
            return admin;
        }
        for (Customer customer : customers) {
            if (customer.getEmail().equalsIgnoreCase(email) && customer.getPassword().equals(password)) {
                return customer;
            }
        }
        throw new IllegalArgumentException("Email or password is wrong.");
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            DashboardFrame.check(!email.isEmpty() && !password.isEmpty(), "Write your email and password.");
            User user = findUser(email, password);
            new DashboardFrame(user, customers, cars, rentals, payments).setVisible(true);
            dispose(); // close the login window
        } catch (IllegalArgumentException e) {
            passwordField.setText("");
            DashboardFrame.showError(this, e.getMessage());
        }
    }

    // Run this file to see the GUI with sample records, before the other packages are ready.
    // The real program will start from the Main class.
    public static void main(String[] args) {
        ArrayList<Customer> customers = new ArrayList<>();
        ArrayList<Car> cars = new ArrayList<>();
        ArrayList<Rental> rentals = new ArrayList<>();
        ArrayList<Payment> payments = new ArrayList<>();

        String[][] people = {
                {"Rahim", "Uddin", "rahim@example.com", "01711111101", "rahim1"},
                {"Tania", "Akter", "tania@example.com", "01811111102", "tania1"}};
        for (String[] p : people) {
            Customer customer = new Customer();
            customer.setId(customers.size() + 1);
            customer.setFirstname(p[0]);
            customer.setLastname(p[1]);
            customer.setEmail(p[2]);
            customer.setPhoneNumber(p[3]);
            customer.setPassword(p[4]);
            customer.setConfirmPassword(p[4]);
            customers.add(customer);
        }

        String[][] models = {
                {"Toyota", "Axio", "White", "2019", "300"},
                {"Honda", "Grace", "Silver", "2018", "280"},
                {"Toyota", "Premio", "Black", "2020", "400"},
                {"Toyota", "Hiace", "White", "2017", "500"}};
        for (String[] m : models) {
            Car car = new Car();
            car.setId(cars.size() + 1);
            car.setBrand(m[0]);
            car.setModel(m[1]);
            car.setColor(m[2]);
            car.setYear(Integer.parseInt(m[3]));
            car.setPrice(Double.parseDouble(m[4]));
            cars.add(car);
        }
        cars.get(3).setStatus(VehicleStatus.Maintenance);

        Rental rental = new Rental();
        rental.setId(1);
        rental.setCustomer(customers.get(0));
        rental.setCar(cars.get(1));
        rental.setDateTime(LocalDateTime.now().minusHours(3));
        rental.setHours(10);
        rental.setTotalAmount(cars.get(1).calculateRent(10));
        cars.get(1).setStatus(VehicleStatus.Rented);
        rentals.add(rental);

        Payment payment = new Payment();
        payment.setId(1);
        payment.setRental(rental);
        payment.setAmount(1000);
        payment.setPaymentMethod("Cash");
        payment.setPaymentStatus("PAID");
        payments.add(payment);

        new LoginFrame(customers, cars, rentals, payments).setVisible(true);
    }
}
