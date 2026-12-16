package com.hospital.storage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.nio.file.*;
import java.util.*;
public class JsonStore {
 private final Path dir; private final ObjectMapper mapper=new ObjectMapper();
 public JsonStore(Path dir){this.dir=dir;try{Files.createDirectories(dir);}catch(Exception e){throw new RuntimeException(e);}}
 public <T> List<T> read(String file,Class<T> type){Path p=dir.resolve(file);if(!Files.exists(p))return new ArrayList<>();try{return mapper.readValue(p.toFile(),TypeFactory.defaultInstance().constructCollectionType(List.class,type));}catch(Exception e){throw new IllegalStateException("Read failed: "+e.getMessage(),e);}}
 public void write(String file,Object data){try{Path target=dir.resolve(file),tmp=dir.resolve(file+".tmp");mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(),data);try{Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING);}}catch(Exception e){throw new IllegalStateException("Write failed: "+e.getMessage(),e);}}
}
