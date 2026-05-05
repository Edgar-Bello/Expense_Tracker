package com.expensetracker.model;

/**
 * Abstract base class for all financial transactions.
 * OOP: Abstraction + Inheritance anchor.
 */
public abstract class Transaction{

    private int id;
    private double amount;
    private String date;        // format: YYYY-MM-DD
    private String description;

    public Transaction(int id, double amount, String date, String description){
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    // OOP: Polymorphism — subclasses must implement these
    public abstract String getTransactionType();
    public abstract String getSummary();

    // OOP: Encapsulation — private fields, public getters/setters
    public int getId(){ 
        return id; 
    }

    public void setId(int id){ 
        this.id = id; 
    }

    public double getAmount(){ 
        return amount; 
    }

    public void setAmount(double a){ 
        this.amount = a; 
    }

    public String getDate(){ 
        return date; 
    }

    public void setDate(String d){ 
        this.date = d; 
    }
    
    public String getDescription(){ 
        return description;
    }

    public void setDescription(String d){ 
        this.description = d; 
    }

    @Override
    public String toString(){
        return String.format("[%s] $%.2f on %s", getTransactionType(), amount, date);
    }
}
