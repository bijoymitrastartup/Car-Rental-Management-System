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
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

// Rental screen. The admin manages all rentals.
// A customer can rent a car and sees only his own rentals.
public class RentalPanel extends JPanel implements ActionListener, ListSelectionListener {

    private static final String[] COLUMNS = {"ID", "Car", "Customer", "Rented at", "Hours", "Total", "Due", "Status"};
    private static final int MAX_HOURS = 720; // 30 days

    private DashboardFrame frame;
    private User user;
    private boolean admin;
    private ArrayList<Customer> customers;
    private ArrayList<Car> cars;
    private ArrayList<Rental> rentals;
    private ArrayList<Payment> payments;

    // The same position in the box and in the list is the same car or customer
    private ArrayList<Car> freeCars = new ArrayList<>();
    private ArrayList<Customer> shownCustomers = new ArrayList<>();
    private JComboBox<String> carBox = new JComboBox<>();
    private JComboBox<String> customerBox = new JComboBox<>();
    private JTextField hoursField = new JTextField();

    private JButton rentButton = new JButton("Rent car");
    private JButton returnButton = new JButton("Return car");
    private JButton updateButton = new JButton("Change hours");
    private JButton deleteButton = new JButton("Delete");
    private JButton clearButton = new JButton("Clear");

    private JTable table = DashboardFrame.createTable(COLUMNS);
    private DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
    private JPanel form = new JPanel(new GridLayout(0, 4, 12, 10));
    private JPanel buttons = new JPanel();
    private JTextField searchField = new JTextField(16);
    private JButton searchButton = new JButton("Search");

    public RentalPanel(DashboardFrame frame, User user, ArrayList<Customer> customers, ArrayList<Car> cars,
                       ArrayList<Rental> rentals, ArrayList<Payment> payments) {
        this.frame = frame;
        this.user = user;
        this.admin = user instanceof Admin;
        this.customers = customers;
        this.cars = cars;
        this.rentals = rentals;
        this.payments = payments;

        addField("Available car", carBox);
        addField("Customer", customerBox);
        addField("Hours", hoursField);
        addButton(rentButton);
        if (admin) {
            createLayout("Rentals");
            addButton(returnButton);
            addButton(updateButton);
            addButton(deleteButton);
        } else {
            createLayout("My rentals");
        }
        addButton(clearButton);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        refresh();
    }

