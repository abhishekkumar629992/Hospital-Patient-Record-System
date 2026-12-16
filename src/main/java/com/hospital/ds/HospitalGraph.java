package com.hospital.ds;
import java.util.*;
public class HospitalGraph {
 private final Map<String,Set<String>> edges=new HashMap<>();
 public void addVertex(String v){edges.computeIfAbsent(v,k->new HashSet<>());}
 public void addEdge(String a,String b){addVertex(a);addVertex(b);edges.get(a).add(b);edges.get(b).add(a);}
 public int vertexCount(){return edges.size();}
 public List<String> bfs(String start){List<String> out=new ArrayList<>();if(!edges.containsKey(start))return out;Set<String> seen=new HashSet<>();Queue<String> q=new ArrayDeque<>();q.add(start);seen.add(start);while(!q.isEmpty()){String v=q.remove();out.add(v);for(String n:edges.get(v))if(seen.add(n))q.add(n);}return out;}
 public List<String> dfs(String start){List<String> out=new ArrayList<>();dfsVisit(start,new HashSet<>(),out);return out;}
 private void dfsVisit(String v,Set<String> seen,List<String> out){if(!edges.containsKey(v)||!seen.add(v))return;out.add(v);for(String n:edges.get(v))dfsVisit(n,seen,out);}
}
