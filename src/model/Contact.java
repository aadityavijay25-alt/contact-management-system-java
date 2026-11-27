package model;

import exception.InvalidContactException;

public class Contact extends Person {

    private static final long serialVersionUID = 1L;

    private String phone;
    private String email;
    private String category;

    public Contact(String name, String phone, String email, String category) {
        super(name);         
        this.phone = phone;
        this.email = email;
        this.category = category;
    }

    public String getPhone() {
        return phone;
    }
    public String getEmail() {
        return email;
    }
    public String getCategory() {
        return category;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String getDetails() {
        return name + " | " + phone + " | " + email + " | " + category;
    }

    public static void validate(String name, String phone) throws InvalidContactException {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidContactException("Name cannot be empty");
        }

        if (phone == null || !phone.matches("\\d{10}")) {
            throw new InvalidContactException("Phone must be exactly 10 digits");
        }
    }
}