    // Title, form and buttons on top, table below
    private void createLayout(String title) {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel searchBar = new JPanel();
        searchBar.add(new JLabel("Find in the table:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchButton.addActionListener(this);
        searchField.addActionListener(this); // Enter key also searches

        JPanel bar = new JPanel(new BorderLayout());
        bar.add(buttons, BorderLayout.WEST);
        bar.add(searchBar, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.add(DashboardFrame.createHeading(title), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(bar, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(this);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void addField(String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    private void addButton(JButton button) {
        button.addActionListener(this);
        buttons.add(button);
    }

    // Every button click comes here, so one try-catch protects the whole screen
    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            if (event.getSource() == rentButton) {
                rentCar();
            } else if (event.getSource() == returnButton) {
                Rental rental = getActiveRental();
                if (DashboardFrame.confirm(this, "Is " + DashboardFrame.getCarName(rental.getCar())
                        + " back in the shop?")) {
                    rental.setStatus("RETURNED");
                    rental.getCar().setStatus(VehicleStatus.Available);
                    finish("Car returned.\nStill to pay: "
                            + DashboardFrame.money(DashboardFrame.getDue(rental, payments)) + " taka");
                }
            } else if (event.getSource() == updateButton) {
                changeHours(getActiveRental());
            } else if (event.getSource() == deleteButton) {
                deleteRental(getSelected());
            } else if (event.getSource() == clearButton) {
                searchField.setText("");
                clear();
                refresh();
            } else {
                clear();
                refresh(); // search
            }
        } catch (IllegalArgumentException e) {
            DashboardFrame.showError(this, e.getMessage());
        }
    }

    private void rentCar() {
        DashboardFrame.check(carBox.getSelectedIndex() >= 0, "No car is available now.");
        DashboardFrame.check(customerBox.getSelectedIndex() >= 0, "Add a customer first.");
        int hours = DashboardFrame.readWholeNumber(hoursField.getText(), "Hours", 1, MAX_HOURS);
        Car car = freeCars.get(carBox.getSelectedIndex());

        Rental rental = new Rental();
        rental.setId(nextId());
        rental.setCustomer(shownCustomers.get(customerBox.getSelectedIndex()));
        rental.setCar(car);
        rental.setHours(hours);
        rental.setTotalAmount(car.calculateRent(hours));
        rentals.add(rental);
        car.setStatus(VehicleStatus.Rented);
        finish("Rental " + rental.getId() + " saved.\nTotal: "
                + DashboardFrame.money(rental.getTotalAmount()) + " taka");
    }

    private void changeHours(Rental rental) {
        int hours = DashboardFrame.readWholeNumber(hoursField.getText(), "Hours", 1, MAX_HOURS);
        double newTotal = rental.getCar().calculateRent(hours);
        double paid = rental.getTotalAmount() - DashboardFrame.getDue(rental, payments);
        DashboardFrame.check(newTotal >= paid, "The customer has already paid more than the new total.");
        rental.setHours(hours);
        rental.setTotalAmount(newTotal);
        finish("Hours changed and total calculated again.");
    }

    private void deleteRental(Rental rental) {
        for (Payment payment : payments) {
            DashboardFrame.check(payment.getRental() != rental,
                    "This rental has payments. Delete its payments first.");
        }
        if (DashboardFrame.confirm(this, "Delete rental " + rental.getId() + "?")) {
            if (rental.getStatus().equals("ACTIVE")) {
                rental.getCar().setStatus(VehicleStatus.Available);
            }
            rentals.remove(rental);
            finish("Rental deleted.");
        }
    }

    private Rental getActiveRental() {
        Rental rental = getSelected();
        DashboardFrame.check(rental.getStatus().equals("ACTIVE"), "This rental is already finished.");
        return rental;
    }

    // Copy the hours of the selected rental into the form
    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (admin && !event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
            hoursField.setText("" + getSelected().getHours());
        }
    }

    private void refresh() {
        freeCars.clear();
        carBox.removeAllItems();
        for (Car car : cars) {
            if (car.getStatus() == VehicleStatus.Available) {
                freeCars.add(car);
                carBox.addItem(DashboardFrame.getCarName(car) + ", " + DashboardFrame.money(car.getPrice()) + "/hour");
            }
        }
        shownCustomers.clear();
        customerBox.removeAllItems();
        for (Customer customer : customers) {
            if (admin || customer == user) {
                shownCustomers.add(customer);
                customerBox.addItem(DashboardFrame.getFullName(customer) + ", " + customer.getPhoneNumber());
            }
        }
        String word = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Rental rental : rentals) {
            String carName = DashboardFrame.getCarName(rental.getCar());
            String customerName = DashboardFrame.getFullName(rental.getCustomer());
            String all = carName + " " + customerName + " " + rental.getStatus();
            if ((admin || rental.getCustomer() == user) && all.toLowerCase().contains(word)) {
                tableModel.addRow(new Object[]{rental.getId(), carName, customerName, rental.getDateTime(),
                        rental.getHours(), DashboardFrame.money(rental.getTotalAmount()),
                        DashboardFrame.money(DashboardFrame.getDue(rental, payments)), rental.getStatus()});
            }
        }
    }

    private void clear() {
        table.clearSelection();
        hoursField.setText("");
    }

    // The rental of the selected table row
    private Rental getSelected() {
        DashboardFrame.check(table.getSelectedRow() >= 0, "Select a row in the table first.");
        int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        for (Rental rental : rentals) {
            if (rental.getId() == id) {
                return rental;
            }
        }
        throw new IllegalArgumentException("This record was not found.");
    }

    private int nextId() {
        int max = 0;
        for (Rental rental : rentals) {
            max = Math.max(max, rental.getId());
        }
        return max + 1;
    }

    // After a successful change: empty form, fresh table, then the message
    private void finish(String message) {
        frame.dataChanged();
        clear();
        refresh();
        DashboardFrame.showMessage(this, message);
    }
}
