package br.com.biblia365.agenda;
import java.util.*;
public class WidgetReferencesTest {
 static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
 public static void main(String[] args){
  check(WidgetReferences.ABBR.length==66,"66 abbreviations");check(new HashSet<>(Arrays.asList(WidgetReferences.ABBR)).size()==66,"unique abbreviations");
  for(int i=0;i<66;i++){int first=ReadingEngine.START[i];check(WidgetReferences.range(first,first,true).equals(WidgetReferences.ABBR[i]+" 1:1"),"book "+i);}
  check(WidgetReferences.range(0,5,true).equals("Gn 1:1–6"),"same chapter");
  check(WidgetReferences.range(30,32,true).equals("Gn 1:31–2:2"),"chapter transition");
  int ex=ReadingEngine.START[1];check(WidgetReferences.range(ex-1,ex,true).equals("Gn 50:26–Êx 1:1"),"book transition");
  BitSet bits=new BitSet();for(int i=0;i<66;i++)bits.set(ReadingEngine.START[i]);
  for(boolean abbreviated:new boolean[]{false,true}){List<String> p=WidgetReferences.parts(bits,abbreviated);check(p.size()==66,"all segments");for(boolean lines:new boolean[]{false,true}){String sep=lines?"\n":" · ";List<String> chunks=WidgetReferences.chunks(p,lines,x->x.length()<=45);check(String.join(sep,chunks).equals(WidgetReferences.join(p,lines)),"lossless scrolling");check(!String.join(sep,chunks).contains("trecho(s)"),"no truncation");}}
  BitSet original=(BitSet)bits.clone();WidgetReferences.parts(bits,true);check(bits.equals(original),"no modification of verse set");
  check(WidgetReferences.parts(new BitSet(),true).isEmpty(),"empty");
  System.out.println("Widget reference tests OK: 66 books, ranges, complete references and lossless chunking.");
 }
}
