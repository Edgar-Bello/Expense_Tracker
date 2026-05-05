package com.expensetracker.model;

/**
 * Represents an expense category.
 * OOP: Encapsulation.
 */
public class Category {

    private int id;
    private String name;

    public Category(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId(){ 
        return id; 
    }

    public void setId(int id){ 
        this.id = id; 
    }

    public String getName(){ 
        return name;
    }
    public void setName(String n){ 
        this.name = n; 
    }

    @Override //It overrides the default toString method to return the name, useful for the UI (JComboBox)
    public String toString() { 
        return name; 
    }
}
