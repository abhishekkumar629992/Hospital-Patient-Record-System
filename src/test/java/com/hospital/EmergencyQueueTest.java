package com.hospital;
import com.hospital.ds.EmergencyQueue;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EmergencyQueueTest {
 @Test void severeCaseIsDequeuedFirst(){EmergencyQueue q=new EmergencyQueue();q.add("P1","routine",1);q.add("P2","critical",5);assertEquals("P2",q.next().patientId());}
}
