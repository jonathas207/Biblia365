package br.com.biblia365.agenda;

import java.util.*;
/** Display-only formatting; never modifies the canonical verse set. */
final class WidgetReferences {
 static final String[] ABBR={"Gn","Êx","Lv","Nm","Dt","Js","Jz","Rt","1Sm","2Sm","1Rs","2Rs","1Cr","2Cr","Ed","Ne","Et","Jó","Sl","Pv","Ec","Ct","Is","Jr","Lm","Ez","Dn","Os","Jl","Am","Ob","Jn","Mq","Na","Hc","Sf","Ag","Zc","Ml","Mt","Mc","Lc","Jo","At","Rm","1Co","2Co","Gl","Ef","Fp","Cl","1Ts","2Ts","1Tm","2Tm","Tt","Fm","Hb","Tg","1Pe","2Pe","1Jo","2Jo","3Jo","Jd","Ap"};
 static String point(int v,boolean abbreviated){String[] names=abbreviated?ABBR:ReadingEngine.NAMES;return names[ReadingEngine.BOOK[v]]+" "+ReadingEngine.CH[v]+":"+ReadingEngine.VER[v];}
 static String range(int a,int z,boolean abbreviated){
  if(a==z)return point(a,abbreviated);
  boolean full=ReadingEngine.VER[a]==1&&(z+1==ReadingEngine.TOTAL||ReadingEngine.VER[z+1]==1);if(full){String[] names=abbreviated?ABBR:ReadingEngine.NAMES;String start=names[ReadingEngine.BOOK[a]]+" "+ReadingEngine.CH[a];if(ReadingEngine.BOOK[a]!=ReadingEngine.BOOK[z])return start+"–"+names[ReadingEngine.BOOK[z]]+" "+ReadingEngine.CH[z];return ReadingEngine.CH[a]==ReadingEngine.CH[z]?start:start+"–"+ReadingEngine.CH[z];}
  if(ReadingEngine.BOOK[a]!=ReadingEngine.BOOK[z])return point(a,abbreviated)+"–"+point(z,abbreviated);
  if(ReadingEngine.CH[a]==ReadingEngine.CH[z])return point(a,abbreviated)+"–"+ReadingEngine.VER[z];
  return point(a,abbreviated)+"–"+ReadingEngine.CH[z]+":"+ReadingEngine.VER[z];
 }
 static List<String> parts(BitSet bits,boolean abbreviated){
  ArrayList<String> parts=new ArrayList<>();for(int a=bits.nextSetBit(0);a>=0;){int z=bits.nextClearBit(a)-1;parts.add(range(a,z,abbreviated));a=bits.nextSetBit(z+1);}return parts;
 }
 static String join(List<String> parts,boolean lines){return String.join(lines?"\n":" · ",parts);}
 static List<String> chunks(List<String> parts,boolean lines,java.util.function.Predicate<String> fits){
  ArrayList<String> out=new ArrayList<>();String current="",separator=lines?"\n":" · ";
  for(String part:parts){String next=current.isEmpty()?part:current+separator+part;if(!current.isEmpty()&&!fits.test(next)){out.add(current);current=part;}else current=next;}
  if(!current.isEmpty())out.add(current);return out;
 }
}
