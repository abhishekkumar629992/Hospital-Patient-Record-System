package com.hospital.model;
public class MedicalNote {
 public String id,patientId,doctorId,date,note;
 public MedicalNote() {}
 public MedicalNote(String id,String patientId,String doctorId,String date,String note){this.id=id;this.patientId=patientId;this.doctorId=doctorId;this.date=date;this.note=note;}
}
