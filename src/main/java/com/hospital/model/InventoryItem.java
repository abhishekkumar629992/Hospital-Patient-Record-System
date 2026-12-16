package com.hospital.model;
public class InventoryItem {
 public String id,name,expiry; public int quantity;
 public InventoryItem() {}
 public InventoryItem(String id,String name,int quantity,String expiry){this.id=id;this.name=name;this.quantity=quantity;this.expiry=expiry;}
 public String toString(){return id+" | "+name+" | qty="+quantity+" | expiry="+expiry;}
}
