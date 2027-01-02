package gui;

import Model.Admin;
import Model.Car;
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
import java.time.LocalDate;
import java.util.ArrayList;

// Vehicle screen. The admin manages the cars. A customer can only look and search.
public class VehiclePanel extends JPanel implements ActionListener, ListSelectionListener {

    private static final String[] COLUMNS = {"ID", "Brand", "Model", "Color", "Year", "Price per hour", "Status"};

    private DashboardFrame frame;
    private ArrayList<Car> cars;
    private ArrayList<Rental> rentals;

    private JTextField brandField = new JTextField();
    private JTextField modelField = new JTextField();
    private JTextField colorField = new JTextField();
    private JTextField yearField = new JTextField();
    private JTextField priceField = new JTextField();
    private JComboBox<VehicleStatus> statusBox = new JComboBox<>(VehicleStatus.values());

    private JButton addButton = new JButton("Add car");
    private JButton updateButton = new JButton("Update");
    private JButton deleteButton = new JButton("Delete");
    private JButton clearButton = new JButton("Clear");

    private JTable table = DashboardFrame.createTable(COLUMNS);
    private DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
    private JPanel form = new JPanel(new GridLayout(0, 4, 12, 10));
    private JPanel buttons = new JPanel();
    private JTextField searchField = new JTextField(16);
    private JButton searchButton = new JButton("Search");

    public VehiclePanel(DashboardFrame frame, User user, ArrayList<Car> cars, ArrayList<Rental> rentals) {
        this.frame = frame;
        this.cars = cars;
        this.rentals = rentals;

        createLayout("Vehicles");
        if (user instanceof Admin) {
            addField("Brand", brandField);
            addField("Model", modelField);
            addField("Color", colorField);
            addField("Year", yearField);
            addField("Price per hour (taka)", priceField);
            addField("Status", statusBox);
            addButton(addButton);
            addButton(updateButton);
            addButton(deleteButton);
            addButton(clearButton);
        }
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
            if (event.getSource() == addButton) {
                Car car = new Car();
                car.setId(nextId());
                saveForm(car);
                cars.add(car);
                finish("Car added.");
            } else if (event.getSource() == updateButton) {
                saveForm(getSelected());
                finish("Car updated.");
            } else if (event.getSource() == deleteButton) {
                Car car = getSelected();
                for (Rental rental : rentals) {
                    DashboardFrame.check(rental.getCar() != car,
                            "This car has rental records and can't be deleted.");
                }
                if (DashboardFrame.confirm(this, "Delete " + DashboardFrame.getCarName(car) + "?")) {
                    cars.remove(car);
                    finish("Car deleted.");
                }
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

    // Checks every value first, and changes the car only if all of them are right
    private void saveForm(Car car) {
        String brand = DashboardFrame.readText(brandField.getText(), "Brand");
        String model = DashboardFrame.readText(modelField.getText(), "Model");
        String color = DashboardFrame.readText(colorField.getText(), "Color");
        int year = DashboardFrame.readWholeNumber(yearField.getText(), "Year", 1980, LocalDate.now().getYear() + 1);
        double price = DashboardFrame.readNumber(priceField.getText(), "Price per hour", 50, 50000);
        VehicleStatus status = (VehicleStatus) statusBox.getSelectedItem();
        if (status != car.getStatus()) {
            DashboardFrame.check(car.getStatus() != VehicleStatus.Rented,
                    "This car is rented now. Its status changes when it is returned.");
            DashboardFrame.check(status != VehicleStatus.Rented, "Use the Rentals screen to rent a car.");
        }
        car.setBrand(brand);
        car.setModel(model);
        car.setColor(color);
        car.setYear(year);
        car.setPrice(price);
        car.setStatus(status);
    }

    // Copy the selected car into the form
    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
            Car car = getSelected();
            brandField.setText(car.getBrand());
            modelField.setText(car.getModel());
            colorField.setText(car.getColor());
            yearField.setText("" + car.getYear());
            priceField.setText(DashboardFrame.money(car.getPrice()));
            statusBox.setSelectedItem(car.getStatus());
        }
    }

    private void refresh() {
        String word = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Car car : cars) {
            String all = DashboardFrame.getCarName(car) + " " + car.getColor() + " " + car.getYear()
                    + " " + car.getStatus();
            if (all.toLowerCase().contains(word)) {
                tableModel.addRow(new Object[]{car.getId(), car.getBrand(), car.getModel(), car.getColor(),
                        car.getYear(), DashboardFrame.money(car.getPrice()), car.getStatus()});
            }
        }
    }

    private void clear() {
        table.clearSelection();
        brandField.setText("");
        modelField.setText("");
        colorField.setText("");
        yearField.setText("");
        priceField.setText("");
        statusBox.setSelectedItem(VehicleStatus.Available);
    }

    // The car of the selected table row
    private Car getSelected() {
        DashboardFrame.check(table.getSelectedRow() >= 0, "Select a row in the table first.");
        int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        for (Car car : cars) {
            if (car.getId() == id) {
                return car;
            }
        }
        throw new IllegalArgumentException("This record was not found.");
    }

    private int nextId() {
        int max = 0;
        for (Car car : cars) {
            max = Math.max(max, car.getId());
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
