package com.hospital.model;
public class Doctor {
 public String id,name,specialization,phone;
 public Doctor() {}
 public Doctor(String id,String name,String specialization,String phone){this.id=id;this.name=name;this.specialization=specialization;this.phone=phone;}
 public String toString(){return id+" | "+name+" | "+specialization+" | "+phone;}
}
