package com.hospital;
import com.hospital.ds.HospitalGraph;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HospitalGraphTest {
 @Test void traversesConnectedGraph(){HospitalGraph g=new HospitalGraph();g.addEdge("D1","P1");g.addEdge("D1","P2");assertEquals(3,g.bfs("D1").size());assertEquals(3,g.dfs("D1").size());}
}
