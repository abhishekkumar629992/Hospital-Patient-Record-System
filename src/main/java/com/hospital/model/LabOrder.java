package com.hospital.model;
public class LabOrder {
 public String id,patientId,testName,result="",status="PENDING";
 public LabOrder() {}
 public LabOrder(String id,String patientId,String testName){this.id=id;this.patientId=patientId;this.testName=testName;}
 public String toString(){return id+" | "+patientId+" | "+testName+" | "+status+" | "+result;}
}
