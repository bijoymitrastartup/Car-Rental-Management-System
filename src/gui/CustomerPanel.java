package gui;

import Model.Admin;
import Model.Customer;
import Model.Rental;
import Model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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

// Customer screen. The admin manages all customers. A customer sees only his own profile.
public class CustomerPanel extends JPanel implements ActionListener, ListSelectionListener {

    private static final String[] COLUMNS = {"ID", "First name", "Last name", "Email", "Phone"};

    private DashboardFrame frame;
    private User user;
    private boolean admin;
    private ArrayList<Customer> customers;
    private ArrayList<Rental> rentals;

    private JTextField firstnameField = new JTextField();
    private JTextField lastnameField = new JTextField();
    private JTextField emailField = new JTextField();
    private JTextField phoneField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JPasswordField confirmField = new JPasswordField();

    private JButton addButton = new JButton("Add customer");
    private JButton updateButton = new JButton("Update");
    private JButton deleteButton = new JButton("Delete");
    private JButton clearButton = new JButton("Clear");

    private JTable table = DashboardFrame.createTable(COLUMNS);
    private DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
    private JPanel form = new JPanel(new GridLayout(0, 4, 12, 10));
    private JPanel buttons = new JPanel();
    private JTextField searchField = new JTextField(16);
    private JButton searchButton = new JButton("Search");

    public CustomerPanel(DashboardFrame frame, User user, ArrayList<Customer> customers,
                         ArrayList<Rental> rentals) {
        this.frame = frame;
        this.user = user;
        this.admin = user instanceof Admin;
        this.customers = customers;
        this.rentals = rentals;

        addField("First name", firstnameField);
        addField("Last name", lastnameField);
        addField("Email", emailField);
        addField("Phone", phoneField);
        addField("Password", passwordField);
        addField("Confirm password", confirmField);
        if (admin) {
            createLayout("Customers");
            addButton(addButton);
            addButton(updateButton);
            addButton(deleteButton);
            addButton(clearButton);
        } else {
            createLayout("My profile");
            addButton(updateButton);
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
        if (admin) {
            bar.add(searchBar, BorderLayout.EAST);
        }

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
                Customer customer = new Customer();
                customer.setId(nextId());
                saveForm(customer);
                customers.add(customer);
                finish("Customer added.");
            } else if (event.getSource() == updateButton) {
                saveForm(getSelected());
                finish("Customer updated.");
            } else if (event.getSource() == deleteButton) {
                Customer customer = getSelected();
                for (Rental rental : rentals) {
                    DashboardFrame.check(rental.getCustomer() != customer,
                            "This customer has rental records and can't be deleted.");
                }
                if (DashboardFrame.confirm(this, "Delete " + DashboardFrame.getFullName(customer) + "?")) {
                    customers.remove(customer);
                    finish("Customer deleted.");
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

    // Checks every value first, and changes the customer only if all of them are right
    private void saveForm(Customer customer) {
        String firstname = DashboardFrame.readText(firstnameField.getText(), "First name");
        String lastname = DashboardFrame.readText(lastnameField.getText(), "Last name");
        String email = DashboardFrame.readText(emailField.getText(), "Email");
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        DashboardFrame.check(email.matches("[A-Za-z0-9._+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+"),
                "Email must look like name@example.com.");
        DashboardFrame.check(phone.matches("01[3-9][0-9]{8}"),
                "Phone must have 11 digits, for example 01712345678.");
        DashboardFrame.check(password.length() >= 4, "Password needs at least 4 characters.");
        DashboardFrame.check(password.equals(confirm), "The two passwords don't match.");
        for (Customer other : customers) {
            DashboardFrame.check(other == customer || !other.getEmail().equalsIgnoreCase(email),
                    "Another customer already uses this email.");
        }

        customer.setFirstname(firstname);
        customer.setLastname(lastname);
        customer.setEmail(email);
        customer.setPhoneNumber(phone);
        customer.setPassword(password);
        customer.setConfirmPassword(confirm);
    }

    // Copy the selected customer into the form
    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
            Customer customer = getSelected();
            firstnameField.setText(customer.getFirstname());
            lastnameField.setText(customer.getLastname());
            emailField.setText(customer.getEmail());
            phoneField.setText(customer.getPhoneNumber());
            passwordField.setText(customer.getPassword());
            confirmField.setText(customer.getPassword());
        }
    }

    private void refresh() {
        String word = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Customer customer : customers) {
            String all = DashboardFrame.getFullName(customer) + " " + customer.getEmail()
                    + " " + customer.getPhoneNumber();
            if ((admin || customer == user) && all.toLowerCase().contains(word)) {
                tableModel.addRow(new Object[]{customer.getId(), customer.getFirstname(),
                        customer.getLastname(), customer.getEmail(), customer.getPhoneNumber()});
            }
        }
        if (!admin) {
            table.setRowSelectionInterval(0, 0); // his own profile is the only row
        }
    }

    private void clear() {
        table.clearSelection();
        firstnameField.setText("");
        lastnameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        passwordField.setText("");
        confirmField.setText("");
    }

    // The customer of the selected table row
    private Customer getSelected() {
        DashboardFrame.check(table.getSelectedRow() >= 0, "Select a row in the table first.");
        int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        for (Customer customer : customers) {
            if (customer.getId() == id) {
                return customer;
            }
        }
        throw new IllegalArgumentException("This record was not found.");
    }

    private int nextId() {
        int max = 0;
        for (Customer customer : customers) {
            max = Math.max(max, customer.getId());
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
