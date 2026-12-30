package br.com.biblia365.agenda;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
final class PlanStore {
static final Locale PT=new Locale("pt","BR");
static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/yyyy",PT);
static final String KEY="plans_v3";
static SharedPreferences prefs(Context c){return c.getSharedPreferences("local_progress",Context.MODE_PRIVATE);}
static final class State {
final ArrayList<ReadingEngine.Schedule> plans=new ArrayList<>();String active;boolean auto;
ReadingEngine.Schedule current(){for(ReadingEngine.Schedule p:plans)if(p.id.equals(active))return p;throw new IllegalStateException("Plano ativo inexistente");}
}
static int year(){return Math.max(2027,LocalDate.now().getYear());}
static ReadingEngine.Schedule annual(int y){return ReadingEngine.generate(ReadingEngine.books(0,66),LocalDate.of(y,1,1),LocalDate.of(y,12,31),true);}
static JSONObject pack(ReadingEngine.Schedule p)throws JSONException{JSONObject j=new JSONObject();j.put("id",p.id);j.put("books",ReadingEngine.encode(p.books));j.put("start",p.start.toString());j.put("end",p.end.toString());j.put("annual",p.annual);j.put("revision",p.revision);JSONArray a=new JSONArray();for(ReadingEngine.Row r:p.rows.values()){JSONArray row=new JSONArray();row.put(r.date.toString());row.put(ReadingEngine.encode(r.verses));row.put(r.done);a.put(row);}j.put("rows",a);return j;}
static ReadingEngine.Schedule unpack(JSONObject j)throws JSONException{ReadingEngine.Schedule p=new ReadingEngine.Schedule(j.getString("id"),ReadingEngine.decode(j.getString("books")),LocalDate.parse(j.getString("start")),LocalDate.parse(j.getString("end")),j.getBoolean("annual"));p.revision=j.optInt("revision");JSONArray a=j.getJSONArray("rows");for(int i=0;i<a.length();i++){JSONArray r=a.getJSONArray(i);LocalDate d=LocalDate.parse(r.getString(0));p.rows.put(d,new ReadingEngine.Row(d,ReadingEngine.decode(r.getString(1)),r.getBoolean(2)));}return p;}
static synchronized void save(Context c,State s){try{JSONObject j=new JSONObject();j.put("active",s.active);j.put("auto",s.auto);JSONArray a=new JSONArray();for(ReadingEngine.Schedule p:s.plans)a.put(pack(p));j.put("plans",a);if(!prefs(c).edit().putString(KEY,j.toString()).commit())throw new IllegalStateException("Falha ao salvar plano");}catch(JSONException e){throw new IllegalStateException(e);}}
static synchronized State load(Context c){SharedPreferences p=prefs(c);State s=new State();String json=p.getString(KEY,null);
if(json==null){int selected=p.getInt("selected_year",0);s.auto=selected<2027||selected>9999;int y=s.auto?year():selected;TreeSet<Integer> years=new TreeSet<>();years.add(y);for(String k:p.getAll().keySet()){if(k.matches("y[0-9]{4}_day_[0-9]+")){int yr=Integer.parseInt(k.substring(1,5));if(yr>=2027&&yr<=9999)years.add(yr);}else if(k.matches("day_[0-9]+"))years.add(2027);}
for(int yr:years){ReadingEngine.Schedule a=annual(yr);int i=0;for(ReadingEngine.Row r:a.rows.values()){r.done=p.getBoolean("y"+yr+"_day_"+i,false)||(yr==2027&&p.getBoolean("day_"+i,false));i++;}s.plans.add(a);if(yr==y)s.active=a.id;}save(c,s);}
else try{JSONObject j=new JSONObject(json);s.active=j.getString("active");s.auto=j.optBoolean("auto");JSONArray a=j.getJSONArray("plans");for(int i=0;i<a.length();i++)s.plans.add(unpack(a.getJSONObject(i)));}catch(JSONException e){throw new IllegalStateException("Não foi possível ler o histórico local",e);}
if(s.auto&&s.current().start.getYear()!=year()){ReadingEngine.Schedule next=null;for(ReadingEngine.Schedule a:s.plans)if(a.annual&&a.start.getYear()==year())next=a;if(next==null){next=annual(year());s.plans.add(next);}s.active=next.id;save(c,s);}return s;}
static String percent(ReadingEngine.Schedule p){return String.format(PT,"%.2f%%",100.0*p.completed()/p.total());}
static synchronized boolean mark(Context c,String id,int revision,LocalDate d,boolean done){State s=load(c);ReadingEngine.Schedule p=s.current();if(!p.id.equals(id)||p.revision!=revision)return false;ReadingEngine.Row r=p.rows.get(d);if(r==null||r.n()==0)return false;r.done=done;save(c,s);return true;}
static synchronized boolean replace(Context c,String id,int revision,ReadingEngine.Schedule updated){State s=load(c);ReadingEngine.Schedule p=s.current();if(!p.id.equals(id)||p.revision!=revision||!p.read().equals(updated.read()))return false;s.plans.set(s.plans.indexOf(p),updated);if(!updated.annual)s.auto=false;save(c,s);return true;}
static synchronized void activate(Context c,ReadingEngine.Schedule p,boolean auto){State s=load(c);s.plans.add(p);s.active=p.id;s.auto=auto;save(c,s);}
static synchronized void select(Context c,String id){State s=load(c);for(ReadingEngine.Schedule p:s.plans)if(p.id.equals(id)){s.active=id;s.auto=false;save(c,s);return;}}
static synchronized void reset(Context c,String id,int revision){State s=load(c);ReadingEngine.Schedule p=s.current();if(!p.id.equals(id)||p.revision!=revision)return;ReadingEngine.Schedule next=ReadingEngine.generate(p.books,p.start,p.end,p.annual);next.id=p.id;next.revision=p.revision+1;s.plans.set(s.plans.indexOf(p),next);save(c,s);}
}
