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
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

// Main window: menu on the left, one screen at a time on the right.
// The first screen of the admin shows the numbers of the shop and the reports.
public class DashboardFrame extends JFrame implements ActionListener {

    public static final Color DARK = new Color(20, 62, 70);

    private User user;
    private ArrayList<Customer> customers;
    private ArrayList<Car> cars;
    private ArrayList<Rental> rentals;
    private ArrayList<Payment> payments;

    private JPanel screen = new JPanel(new BorderLayout());
    private JButton logoutButton = new JButton("Log out");
    private JComboBox<String> reportBox = new JComboBox<>(new String[]{
            "Active rentals", "Vehicle list", "Customer list", "Income and due"});
    private JTextArea reportArea = new JTextArea();

    public DashboardFrame(User user, ArrayList<Customer> customers, ArrayList<Car> cars,
                          ArrayList<Rental> rentals, ArrayList<Payment> payments) {
        this.user = user;
        this.customers = customers;
        this.cars = cars;
        this.rentals = rentals;
        this.payments = payments;

        logoutButton.addActionListener(this);
        reportBox.setPreferredSize(new Dimension(190, 30));
        reportBox.addActionListener(this);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        reportArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // The admin and the customer get different menus
        String[] menu = {"Vehicles", "My rentals", "My payments", "My profile"};
        if (user instanceof Admin) {
            menu = new String[]{"Dashboard", "Customers", "Vehicles", "Rentals", "Payments"};
        }
        add(createMenu(menu), BorderLayout.WEST);
        add(screen, BorderLayout.CENTER);
        showScreen(menu[0]);

        setTitle("Car Rental Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 720);
        setMinimumSize(new Dimension(1120, 620));
        setLocationRelativeTo(null); // middle of the monitor
    }

    private JPanel createMenu(String[] names) {
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
        menu.setOpaque(false);
        for (String name : names) {
            JButton button = new JButton(name);
            button.setPreferredSize(new Dimension(150, 42));
            button.addActionListener(this);
            menu.add(button);
        }

        JLabel nameLabel = new JLabel(getFullName(user));
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        nameLabel.setForeground(Color.WHITE);
        JLabel emailLabel = new JLabel(user.getEmail());
        emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        emailLabel.setForeground(new Color(180, 210, 215));
        JPanel nameBox = new JPanel(new GridLayout(0, 1));
        nameBox.setOpaque(false);
        nameBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        nameBox.add(nameLabel);
        nameBox.add(emailLabel);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(nameBox, BorderLayout.NORTH);
        top.add(menu, BorderLayout.CENTER);

        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(DARK);
        side.setPreferredSize(new Dimension(190, 0));
        side.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        side.add(top, BorderLayout.NORTH);
        side.add(logoutButton, BorderLayout.SOUTH);
        return side;
    }

    // A new screen is made every time, so it always shows the latest records
    private void showScreen(String name) {
        JPanel panel;
        switch (name) {
            case "Customers":
            case "My profile":
                panel = new CustomerPanel(this, user, customers, rentals);
                break;
            case "Vehicles":
                panel = new VehiclePanel(this, user, cars, rentals);
                break;
            case "Rentals":
            case "My rentals":
                panel = new RentalPanel(this, user, customers, cars, rentals, payments);
                break;
            case "Payments":
            case "My payments":
                panel = new PaymentPanel(this, user, rentals, payments);
                break;
            default:
                panel = createHome();
        }
        screen.removeAll();
        screen.add(panel, BorderLayout.CENTER);
        screen.revalidate();
        screen.repaint();
    }

    // Every panel calls this after a successful add, update or delete.
    // The code that saves the records in the files goes here.
    public void dataChanged() {
    }

    // ---------- First screen of the admin ----------

    private JPanel createHome() {
        int free = 0;
        for (Car car : cars) {
            if (car.getStatus() == VehicleStatus.Available) {
                free++;
            }
        }
        int active = 0;
        double due = 0;
        for (Rental rental : rentals) {
            if (rental.getStatus().equals("ACTIVE")) {
                active++;
            }
            due = due + getDue(rental, payments);
        }

        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 12));
        cards.add(createCard("Available cars", free + " of " + cars.size()));
        cards.add(createCard("Active rentals", "" + active));
        cards.add(createCard("Customers", "" + customers.size()));
        cards.add(createCard("Income (taka)", money(getIncome())));
        cards.add(createCard("Due (taka)", money(due)));

        JPanel reportBar = new JPanel();
        reportBar.add(new JLabel("Report:"));
        reportBar.add(reportBox);
        JPanel reportLine = new JPanel(new BorderLayout());
        reportLine.add(reportBar, BorderLayout.WEST);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.add(createHeading("Dashboard"), BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);
        top.add(reportLine, BorderLayout.SOUTH);

