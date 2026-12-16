package com.hospital.model;
public class Bed {
 public String id,ward,patientId=""; public boolean occupied;
 public Bed() {}
 public Bed(String id,String ward){this.id=id;this.ward=ward;}
 public String toString(){return id+" | "+ward+" | "+(occupied?"OCCUPIED "+patientId:"AVAILABLE");}
}
