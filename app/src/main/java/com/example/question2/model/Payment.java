package com.example.question2.model;

public class Payment {
    public PaymentType type;
    public double amount;
    public String provider;
    public String transactionReference;

    public Payment(PaymentType type, double amount, String provider, String transactionReference) {

        this.type = type;
        this.amount = amount;
        this.provider = provider;
        this.transactionReference = transactionReference;
    }
}
