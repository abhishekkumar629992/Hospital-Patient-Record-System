package com.hospital.ds;
import java.util.*;
public class EmergencyQueue {
 public record EmergencyCase(String patientId,String description,int severity,long order) {}
 private long sequence=0;
 private final PriorityQueue<EmergencyCase> queue=new PriorityQueue<>(
  Comparator.comparingInt(EmergencyCase::severity).reversed().thenComparingLong(EmergencyCase::order));
 public void add(String patientId,String description,int severity){if(severity<1||severity>5)throw new IllegalArgumentException("Severity must be 1-5");queue.add(new EmergencyCase(patientId,description,severity,sequence++));}
 public EmergencyCase next(){return queue.poll();}
 public int size(){return queue.size();}
}
