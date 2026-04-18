package com.example.expense_splitter;

import java.io.Serializable;

public class Transaction implements Serializable {
    public String payer;
    public double amount;
    public String onWhom;
    public String description;
    public String date;

    public Transaction(String payer, double amount, String onWhom, String description, String date) {
        this.payer = payer;
        this.amount = amount;
        this.onWhom = onWhom;
        this.description = description;
        this.date = date;
    }
}