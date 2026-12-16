package com.hospital.ds;
import java.util.*;
public class UndoRedo {
 public interface Command {void execute(); void undo();}
 private final Deque<Command> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
 public void execute(Command c){c.execute();undo.push(c);redo.clear();}
 public boolean undo(){if(undo.isEmpty())return false;Command c=undo.pop();c.undo();redo.push(c);return true;}
 public boolean redo(){if(redo.isEmpty())return false;Command c=redo.pop();c.execute();undo.push(c);return true;}
}