        JPanel home = new JPanel(new BorderLayout(0, 8));
        home.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        home.add(top, BorderLayout.NORTH);
        home.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        showReport();
        return home;
    }

    private JPanel createCard(String title, String number) {
        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        numberLabel.setForeground(DARK);
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 212, 216)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        card.add(new JLabel(title), BorderLayout.NORTH);
        card.add(numberLabel, BorderLayout.CENTER);
        return card;
    }

    private double getIncome() {
        double sum = 0;
        for (Payment payment : payments) {
            sum = sum + payment.getAmount();
        }
        return sum;
    }

    private void showReport() {
        String text = "";
        switch (reportBox.getSelectedIndex()) {
            case 0:
                text = String.format("%-5s %-22s %-24s %-21s %s%n", "ID", "Car", "Customer", "Rented at", "Hours");
                for (Rental rental : rentals) {
                    if (rental.getStatus().equals("ACTIVE")) {
                        text += String.format("%-5d %-22s %-24s %-21s %d%n", rental.getId(),
                                getCarName(rental.getCar()), getFullName(rental.getCustomer()),
                                rental.getDateTime(), rental.getHours());
                    }
                }
                break;
            case 1:
                text = String.format("%-5s %-22s %-10s %-6s %12s  %s%n", "ID", "Car", "Color", "Year",
                        "Price/hour", "Status");
                for (Car car : cars) {
                    text += String.format("%-5d %-22s %-10s %-6d %12s  %s%n", car.getId(), getCarName(car),
                            car.getColor(), car.getYear(), money(car.getPrice()), car.getStatus());
                }
                break;
            case 2:
                text = String.format("%-5s %-24s %-13s %s%n", "ID", "Name", "Phone", "Email");
                for (Customer customer : customers) {
                    text += String.format("%-5d %-24s %-13s %s%n", customer.getId(), getFullName(customer),
                            customer.getPhoneNumber(), customer.getEmail());
                }
                break;
            default:
                text = String.format("%-8s %-24s %12s %12s%n", "Rental", "Customer", "Total", "Due");
                double due = 0;
                for (Rental rental : rentals) {
                    double rentalDue = getDue(rental, payments);
                    due = due + rentalDue;
                    text += String.format("%-8d %-24s %12s %12s%n", rental.getId(),
                            getFullName(rental.getCustomer()), money(rental.getTotalAmount()), money(rentalDue));
                }
                text += String.format("%nMoney received: %s taka%nMoney still due: %s taka%n",
                        money(getIncome()), money(due));
        }
        reportArea.setText(text);
        reportArea.setCaretPosition(0);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == logoutButton) {
            new LoginFrame(customers, cars, rentals, payments).setVisible(true);
            dispose();
        } else if (event.getSource() == reportBox) {
            showReport();
        } else {
            showScreen(event.getActionCommand()); // the button's text is the name of its screen
        }
    }

    // ---------- Small helpers that all screens use ----------

    public static JLabel createHeading(String text) {
        JLabel heading = new JLabel(text);
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(DARK);
        return heading;
    }

    public static JTable createTable(String[] columns) {
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // changes go through the form, not the table
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    // Throws an exception when the condition is false. The screens catch it and show the message.
    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    public static String readText(String value, String fieldName) {
        value = value.trim();
        check(!value.isEmpty(), fieldName + " can't be empty.");
        check(value.length() <= 50, fieldName + " is too long. Use 50 letters or fewer.");
        return value;
    }

    public static double readNumber(String value, String fieldName, int min, int max) {
        double number;
        try {
            number = Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
        check(number >= min && number <= max, fieldName + " must be between " + min + " and " + max + ".");
        return Math.round(number * 100) / 100.0; // keep two decimal places
    }

    public static int readWholeNumber(String value, String fieldName, int min, int max) {
        double number = readNumber(value, fieldName, min, max);
        check(number == Math.floor(number), fieldName + " must be a whole number.");
        return (int) number;
    }

    // Total of a rental minus all of its payments
    public static double getDue(Rental rental, ArrayList<Payment> payments) {
        double due = rental.getTotalAmount();
        for (Payment payment : payments) {
            if (payment.getRental() == rental) {
                due = due - payment.getAmount();
            }
        }
        return Math.round(due * 100) / 100.0;
    }

    public static String getFullName(User user) {
        return user.getFirstname() + " " + user.getLastname();
    }

    public static String getCarName(Car car) {
        return car.getBrand() + " " + car.getModel();
    }

    public static String money(double amount) {
        return String.format("%.2f", amount);
    }

    public static void showMessage(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String question) {
        int answer = JOptionPane.showConfirmDialog(parent, question, "Are you sure?", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }
}
