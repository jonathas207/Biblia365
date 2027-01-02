package br.com.biblia365.agenda;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
final class ReadingEngine {
static final int TOTAL=31102;
static final String[] RAW={"Gênesis|31 25 24 26 32 22 24 22 29 32 32 20 18 24 21 16 27 33 38 18 34 24 20 67 34 35 46 22 35 43 55 32 20 31 29 43 36 30 23 23 57 38 34 34 28 34 31 22 33 26",
"Êxodo|22 25 22 31 23 30 25 32 35 29 10 51 22 31 27 36 16 27 25 26 36 31 33 18 40 37 21 43 46 38 18 35 23 35 35 38 29 31 43 38",
"Levítico|17 16 17 35 19 30 38 36 24 20 47 8 59 57 33 34 16 30 37 27 24 33 44 23 55 46 34",
"Números|54 34 51 49 31 27 89 26 23 36 35 16 33 45 41 50 13 32 22 29 35 41 30 25 18 65 23 31 40 16 54 42 56 29 34 13",
"Deuteronômio|46 37 29 49 33 25 26 20 29 22 32 32 18 29 23 22 20 22 21 20 23 30 25 22 19 19 26 68 29 20 30 52 29 12",
"Josué|18 24 17 24 15 27 26 35 27 43 23 24 33 15 63 10 18 28 51 9 45 34 16 33",
"Juízes|36 23 31 24 31 40 25 35 57 18 40 15 25 20 20 31 13 31 30 48 25",
"Rute|22 23 18 22",
"1 Samuel|28 36 21 22 12 21 17 22 27 27 15 25 23 52 35 23 58 30 24 42 15 23 29 22 44 25 12 25 11 31 13",
"2 Samuel|27 32 39 12 25 23 29 18 13 19 27 31 39 33 37 23 29 33 43 26 22 51 39 25",
"1 Reis|53 46 28 34 18 38 51 66 28 29 43 33 34 31 34 34 24 46 21 43 29 53",
"2 Reis|18 25 27 44 27 33 20 29 37 36 21 21 25 29 38 20 41 37 37 21 26 20 37 20 30",
"1 Crônicas|54 55 24 43 26 81 40 40 44 14 47 40 14 17 29 43 27 17 19 8 30 19 32 31 31 32 34 21 30",
"2 Crônicas|17 18 17 22 14 42 22 18 31 19 23 16 22 15 19 14 19 34 11 37 20 12 21 27 28 23 9 27 36 27 21 33 25 33 27 23",
"Esdras|11 70 13 24 17 22 28 36 15 44",
"Neemias|11 20 32 23 19 19 73 18 38 39 36 47 31",
"Ester|22 23 15 17 14 14 10 17 32 3",
"Jó|22 13 26 21 27 30 21 22 35 22 20 25 28 22 35 22 16 21 29 29 34 30 17 25 6 14 23 28 25 31 40 22 33 37 16 33 24 41 30 24 34 17",
"Salmos|6 12 8 8 12 10 17 9 20 18 7 8 6 7 5 11 15 50 14 9 13 31 6 10 22 12 14 9 11 12 24 11 22 22 28 12 40 22 13 17 13 11 5 26 17 11 9 14 20 23 19 9 6 7 23 13 11 11 17 12 8 12 11 10 13 20 7 35 36 5 24 20 28 23 10 12 20 72 13 19 16 8 18 12 13 17 7 18 52 17 16 15 5 23 11 13 12 9 9 5 8 28 22 35 45 48 43 13 31 7 10 10 9 8 18 19 2 29 176 7 8 9 4 8 5 6 5 6 8 8 3 18 3 3 21 26 9 8 24 13 10 7 12 15 21 10 20 14 9 6",
"Provérbios|33 22 35 27 23 35 27 36 18 32 31 28 25 35 33 33 28 24 29 30 31 29 35 34 28 28 27 28 27 33 31",
"Eclesiastes|18 26 22 16 20 12 29 17 18 20 10 14",
"Cânticos|17 17 11 16 16 13 13 14",
"Isaías|31 22 26 6 30 13 25 22 21 34 16 6 22 32 9 14 14 7 25 6 17 25 18 23 12 21 13 29 24 33 9 20 24 17 10 22 38 22 8 31 29 25 28 28 25 13 15 22 26 11 23 15 12 17 13 12 21 14 21 22 11 12 19 12 25 24",
"Jeremias|19 37 25 31 31 30 34 22 26 25 23 17 27 22 21 21 27 23 15 18 14 30 40 10 38 24 22 17 32 24 40 44 26 22 19 32 21 28 18 16 18 22 13 30 5 28 7 47 39 46 64 34",
"Lamentações|22 22 66 22 22",
"Ezequiel|28 10 27 17 17 14 27 18 11 22 25 28 23 23 8 63 24 32 14 49 32 31 49 27 17 21 36 26 21 26 18 32 33 31 15 38 28 23 29 49 26 20 27 31 25 24 23 35",
"Daniel|21 49 30 37 31 28 28 27 27 21 45 13",
"Oseias|11 23 5 19 15 11 16 14 17 15 12 14 16 9",
"Joel|20 32 21",
"Amós|15 16 15 13 27 14 17 14 15",
"Obadias|21",
"Jonas|17 10 10 11",
"Miqueias|16 13 12 13 15 16 20",
"Naum|15 13 19",
"Habacuque|17 20 19",
"Sofonias|18 15 20",
"Ageu|15 23",
"Zacarias|21 13 10 14 11 15 14 23 17 12 17 14 9 21",
"Malaquias|14 17 18 6",
"Mateus|25 23 17 25 48 34 29 34 38 42 30 50 58 36 39 28 27 35 30 34 46 46 39 51 46 75 66 20",
"Marcos|45 28 35 41 43 56 37 38 50 52 33 44 37 72 47 20",
"Lucas|80 52 38 44 39 49 50 56 62 42 54 59 35 35 32 31 37 43 48 47 38 71 56 53",
"João|51 25 36 54 47 71 53 59 41 42 57 50 38 31 27 33 26 40 42 31 25",
"Atos|26 47 26 37 42 15 60 40 43 48 30 25 52 28 41 40 34 28 41 38 40 30 35 27 27 32 44 31",
"Romanos|32 29 31 25 21 23 25 39 33 21 36 21 14 23 33 27",
"1 Coríntios|31 16 23 21 13 20 40 13 27 33 34 31 13 40 58 24",
"2 Coríntios|24 17 18 18 21 18 16 24 15 18 33 21 14",
"Gálatas|24 21 29 31 26 18",
"Efésios|23 22 21 32 33 24",
"Filipenses|30 30 21 23",
"Colossenses|29 23 25 18",
"1 Tessalonicenses|10 20 13 18 28",
"2 Tessalonicenses|12 17 18",
"1 Timóteo|20 15 16 16 25 21",
"2 Timóteo|18 26 17 22",
"Tito|16 15 15",
"Filemom|25",
"Hebreus|14 18 19 16 14 20 28 13 28 39 40 29 25",
"Tiago|27 26 18 17 20",
"1 Pedro|25 25 22 19 14",
"2 Pedro|21 22 18",
"1 João|10 29 24 21 21",
"2 João|13",
"3 João|14",
"Judas|25",
"Apocalipse|20 29 22 11 14 17 17 13 21 11 19 17 18 20 8 21 18 24 21 15 27 21"};
static final String[] NAMES=new String[66];
static final int[] START=new int[67], BOOK=new int[TOTAL], CH=new int[TOTAL], VER=new int[TOTAL];
static {int at=0;for(int b=0;b<RAW.length;b++){String[] p=RAW[b].split("\\|");NAMES[b]=p[0];START[b]=at;String[] chapters=p[1].split(" ");for(int c=0;c<chapters.length;c++)for(int v=1;v<=Integer.parseInt(chapters[c]);v++){BOOK[at]=b;CH[at]=c+1;VER[at]=v;at++;}}START[66]=at;if(at!=TOTAL)throw new IllegalStateException("Cânon inválido");}
static BitSet books(int first,int last){BitSet b=new BitSet(66);b.set(first,last);return b;}
static BitSet selection(BitSet b){BitSet out=new BitSet(TOTAL);for(int i=b.nextSetBit(0);i>=0&&i<66;i=b.nextSetBit(i+1))out.set(START[i],START[i+1]);return out;}
static int countDays(LocalDate a,LocalDate z){long n=ChronoUnit.DAYS.between(a,z)+1;if(n<1||n>TOTAL)throw new IllegalArgumentException("Período inválido");return (int)n;}
static String point(int v){return NAMES[BOOK[v]]+" "+CH[v]+":"+VER[v];}
static String range(int a,int z){if(a==z)return point(a);return point(a)+"–"+(BOOK[a]==BOOK[z]?"":NAMES[BOOK[z]]+" ")+CH[z]+":"+VER[z];}
static String reference(BitSet bits,int limit){ArrayList<String> parts=new ArrayList<>();for(int a=bits.nextSetBit(0);a>=0;){int z=bits.nextClearBit(a)-1;parts.add(range(a,z));a=bits.nextSetBit(z+1);}if(parts.isEmpty())return "Sem leitura programada";if(limit>0&&parts.size()>limit)return String.join("; ",parts.subList(0,limit))+"; +"+(parts.size()-limit)+" trecho(s)";return String.join("; ",parts);}
static String encode(BitSet bits){StringBuilder s=new StringBuilder();for(int a=bits.nextSetBit(0);a>=0;){int z=bits.nextClearBit(a)-1;if(s.length()>0)s.append(',');s.append(a);if(z!=a)s.append(':').append(z);a=bits.nextSetBit(z+1);}return s.toString();}
static BitSet decode(String s){BitSet b=new BitSet();if(!s.isEmpty())for(String p:s.split(",")){String[] a=p.split(":");int lo=Integer.parseInt(a[0]),hi=a.length==1?lo:Integer.parseInt(a[1]);b.set(lo,hi+1);}return b;}
static final class Row {final LocalDate date;final BitSet verses;boolean done;Row(LocalDate date,BitSet verses,boolean done){this.date=date;this.verses=(BitSet)verses.clone();this.done=done;}int n(){return verses.cardinality();}String ref(){return reference(verses,0);}}
static final class Schedule {
String id;String title="";boolean active=true,visible=true,renew=false;ArrayList<BitSet> groups=new ArrayList<>();final BitSet books;final LocalDate start;LocalDate end;boolean annual;int revision;boolean adaptive=false;int unit=2;LocalDate plannedFrom,lastLogged,undoPrevious;BitSet lastAdded=new BitSet(),daySuggestion=new BitSet();TreeMap<LocalDate,BitSet> history=new TreeMap<>();BitSet advanced=new BitSet();TreeMap<LocalDate,Row> rows=new TreeMap<>();
Schedule(String id,BitSet books,LocalDate a,LocalDate z,boolean annual){this.id=id;this.books=(BitSet)books.clone();start=a;end=z;this.annual=annual;this.renew=annual;groups.add((BitSet)books.clone());}
int total(){return selection(books).cardinality();}
BitSet read(){BitSet b=(BitSet)advanced.clone();for(Row r:rows.values())if(r.done)b.or(r.verses);return b;}
int completed(){return read().cardinality();}
int late(LocalDate now){int n=0;for(Row r:rows.headMap(now,false).values())if(!r.done&&r.n()>0)n++;return n;}
String name(){if(!title.trim().isEmpty())return title;int n=books.cardinality();if(n==66)return "Bíblia completa";if(books.equals(ReadingEngine.books(0,39)))return "Antigo Testamento";if(books.equals(ReadingEngine.books(39,66)))return "Novo Testamento";if(n==1)return NAMES[books.nextSetBit(0)];return n+" livros selecionados";}
Row focus(LocalDate now){if(adaptive){for(Row r:rows.tailMap(now,true).values())if(r.n()>0)return r;if(now.isAfter(end))for(Row r:rows.values())if(r.n()>0)return r;return null;}Row today=rows.get(now);if(today!=null&&today.n()>0)return today;if(now.isBefore(start))return rows.isEmpty()?null:rows.firstEntry().getValue();if(now.isAfter(end)){for(Row r:rows.values())if(!r.done&&r.n()>0)return r;return rows.isEmpty()?null:rows.lastEntry().getValue();}return null;}
}
static Schedule generate(BitSet books,LocalDate start,LocalDate end,boolean annual){return generate(books,start,end,annual,Collections.singletonList(books));}
static Schedule generate(BitSet books,LocalDate start,LocalDate end,boolean annual,List<BitSet> groups){validateGroups(books,groups);int n=countDays(start,end);BitSet all=selection(books);if(all.isEmpty()||n>all.cardinality())throw new IllegalArgumentException("Selecione livros e um período com pelo menos um versículo por dia.");Schedule s=new Schedule(UUID.randomUUID().toString(),books,start,end,annual);ArrayList<LocalDate> dates=new ArrayList<>();for(int i=0;i<n;i++)dates.add(start.plusDays(i));s.groups=copyGroups(groups);assignGroups(s.rows,all,dates,s.groups);return s;}
static void assign(TreeMap<LocalDate,Row> rows,BitSet unread,List<LocalDate> dates){int n=dates.size(),total=unread.cardinality();if(n==0){if(total>0)throw new IllegalArgumentException("Não há dias disponíveis. Escolha nova data final.");return;}int[] ids=unread.stream().toArray();for(int i=0;i<n;i++){int a=(int)Math.round((double)i*total/n),z=(int)Math.round((double)(i+1)*total/n);BitSet b=new BitSet(TOTAL);for(int j=a;j<z;j++)b.set(ids[j]);rows.put(dates.get(i),new Row(dates.get(i),b,false));}}
static Schedule redistribute(Schedule old,LocalDate today,LocalDate end){LocalDate from=today.isBefore(old.start)?old.start:today;countDays(old.start,end);if(end.isBefore(from))throw new IllegalArgumentException("Escolha uma data final a partir de hoje.");Schedule s=new Schedule(old.id,old.books,old.start,end,old.annual&&end.equals(old.end));s.revision=old.revision+1;copyMeta(old,s);s.renew=old.renew&&end.equals(old.end);s.advanced=(BitSet)old.advanced.clone();BitSet unread=selection(s.books);unread.andNot(s.advanced);for(Row r:old.rows.values())if(r.done){if(r.date.isAfter(end))throw new IllegalArgumentException("A data final não pode excluir leituras concluídas.");s.rows.put(r.date,new Row(r.date,r.verses,true));unread.andNot(r.verses);}
ArrayList<LocalDate> available=new ArrayList<>();for(LocalDate d=from;!d.isAfter(end);d=d.plusDays(1))if(!s.rows.containsKey(d))available.add(d);assignGroups(s.rows,unread,available,s.groups);return s;}
static ArrayList<BitSet> copyGroups(List<BitSet> groups){ArrayList<BitSet> out=new ArrayList<>();for(BitSet g:groups)out.add((BitSet)g.clone());return out;}
static void copyMeta(Schedule a,Schedule b){b.title=a.title;b.active=a.active;b.visible=a.visible;b.renew=a.renew;b.groups=copyGroups(a.groups);}
static void validateGroups(BitSet books,List<BitSet> groups){if(books.isEmpty()||books.length()>66||groups.isEmpty()||groups.size()>66)throw new IllegalArgumentException("Seleção inválida.");BitSet seen=new BitSet();for(BitSet g:groups){if(g.isEmpty()||g.length()>66||seen.intersects(g))throw new IllegalArgumentException("Grupos vazios ou repetidos.");seen.or(g);}if(!seen.equals(books))throw new IllegalArgumentException("Distribua todos os livros selecionados entre os grupos.");}
static ArrayList<BitSet> groups(BitSet books,int mode,int[] labels){ArrayList<BitSet> out=new ArrayList<>();if(mode==0){out.add((BitSet)books.clone());}else if(mode==1){for(int k=0;k<2;k++){BitSet g=(BitSet)books.clone();g.and(ReadingEngine.books(k==0?0:39,k==0?39:66));if(!g.isEmpty())out.add(g);}}else if(mode==2){for(int i=books.nextSetBit(0);i>=0;i=books.nextSetBit(i+1)){BitSet g=new BitSet();g.set(i);out.add(g);}}else{TreeMap<Integer,BitSet> map=new TreeMap<>();for(int i=books.nextSetBit(0);i>=0;i=books.nextSetBit(i+1))map.computeIfAbsent(labels[i],k->new BitSet()).set(i);out.addAll(map.values());}validateGroups(books,out);return out;}
// Each group contributes floor(size/days) or ceil(size/days). Remainders use a shared
// cyclic sequence of day slots in bit-reversal order, so all day totals differ by <=1.
static void assignGroups(TreeMap<LocalDate,Row> rows,BitSet unread,List<LocalDate> dates,List<BitSet> groups){
int n=dates.size();if(groups.size()==1||n==0){assign(rows,unread,dates);return;}
Integer[] order=new Integer[n];for(int i=0;i<n;i++)order[i]=i;Arrays.sort(order,(a,b)->Integer.compareUnsigned(Integer.reverse(a),Integer.reverse(b)));
int[] rank=new int[n];for(int i=0;i<n;i++)rank[order[i]]=i;
BitSet[] daily=new BitSet[n];for(int i=0;i<n;i++)daily[i]=new BitSet();
int offset=0;for(BitSet group:groups){BitSet pending=selection(group);pending.and(unread);int size=pending.cardinality(),q=size/n,r=size%n;int verse=pending.nextSetBit(0);for(int d=0;d<n;d++){int num=q+(Math.floorMod(rank[d]-offset,n)<r?1:0);for(int j=0;j<num;j++){if(verse<0)throw new IllegalStateException("Distribuição inválida");daily[d].set(verse);verse=pending.nextSetBit(verse+1);}}if(verse>=0)throw new IllegalStateException("Versículos restantes");offset=(offset+r)%n;}
for(int i=0;i<n;i++)rows.put(dates.get(i),new Row(dates.get(i),daily[i],false));
}
static int[] pendingRange(Schedule s,LocalDate from){int min=Integer.MAX_VALUE,max=0;for(Row r:s.rows.tailMap(from,true).values())if(!r.done){min=Math.min(min,r.n());max=Math.max(max,r.n());}return new int[]{min==Integer.MAX_VALUE?0:min,max};}
}
