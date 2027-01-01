package br.com.biblia365.agenda;
import java.time.LocalDate;
import java.util.*;

/** Registers additional verses independently of the agenda's completed days. */
final class ReadingAdvance {
 static BitSet pending(ReadingEngine.Schedule p){BitSet b=ReadingEngine.selection(p.books);b.andNot(p.read());return b;}
 static BitSet forGroup(ReadingEngine.Schedule p,int group){BitSet b=pending(p);if(group>=0){if(group>=p.groups.size())throw new IllegalArgumentException("Grupo inválido.");b.and(ReadingEngine.selection(p.groups.get(group)));}return b;}
 static String groupName(ReadingEngine.Schedule p,int g){BitSet books=p.groups.get(g);if(books.equals(ReadingEngine.books(0,39)))return "Antigo Testamento";if(books.equals(ReadingEngine.books(39,66)))return "Novo Testamento";ArrayList<String> names=new ArrayList<>();for(int i=books.nextSetBit(0);i>=0;i=books.nextSetBit(i+1))names.add(ReadingEngine.NAMES[i]);return names.size()<=3?String.join(", ",names):"Grupo "+(g+1)+" · "+names.get(0)+" e outros ("+names.size()+" livros)";}
 static BitSet first(BitSet pool,int n){BitSet b=new BitSet();for(int v=pool.nextSetBit(0);v>=0&&n>0;v=pool.nextSetBit(v+1),n--)b.set(v);if(n!=0)throw new IllegalArgumentException("Quantidade superior aos versículos pendentes.");return b;}
 static BitSet byCount(ReadingEngine.Schedule p,int group,int n){
  BitSet pool=forGroup(p,group);int total=pool.cardinality();
  if(n<=0||n>total)throw new IllegalArgumentException("Informe de 1 a "+total+" versículos ainda não registrados.");
  if(group>=0||p.groups.size()==1)return first(pool,n);
  // Largest-remainder proportional allocation across the remaining groups.
  int k=p.groups.size(),used=0;int[] count=new int[k];long[] remainder=new long[k];BitSet[] pools=new BitSet[k];Integer[] order=new Integer[k];
  for(int i=0;i<k;i++){pools[i]=forGroup(p,i);long product=(long)n*pools[i].cardinality();count[i]=(int)(product/total);remainder[i]=product%total;used+=count[i];order[i]=i;}
  Arrays.sort(order,(a,b)->{int c=Long.compare(remainder[b],remainder[a]);return c==0?Integer.compare(a,b):c;});
  for(int i=0;i<n-used;i++)count[order[i]]++;
  BitSet result=new BitSet();for(int i=0;i<k;i++)result.or(first(pools[i],count[i]));return result;
 }
 static int verseId(int book,int chapter,int verse){
  if(book<0||book>=66||chapter<1||verse<1)throw new IllegalArgumentException("Referência inválida.");
  for(int i=ReadingEngine.START[book];i<ReadingEngine.START[book+1];i++)if(ReadingEngine.CH[i]==chapter&&ReadingEngine.VER[i]==verse)return i;
  throw new IllegalArgumentException("Capítulo ou versículo inexistente.");
 }
 static int chapters(int book){return ReadingEngine.CH[ReadingEngine.START[book+1]-1];}
 static int verses(int book,int chapter){int n=0;for(int i=ReadingEngine.START[book];i<ReadingEngine.START[book+1];i++)if(ReadingEngine.CH[i]==chapter)n++;return n;}
 static BitSet through(ReadingEngine.Schedule p,int book,int chapter,int verse){
  int target=verseId(book,chapter,verse),g=-1;for(int i=0;i<p.groups.size();i++)if(p.groups.get(i).get(book)){g=i;break;}
  if(g<0)throw new IllegalArgumentException("O livro não faz parte deste plano.");
  BitSet b=forGroup(p,g);if(target+1<b.length())b.clear(target+1,b.length());if(b.isEmpty())throw new IllegalArgumentException("Não há versículos pendentes até esta referência.");return b;
 }
 static ReadingEngine.Schedule apply(ReadingEngine.Schedule old,BitSet extra,LocalDate today,LocalDate end){
  if(extra.isEmpty())throw new IllegalArgumentException("Nenhuma leitura adicional selecionada.");
  BitSet invalid=(BitSet)extra.clone();invalid.andNot(pending(old));if(!invalid.isEmpty())throw new IllegalArgumentException("Há versículos já registrados ou fora do plano.");
  ReadingEngine.Schedule intermediate=new ReadingEngine.Schedule(old.id,old.books,old.start,old.end,old.annual);ReadingEngine.copyMeta(old,intermediate);intermediate.revision=old.revision;intermediate.advanced=(BitSet)old.advanced.clone();intermediate.advanced.or(extra);
  // Preserve completed agenda rows; pending rows will be regenerated below.
  for(ReadingEngine.Row r:old.rows.values())if(r.done)intermediate.rows.put(r.date,new ReadingEngine.Row(r.date,r.verses,true));
  LocalDate from=intermediate.completed()==intermediate.total()&&today.isAfter(end)?end:today;
  return ReadingEngine.redistribute(intermediate,from,end);
 }
}
