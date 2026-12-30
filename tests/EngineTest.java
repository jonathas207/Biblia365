package br.com.biblia365.agenda;
import java.time.*;
import java.util.*;
public class EngineTest {
static void check(boolean x,String msg){if(!x)throw new AssertionError(msg);}
static void verify(ReadingEngine.Schedule p){BitSet union=new BitSet();int n=0;for(ReadingEngine.Row r:p.rows.values()){BitSet overlap=(BitSet)union.clone();overlap.and(r.verses);check(overlap.isEmpty(),"overlap");union.or(r.verses);n+=r.n();}check(union.equals(ReadingEngine.selection(p.books))&&n==p.total(),"coverage");}
public static void main(String[] args){
for(int year:new int[]{2027,2028}){LocalDate a=LocalDate.of(year,1,1),z=LocalDate.of(year,12,31);ReadingEngine.Schedule p=ReadingEngine.generate(ReadingEngine.books(0,66),a,z,true);verify(p);check(p.rows.size()==a.lengthOfYear(),"days");int[] range=ReadingEngine.pendingRange(p,a);check(range[1]-range[0]<=1,"balance");check(p.rows.firstEntry().getValue().ref().equals("Gênesis 1:1–4:5"),"first");
p.rows.get(a).done=true;p.rows.get(a.plusDays(20)).done=true;BitSet before=p.read();ReadingEngine.Schedule q=ReadingEngine.redistribute(p,a.plusDays(10),z);verify(q);check(q.read().equals(before),"read preserved");check(q.rows.get(a.plusDays(20)).done,"future preserved");range=ReadingEngine.pendingRange(q,a.plusDays(10));check(range[1]-range[0]<=1,"redistribution balance");q.rows.get(a.plusDays(10)).done=true;ReadingEngine.Schedule again=ReadingEngine.redistribute(q,a.plusDays(14),z);verify(again);check(again.read().equals(q.read()),"repeat");}
BitSet chosen=new BitSet();chosen.set(2);chosen.set(57);LocalDate a=LocalDate.of(2027,1,1);ReadingEngine.Schedule p=ReadingEngine.generate(chosen,a,a.plusDays(13),false);verify(p);check(p.total()==1162,"selected verses");check(p.rows.values().stream().anyMatch(r->r.ref().contains(";")),"gap references");
ReadingEngine.Schedule q=ReadingEngine.redistribute(p,a.plusDays(20),a.plusDays(29));verify(q);check(q.rows.size()==10,"extended end");
boolean rejected=false;try{ReadingEngine.generate(chosen,a,a.plusDays(1162),false);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"invalid days");
check(ReadingEngine.decode(ReadingEngine.encode(chosen)).equals(chosen),"encoding");
System.out.println("Engine tests OK: canon, leap, selection, redistribution, progress, date extension, gaps.");
}
}
