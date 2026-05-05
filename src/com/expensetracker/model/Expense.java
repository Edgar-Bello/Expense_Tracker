package com.expensetracker.model;

public class Expense extends Transaction {

    private Category category;

    public Expense(int id, double amount, String date, String description, Category category){
        super(id, amount, date, description);
        this.category = category;
    }

    //Here polymorphism is applied, it overrides abstract methods from the abstract class Transaction
    @Override
    public String getTransactionType(){ 
        return "Expense"; 
    }

    @Override
    public String getSummary(){
        return String.format("%s | %s | $%.2f", getDate(), getCategoryName(), getAmount());
    }

    public Category getCategory(){ 
        return category; 
    }

    public void setCategory(Category c){ 
        this.category = c; 
    }

    public String getCategoryName(){ //if null then unknow, if there is something then return the name of the category
        return category != null ? category.getName() : "Unknown";
    }
}
