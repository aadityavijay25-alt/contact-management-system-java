package ui;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import exception.InvalidContactException;
import model.Contact;
import storage.AutoSaveThread;
import storage.FileStorage;
import storage.Storable;

public class MainFrame extends JFrame {

    private final Storable storage = new FileStorage();
    private final ArrayList<Contact> contacts;
    private ArrayList<Contact> displayed;          

    private final JTextField nameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JTextField emailField = new JTextField(15);
    private final JComboBox<String> categoryBox =
            new JComboBox<>(new String[]{"Friend", "Family", "Work", "Other"});
    private final JTextField searchField = new JTextField(15);
    private final JLabel statusLabel = new JLabel();

    private DefaultTableModel tableModel;
    private JTable table;
    private final String[] columns = {"Name", "Phone", "Email", "Category"};   

    public MainFrame() {
        super("Contact Management System");
        contacts = storage.load();                 // deserialization 
        buildUI();
        refreshTable(contacts);

        new AutoSaveThread(contacts, storage).start();   // background thread

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {          // save when closing
            @Override
            public void windowClosing(WindowEvent e) {
                synchronized (contacts) {
                    storage.save(contacts);
                }
            }
        });
        setSize(700, 500);
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        // TOP: input fields (GridLayout)
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Contact Details"));
        inputPanel.add(new JLabel("Name:"));     inputPanel.add(nameField);
        inputPanel.add(new JLabel("Phone:"));    inputPanel.add(phoneField);
        inputPanel.add(new JLabel("Email:"));    inputPanel.add(emailField);
        inputPanel.add(new JLabel("Category:")); inputPanel.add(categoryBox);
        add(inputPanel, BorderLayout.NORTH);

        // CENTER: table inside scroll pane
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(new RowSelectListener());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // BOTTOM: buttons, search, status (FlowLayout)
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton saveBtn = new JButton("Save");
        addBtn.addActionListener(new AddListener());
        updateBtn.addActionListener(new UpdateListener());
        deleteBtn.addActionListener(new DeleteListener());
        saveBtn.addActionListener(new SaveListener());
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(saveBtn);

        JPanel searchPanel = new JPanel(new FlowLayout());
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        searchBtn.addActionListener(new SearchListener());
        showAllBtn.addActionListener(new ShowAllListener());
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);
        searchPanel.add(statusLabel);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(buttonPanel);
        bottom.add(searchPanel);
        add(bottom, BorderLayout.SOUTH);
    }

    // -- helper methods --

    private void refreshTable(ArrayList<Contact> source) {
        displayed = new ArrayList<>(source);
        tableModel.setRowCount(0);
        for (Contact c : displayed) {
            tableModel.addRow(new Object[]{
                    c.getName(), c.getPhone(), c.getEmail(), c.getCategory()});
        }
        // wrapper class: Integer converts the number to text
        statusLabel.setText("Total: " + Integer.valueOf(contacts.size()));
    }

    private void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        categoryBox.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(MainFrame.this, msg);
    }

    private void checkDuplicate(String phone, Contact ignore) throws InvalidContactException {
        for (Contact c : contacts) {
            if (c != ignore && c.getPhone().equals(phone)) {
                throw new InvalidContactException("A contact with this phone already exists");
            }
        }
    }

    //-- inner classes for event handling --

    class AddListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                Contact.validate(name, phone);                 // may throw
                synchronized (contacts) {
                    checkDuplicate(phone, null);               // may throw
                    contacts.add(new Contact(name, phone, emailField.getText().trim(),
                            (String) categoryBox.getSelectedItem()));
                }
                searchField.setText("");
                refreshTable(contacts);
                clearFields();
            } catch (InvalidContactException ex) {
                showMessage(ex.getMessage());
            } finally {
                statusLabel.setText("Total: " + contacts.size());
            }
        }
    }

    class UpdateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) {
                showMessage("Select a contact in the table first");
                return;
            }
            try {
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                Contact.validate(name, phone);
                Contact c = displayed.get(row);
                synchronized (contacts) {
                    checkDuplicate(phone, c);
                    c.setName(name);
                    c.setPhone(phone);
                    c.setEmail(emailField.getText().trim());
                    c.setCategory((String) categoryBox.getSelectedItem());
                }
                searchField.setText("");
                refreshTable(contacts);
                clearFields();
            } catch (InvalidContactException ex) {
                showMessage(ex.getMessage());
            }
        }
    }

    class DeleteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) {
                showMessage("Select a contact in the table first");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(MainFrame.this,
                    "Delete this contact?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                synchronized (contacts) {
                    contacts.remove(displayed.get(row));
                }
                refreshTable(contacts);
                clearFields();
            }
        }
    }

    class SearchListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String key = searchField.getText().trim().toLowerCase();
            ArrayList<Contact> result = new ArrayList<>();
            for (Contact c : contacts) {
                if (c.getName().toLowerCase().contains(key)
                        || c.getPhone().contains(key)
                        || c.getEmail().toLowerCase().contains(key)) {
                    result.add(c);
                }
            }
            refreshTable(result);
        }
    }

    class ShowAllListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            searchField.setText("");
            refreshTable(contacts);
        }
    }

    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            synchronized (contacts) {
                storage.save(contacts);
            }
            showMessage("Contacts saved to file");
        }
    }

    class RowSelectListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < displayed.size()) {
                Contact c = displayed.get(row);
                nameField.setText(c.getName());
                phoneField.setText(c.getPhone());
                emailField.setText(c.getEmail());
                categoryBox.setSelectedItem(c.getCategory());
            }
        }
    }
}