package com.hospital.web;

import com.hospital.model.*;
import com.hospital.storage.JsonStore;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.zip.*;

@RestController
@RequestMapping("/api")
public class HospitalApi {
 private final JsonStore store = new JsonStore(Path.of("data"));
 private static final Map<String,Class<?>> TYPES=Map.of(
  "patients",Patient.class,"doctors",Doctor.class,"appointments",Appointment.class,
  "notes",MedicalNote.class,"inventory",InventoryItem.class,"beds",Bed.class,
  "labs",LabOrder.class,"payments",Payment.class);
 private String file(String key){if(!TYPES.containsKey(key))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Unknown resource");return key+".json";}
 @SuppressWarnings({"unchecked","rawtypes"})
 private List<Object> read(String key){return (List)store.read(file(key),(Class)TYPES.get(key));}
 @PostMapping("/login") public Map<String,String> login(@RequestBody Map<String,String> body){
  Map<String,String> users=Map.of("admin","admin123","doctor","doctor123","reception","reception123","pharmacy","pharmacy123","lab","lab123");
  String u=body.getOrDefault("username",""),p=body.getOrDefault("password","");
  if(!Objects.equals(users.get(u),p))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid demo credentials");
  String role=switch(u){case "admin"->"ADMIN";case "doctor"->"DOCTOR";case "reception"->"RECEPTIONIST";case "pharmacy"->"PHARMACIST";default->"LAB";};
  return Map.of("username",u,"role",role);
 }
 @GetMapping("/{resource}") public List<Object> list(@PathVariable String resource){return read(resource);}
 @PostMapping("/{resource}") public Object create(@PathVariable String resource,@RequestBody Map<String,Object> body){
  List<Object> rows=read(resource); Class<?> type=TYPES.get(resource);
  try{
   if(type==Payment.class){body.putIfAbsent("date",LocalDate.now().toString());}
   else body.putIfAbsent("id",UUID.randomUUID().toString().substring(0,8));
   Object item=new com.fasterxml.jackson.databind.ObjectMapper().convertValue(body,type);
   if(type==Appointment.class){String pid=((Appointment)item).patientId,did=((Appointment)item).doctorId;
    if(read("patients").stream().noneMatch(x->Objects.equals(((Patient)x).id,pid))||read("doctors").stream().noneMatch(x->Objects.equals(((Doctor)x).id,did)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Patient or doctor not found");}
   if(type==Bed.class)((Bed)item).occupied=false;
   rows.add(item);store.write(file(resource),rows);return item;
  }catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage());}
 }
 @PutMapping("/{resource}/{id}") public Object update(@PathVariable String resource,@PathVariable String id,@RequestBody Map<String,Object> body){
  if(resource.equals("payments"))throw new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED,"Payments are append-only");
  List<Object> rows=read(resource);Object found=rows.stream().filter(x->Objects.equals(id,getId(x))).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  try{for(var e:body.entrySet()){var f=found.getClass().getField(e.getKey());f.set(found,e.getValue());}store.write(file(resource),rows);return found;}
  catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid field: "+e.getMessage());}
 }
 @DeleteMapping("/{resource}/{id}") public ResponseEntity<Void> delete(@PathVariable String resource,@PathVariable String id){
  List<Object> rows=read(resource);boolean changed=rows.removeIf(x->Objects.equals(id,getId(x)));
  if(!changed)throw new ResponseStatusException(HttpStatus.NOT_FOUND);store.write(file(resource),rows);return ResponseEntity.noContent().build();
 }
 private String getId(Object x){try{return String.valueOf(x.getClass().getField("id").get(x));}catch(Exception e){return "";}}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){
  List<Object> patients=read("patients"),doctors=read("doctors"),appointments=read("appointments"),beds=read("beds"),labs=read("labs"),payments=read("payments");
  long occupied=beds.stream().filter(x->((Bed)x).occupied).count();
  long pending=labs.stream().filter(x->"PENDING".equals(((LabOrder)x).status)).count();
  double total=payments.stream().mapToDouble(x->((Payment)x).amount).sum();
  return Map.of("patients",patients.size(),"doctors",doctors.size(),"appointments",appointments.size(),"beds",beds.size(),"occupiedBeds",occupied,"pendingLabs",pending,"payments",total);
 }
 @GetMapping(value="/export/patients.csv",produces="text/csv") public String export(){
  StringBuilder b=new StringBuilder("id,name,phone,age,gender,address\\n");
  for(Object x:read("patients")){Patient p=(Patient)x;b.append(csv(p.id)).append(',').append(csv(p.name)).append(',').append(csv(p.phone)).append(',').append(csv(p.age)).append(',').append(csv(p.gender)).append(',').append(csv(p.address)).append("\\n");}
  return b.toString();
 }
 private String csv(String s){return "\""+(s==null?"":s.replace("\"","\"\""))+"\"";}
 @PostMapping("/backup") public Map<String,String> backup() throws Exception{
  Path dir=Path.of("data");Files.createDirectories(dir);Path target=Path.of("hospital-backup.zip");
  try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(target));var files=Files.list(dir)){
   for(Path f:files.filter(Files::isRegularFile).toList()){out.putNextEntry(new ZipEntry(f.getFileName().toString()));Files.copy(f,out);out.closeEntry();}
  }return Map.of("message","Backup created","file",target.toAbsolutePath().toString());
 }
}
