package com.hospital.model;
public class Payment {
 public String patientId,date; public double amount;
 public Payment() {}
 public Payment(String patientId,double amount,String date){this.patientId=patientId;this.amount=amount;this.date=date;}
}
