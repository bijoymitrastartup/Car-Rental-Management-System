package gui;

import Model.Admin;
import Model.Payment;
import Model.Rental;
import Model.User;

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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// Payment screen. The admin takes and corrects payments. A customer sees only his own payments.
public class PaymentPanel extends JPanel implements ActionListener, ListSelectionListener {

    private static final String[] COLUMNS = {"ID", "Rental", "Customer", "Amount", "Method", "Status", "Date"};
    private static final int MAX_AMOUNT = 100000000;

    private DashboardFrame frame;
    private User user;
    private boolean admin;
    private ArrayList<Rental> rentals;
    private ArrayList<Payment> payments;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // The same position in the box and in the list is the same rental
    private ArrayList<Rental> dueRentals = new ArrayList<>();
    private JComboBox<String> rentalBox = new JComboBox<>();
    private JTextField amountField = new JTextField();
    private JComboBox<String> methodBox = new JComboBox<>(new String[]{"Cash", "bKash", "Nagad", "Card"});

    private JButton addButton = new JButton("Take payment");
    private JButton updateButton = new JButton("Update");
    private JButton deleteButton = new JButton("Delete");
    private JButton clearButton = new JButton("Clear");

    private JTable table = DashboardFrame.createTable(COLUMNS);
    private DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
    private JPanel form = new JPanel(new GridLayout(0, 4, 12, 10));
    private JPanel buttons = new JPanel();
    private JTextField searchField = new JTextField(16);
    private JButton searchButton = new JButton("Search");

    public PaymentPanel(DashboardFrame frame, User user, ArrayList<Rental> rentals, ArrayList<Payment> payments) {
        this.frame = frame;
        this.user = user;
        this.admin = user instanceof Admin;
        this.rentals = rentals;
        this.payments = payments;

        if (admin) {
            createLayout("Payments");
            addField("Rental with due", rentalBox);
            addField("Amount (taka)", amountField);
            addField("Method", methodBox);
            addButton(addButton);
            addButton(updateButton);
            addButton(deleteButton);
            addButton(clearButton);
        } else {
            createLayout("My payments");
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
                DashboardFrame.check(rentalBox.getSelectedIndex() >= 0, "No rental has any due.");
                Rental rental = dueRentals.get(rentalBox.getSelectedIndex());
                double amount = readAmount(DashboardFrame.getDue(rental, payments));
                Payment payment = new Payment(); // the payment date is set in the constructor
                payment.setId(nextId());
                payment.setRental(rental);
                payment.setAmount(amount);
                payment.setPaymentMethod(methodBox.getSelectedItem().toString());
                payment.setPaymentStatus("PAID");
                payments.add(payment);
                finish("Payment " + payment.getId() + " saved.");
            } else if (event.getSource() == updateButton) {
                Payment payment = getSelected();
                // The old amount goes back to the due before the new amount is checked
                double due = DashboardFrame.getDue(payment.getRental(), payments) + payment.getAmount();
                payment.setAmount(readAmount(due));
                payment.setPaymentMethod(methodBox.getSelectedItem().toString());
                finish("Payment updated.");
            } else if (event.getSource() == deleteButton) {
                Payment payment = getSelected();
                if (DashboardFrame.confirm(this, "Delete payment " + payment.getId() + "?")) {
                    payments.remove(payment);
                    finish("Payment deleted.");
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

    private double readAmount(double due) {
        double amount = DashboardFrame.readNumber(amountField.getText(), "Amount", 1, MAX_AMOUNT);
        DashboardFrame.check(amount <= due, "Amount is more than the due, which is "
                + DashboardFrame.money(due) + " taka.");
        return amount;
    }

    // Copy the selected payment into the form
    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
            Payment payment = getSelected();
            amountField.setText(DashboardFrame.money(payment.getAmount()));
            methodBox.setSelectedItem(payment.getPaymentMethod());
        }
    }

    private void refresh() {
        dueRentals.clear();
        rentalBox.removeAllItems();
        for (Rental rental : rentals) {
            double due = DashboardFrame.getDue(rental, payments);
            if (due > 0) {
                dueRentals.add(rental);
                rentalBox.addItem("Rental " + rental.getId() + ", due " + DashboardFrame.money(due));
            }
        }
        String word = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Payment payment : payments) {
            String customerName = DashboardFrame.getFullName(payment.getRental().getCustomer());
            String all = customerName + " " + payment.getPaymentMethod() + " " + payment.getPaymentStatus();
            if ((admin || payment.getRental().getCustomer() == user) && all.toLowerCase().contains(word)) {
                tableModel.addRow(new Object[]{payment.getId(), payment.getRental().getId(), customerName,
                        DashboardFrame.money(payment.getAmount()), payment.getPaymentMethod(),
                        payment.getPaymentStatus(), payment.getPaymentDate().format(formatter)});
            }
        }
    }

    private void clear() {
        table.clearSelection();
        amountField.setText("");
        methodBox.setSelectedIndex(0);
    }

    // The payment of the selected table row
    private Payment getSelected() {
        DashboardFrame.check(table.getSelectedRow() >= 0, "Select a row in the table first.");
        int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        for (Payment payment : payments) {
            if (payment.getId() == id) {
                return payment;
            }
        }
        throw new IllegalArgumentException("This record was not found.");
    }

    private int nextId() {
        int max = 0;
        for (Payment payment : payments) {
            max = Math.max(max, payment.getId());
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
