package org.example;

public class Faculty {
    private int ID;
    private String firstName;
    private String lastName;
    private String department;

    public Faculty(int ID, String firstName, String lastName, String department) {
        this.ID = ID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
    }

    public int getID() {
        return ID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        return ID + " - " + firstName + " " + lastName + " - " + department;
    }
}