package br.com.biblia365.agenda;
import java.time.*;
import java.util.*;
/** Adaptive planner; completed verses are never inferred from migrated gaps. */
final class AdaptiveEngine {
 static final String[] UNITS={"Capítulos completos","Perícopes e seções","Capítulos e seções combinados","Quantidade uniforme de versículos"};
 static final int DEFAULT=2;
 static ReadingEngine.Schedule create(BitSet books,LocalDate start,LocalDate end,boolean annual,List<BitSet> groups,int unit){
  ReadingEngine.validateGroups(books,groups);ReadingEngine.countDays(start,end);ReadingEngine.Schedule p=new ReadingEngine.Schedule(UUID.randomUUID().toString(),books,start,end,annual);p.groups=ReadingEngine.copyGroups(groups);p.adaptive=true;p.unit=unit;return plan(p,start);
 }
 static ReadingEngine.Schedule copy(ReadingEngine.Schedule p){
  ReadingEngine.Schedule q=new ReadingEngine.Schedule(p.id,p.books,p.start,p.end,p.annual);ReadingEngine.copyMeta(p,q);q.revision=p.revision;q.adaptive=p.adaptive;q.unit=p.unit;q.plannedFrom=p.plannedFrom;q.lastLogged=p.lastLogged;q.undoPrevious=p.undoPrevious;q.advanced=(BitSet)p.advanced.clone();q.lastAdded=(BitSet)p.lastAdded.clone();q.daySuggestion=(BitSet)p.daySuggestion.clone();
  for(Map.Entry<LocalDate,BitSet> x:p.history.entrySet())q.history.put(x.getKey(),(BitSet)x.getValue().clone());for(ReadingEngine.Row r:p.rows.values())q.rows.put(r.date,new ReadingEngine.Row(r.date,r.verses,r.done));return q;
 }
 static ReadingEngine.Schedule migrate(ReadingEngine.Schedule old,LocalDate today){
  if(old.adaptive)return old;ReadingEngine.Schedule p=copy(old);p.adaptive=true;p.unit=DEFAULT;p.advanced=old.read();
  for(ReadingEngine.Row r:old.rows.values())if(r.done){p.history.put(r.date,(BitSet)r.verses.clone());if(!r.date.isAfter(today)&&(p.lastLogged==null||r.date.isAfter(p.lastLogged)))p.lastLogged=r.date;}
  return plan(p,today);
 }
 static LocalDate from(ReadingEngine.Schedule p,LocalDate today){
  LocalDate f=today.isBefore(p.start)?p.start:today;if(today.equals(p.lastLogged)&&!today.isBefore(p.start)&&today.isBefore(p.end))f=today.plusDays(1);return f.isAfter(p.end)?p.end:f;
 }
 static ReadingEngine.Schedule plan(ReadingEngine.Schedule old,LocalDate today){
  ReadingEngine.Schedule p=copy(old);p.rows.clear();p.plannedFrom=from(p,today);p.revision++;
  BitSet pending=ReadingEngine.selection(p.books);pending.andNot(p.advanced);if(pending.isEmpty())return p;
  int days=ReadingEngine.countDays(p.plannedFrom,p.end);ArrayList<LocalDate> dates=new ArrayList<>();for(int i=0;i<days;i++)dates.add(p.plannedFrom.plusDays(i));
  if(p.unit==3){ReadingEngine.assignGroups(p.rows,pending,dates,p.groups);return p;}
  allocate(p,pending,dates);return p;
 }
 static boolean chapterStart(int v){return ReadingEngine.VER[v]==1;}
 static int chapterEnd(int v){int i=v;while(i+1<ReadingEngine.TOTAL&&!chapterStart(i+1))i++;return i;}
 static ArrayList<BitSet> units(BitSet pending,int mode,double mean){
  ArrayList<BitSet> out=new ArrayList<>();BitSet current=new BitSet();int prev=-2;
  for(int v=pending.nextSetBit(0);v>=0;v=pending.nextSetBit(v+1)){
   boolean section=SectionIndex.cut(v)&&(mode==1||(mode==2&&chapterEnd(v)-v+ReadingEngine.VER[v]>mean*1.35));
   // Natural boundaries only, except a gap already read or an actual partial-chapter stopping point.
   if(!current.isEmpty()&&(v!=prev+1||chapterStart(v)||section)){out.add(current);current=new BitSet();}
   current.set(v);prev=v;
  }
  if(!current.isEmpty())out.add(current);return out;
 }
 static void allocate(ReadingEngine.Schedule p,BitSet pending,List<LocalDate> dates){
  int n=dates.size(),k=p.groups.size();int[] totals=new int[n];ArrayList<ArrayList<BitSet>> lists=new ArrayList<>();ArrayList<int[]> prefixes=new ArrayList<>(),bounds=new ArrayList<>();
  for(BitSet group:p.groups){BitSet bits=ReadingEngine.selection(group);bits.and(pending);ArrayList<BitSet> us=units(bits,p.unit,(double)bits.cardinality()/n);lists.add(us);int m=us.size();int[] pre=new int[m+1];for(int j=0;j<m;j++)pre[j+1]=pre[j]+us.get(j).cardinality();prefixes.add(pre);int[] cut=new int[n+1];cut[n]=m;boolean every=m>=n;
   for(int d=1;d<n;d++){int lo=cut[d-1]+(every?1:0),hi=m-(every?n-d:0);double target=(double)pre[m]*d/n;int pos=Arrays.binarySearch(pre,lo,hi+1,(int)Math.round(target));if(pos<0)pos=-pos-1;pos=Math.min(hi,Math.max(lo,pos));if(pos>lo&&Math.abs(pre[pos-1]-target)<=Math.abs(pre[pos]-target))pos--;cut[d]=pos;}
   bounds.add(cut);for(int d=0;d<n;d++)totals[d]+=pre[cut[d+1]]-pre[cut[d]];
  }
  // Local optimization of adjacent boundaries: minimize global daily variance and preserve proportionality.
  for(int pass=0;pass<6;pass++)for(int g=0;g<k;g++){int[] pre=prefixes.get(g),cut=bounds.get(g);int m=pre.length-1,min=m>=n?1:0;
   for(int step=1;step<n;step++){int d=pass%2==0?step:n-step;int old=cut[d],lo=cut[d-1]+min,hi=cut[d+1]-min;
    double best=0;int chosen=old;for(int v=old-1;v<=old+1;v++){if(v<lo||v>hi||v==old)continue;int delta=pre[v]-pre[old],left=pre[old]-pre[cut[d-1]],right=pre[cut[d+1]]-pre[old];double cost=2.0*delta*(totals[d-1]-totals[d]+delta)+0.35*2.0*delta*(left-right+delta);if(cost<best){best=cost;chosen=v;}}
    if(chosen!=old){int delta=pre[chosen]-pre[old];cut[d]=chosen;totals[d-1]+=delta;totals[d]-=delta;}
   }
  }
  BitSet[] daily=new BitSet[n];for(int d=0;d<n;d++)daily[d]=new BitSet();for(int g=0;g<k;g++){int[] cut=bounds.get(g);ArrayList<BitSet> list=lists.get(g);for(int d=0;d<n;d++)for(int j=cut[d];j<cut[d+1];j++)daily[d].or(list.get(j));}
  for(int d=0;d<n;d++)p.rows.put(dates.get(d),new ReadingEngine.Row(dates.get(d),daily[d],false));
 }
 static BitSet suggestion(ReadingEngine.Schedule p,LocalDate today){if(today.equals(p.lastLogged))return (BitSet)p.daySuggestion.clone();ReadingEngine.Row r=p.rows.get(from(p,today));return r==null?new BitSet():(BitSet)r.verses.clone();}
 static BitSet groupRead(ReadingEngine.Schedule p,int group){BitSet b=p.read();b.and(ReadingEngine.selection(p.groups.get(group)));return b;}
 static BitSet through(ReadingEngine.Schedule p,int group,int target){BitSet b=ReadingEngine.selection(p.groups.get(group));if(target<0||!b.get(target))throw new IllegalArgumentException("Referência fora do grupo.");if(target+1<b.length())b.clear(target+1,b.length());b.andNot(p.read());return b;}
 static ReadingEngine.Schedule record(ReadingEngine.Schedule old,BitSet extra,LocalDate today,LocalDate end){
  if(today.isBefore(old.start))throw new IllegalArgumentException("O plano ainda não começou.");if(extra.isEmpty())throw new IllegalArgumentException("Selecione uma leitura ainda não registrada.");BitSet available=ReadingEngine.selection(old.books);available.andNot(old.read());BitSet invalid=(BitSet)extra.clone();invalid.andNot(available);if(!invalid.isEmpty())throw new IllegalArgumentException("Leitura já registrada ou fora do plano.");
  if(end.isBefore(old.end)||end.isBefore(old.start))throw new IllegalArgumentException("Prazo inválido.");if(today.isAfter(end)&&extra.cardinality()<available.cardinality())throw new IllegalArgumentException("Escolha uma nova data final.");
  ReadingEngine.Schedule p=copy(old);p.end=end;if(!end.equals(old.end)){p.annual=false;p.renew=false;}p.undoPrevious=p.lastLogged;p.lastAdded=(BitSet)extra.clone();if(!today.equals(p.lastLogged))p.daySuggestion=suggestion(old,today);p.lastLogged=today;p.advanced.or(extra);p.history.computeIfAbsent(today,d->new BitSet()).or(extra);return plan(p,today);
 }
 static ReadingEngine.Schedule undo(ReadingEngine.Schedule old,LocalDate today){
  if(old.lastAdded.isEmpty()||old.lastLogged==null)throw new IllegalArgumentException("Nenhum registro recente para corrigir.");ReadingEngine.Schedule p=copy(old);p.advanced.andNot(p.lastAdded);BitSet h=p.history.get(p.lastLogged);if(h!=null){h.andNot(p.lastAdded);if(h.isEmpty())p.history.remove(p.lastLogged);}p.lastLogged=p.undoPrevious;p.undoPrevious=null;p.lastAdded.clear();p.daySuggestion.clear();return plan(p,today);
 }
}
