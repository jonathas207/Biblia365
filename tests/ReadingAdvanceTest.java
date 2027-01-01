package br.com.biblia365.agenda;
import java.time.*;
import java.util.*;
public class ReadingAdvanceTest {
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void verify(ReadingEngine.Schedule p){BitSet seen=(BitSet)p.advanced.clone();for(ReadingEngine.Row row:p.rows.values()){check(!seen.intersects(row.verses),"no overlap");seen.or(row.verses);}check(seen.equals(ReadingEngine.selection(p.books)),"full coverage");}
 static void fail(Runnable action){try{action.run();throw new AssertionError("must reject");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args){
  LocalDate a=LocalDate.of(2027,1,1),z=a.plusDays(364);BitSet all=ReadingEngine.books(0,66);
  for(int mode=0;mode<4;mode++){int[] labels=new int[66];for(int i=0;i<66;i++)labels[i]=i%3;ReadingEngine.Schedule p=ReadingEngine.generate(all,a,z,true,ReadingEngine.groups(all,mode,labels));p.rows.get(a).done=true;p.rows.get(a.plusDays(7)).done=true;BitSet before=p.read();int count=180;
   BitSet add=ReadingAdvance.byCount(p,-1,count);check(add.cardinality()==count&&!add.intersects(before),"exact additional");
   ReadingEngine.Schedule q=ReadingAdvance.apply(p,add,a,z);verify(q);check(q.completed()==p.completed()+count,"progress");check(q.advanced.equals(add),"separate additional");check(q.rows.get(a).done&&q.rows.get(a.plusDays(7)).done,"completed dates preserved");check(q.groups.equals(p.groups)&&q.end.equals(z),"pattern and date");check(p.advanced.isEmpty()&&p.read().equals(before),"preview immutable");EngineTest.checkGroups(q,a);
   BitSet next=ReadingAdvance.byCount(q,0,3);ReadingEngine.Schedule r=ReadingAdvance.apply(q,next,a,z);verify(r);check(r.completed()==q.completed()+3,"repeated advance");check(!next.intersects(add),"no double count");check(r.advanced.cardinality()==count+3,"accumulated");EngineTest.checkGroups(r,a);
   ReadingEngine.Schedule s=ReadingEngine.redistribute(r,a.plusDays(12),z);verify(s);check(s.read().equals(r.read())&&s.advanced.equals(r.advanced),"redistribute retains extras");EngineTest.checkGroups(s,a.plusDays(12));
   fail(()->ReadingAdvance.apply(q,add,a,z));fail(()->ReadingAdvance.byCount(p,-1,0));fail(()->ReadingAdvance.byCount(p,-1,p.total()));
   ReadingEngine.Schedule full=ReadingAdvance.apply(s,ReadingAdvance.pending(s),a.plusDays(12),z);verify(full);check(full.completed()==full.total(),"complete");
  }
  BitSet selected=new BitSet();selected.set(2);selected.set(57);ReadingEngine.Schedule p=ReadingEngine.generate(selected,a,a.plusDays(30),false,ReadingEngine.groups(selected,2,new int[66]));
  BitSet extra=ReadingAdvance.through(p,57,1,5);check(extra.cardinality()==5&&extra.nextSetBit(0)==ReadingEngine.START[57],"reference only chosen group");ReadingEngine.Schedule q=ReadingAdvance.apply(p,extra,a,p.end);verify(q);fail(()->ReadingAdvance.through(q,57,1,5));fail(()->ReadingAdvance.through(p,0,1,5));fail(()->ReadingAdvance.through(p,57,99,1));
  check(ReadingEngine.decode(ReadingEngine.encode(q.advanced)).equals(q.advanced),"backup field roundtrip");
  BitSet single=new BitSet();single.set(62);ReadingEngine.Schedule small=ReadingEngine.generate(single,a,a.plusDays(12),false);ReadingEngine.Schedule last=ReadingAdvance.apply(small,ReadingAdvance.pending(small),a.plusDays(15),small.end);verify(last);check(last.completed()==last.total()&&last.end.equals(small.end),"finished after end");
  System.out.println("Advance tests OK: exact counts, references, all modes, progress, no overlap, repeated advance, further redistribution and completed plan.");
 }
}
