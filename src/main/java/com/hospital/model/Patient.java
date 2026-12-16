package com.hospital.model;
public class Patient {
 public String id,name,phone,age,gender,address;
 public Patient() {}
 public Patient(String id,String name,String phone,String age,String gender,String address){this.id=id;this.name=name;this.phone=phone;this.age=age;this.gender=gender;this.address=address;}
 public String toString(){return id+" | "+name+" | "+phone+" | "+age+" | "+gender;}
}
