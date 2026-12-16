package com.hospital.model;
public class Appointment {
 public String id,patientId,doctorId,dateTime,status;
 public Appointment() {}
 public Appointment(String id,String patientId,String doctorId,String dateTime,String status){this.id=id;this.patientId=patientId;this.doctorId=doctorId;this.dateTime=dateTime;this.status=status;}
 public String toString(){return id+" | patient="+patientId+" | doctor="+doctorId+" | "+dateTime+" | "+status;}
}
