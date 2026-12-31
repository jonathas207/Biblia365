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
static final String KEY="plans_v4",OLD="plans_v3";
static SharedPreferences prefs(Context c){return c.getSharedPreferences("local_progress",Context.MODE_PRIVATE);}
static final class State {
final ArrayList<ReadingEngine.Schedule> plans=new ArrayList<>();String active;boolean auto;int style=1,abbr=0,font=0,refLayout=2;
ReadingEngine.Schedule find(String id){for(ReadingEngine.Schedule p:plans)if(p.id.equals(id))return p;return null;}
ArrayList<ReadingEngine.Schedule> activePlans(){ArrayList<ReadingEngine.Schedule> a=new ArrayList<>();for(ReadingEngine.Schedule p:plans)if(p.active)a.add(p);return a;}
ArrayList<ReadingEngine.Schedule> visiblePlans(){ArrayList<ReadingEngine.Schedule> a=activePlans();a.removeIf(p->!p.visible);return a;}
ReadingEngine.Schedule current(){for(ReadingEngine.Schedule p:plans)if(p.id.equals(active))return p;return plans.isEmpty()?null:plans.get(0);}
}
static int year(){return Math.max(2027,LocalDate.now().getYear());}
static ReadingEngine.Schedule annual(int y){return ReadingEngine.generate(ReadingEngine.books(0,66),LocalDate.of(y,1,1),LocalDate.of(y,12,31),true);}
static JSONObject pack(ReadingEngine.Schedule p)throws JSONException{JSONObject j=new JSONObject();j.put("id",p.id);j.put("books",ReadingEngine.encode(p.books));j.put("start",p.start.toString());j.put("end",p.end.toString());j.put("annual",p.annual);j.put("revision",p.revision);j.put("title",p.title);j.put("enabled",p.active);j.put("visible",p.visible);j.put("renew",p.renew);JSONArray groups=new JSONArray();for(BitSet g:p.groups)groups.put(ReadingEngine.encode(g));j.put("groups",groups);JSONArray a=new JSONArray();for(ReadingEngine.Row r:p.rows.values()){JSONArray row=new JSONArray();row.put(r.date.toString());row.put(ReadingEngine.encode(r.verses));row.put(r.done);a.put(row);}j.put("rows",a);return j;}
static ReadingEngine.Schedule unpack(JSONObject j)throws JSONException{ReadingEngine.Schedule p=new ReadingEngine.Schedule(j.getString("id"),ReadingEngine.decode(j.getString("books")),LocalDate.parse(j.getString("start")),LocalDate.parse(j.getString("end")),j.getBoolean("annual"));p.revision=j.optInt("revision");p.title=j.optString("title","");p.active=j.optBoolean("enabled",true);p.visible=j.optBoolean("visible",true);p.renew=j.optBoolean("renew",false);JSONArray groups=j.optJSONArray("groups");if(groups!=null){p.groups.clear();for(int i=0;i<groups.length();i++)p.groups.add(ReadingEngine.decode(groups.getString(i)));}JSONArray a=j.getJSONArray("rows");for(int i=0;i<a.length();i++){JSONArray r=a.getJSONArray(i);LocalDate d=LocalDate.parse(r.getString(0));if(p.rows.containsKey(d))throw new JSONException("Data duplicada");p.rows.put(d,new ReadingEngine.Row(d,ReadingEngine.decode(r.getString(1)),r.getBoolean(2)));}validate(p);return p;}
static void validate(ReadingEngine.Schedule p){ReadingEngine.validateGroups(p.books,p.groups);ReadingEngine.countDays(p.start,p.end);if(p.id==null||!p.id.matches("[a-zA-Z0-9-]{1,100}")||p.title.length()>100||p.revision<0)throw new IllegalArgumentException("Identificação inválida");BitSet seen=new BitSet();for(ReadingEngine.Row r:p.rows.values()){if(r.date.isBefore(p.start)||r.date.isAfter(p.end)||seen.intersects(r.verses))throw new IllegalArgumentException("Cronograma inválido");seen.or(r.verses);}if(!seen.equals(ReadingEngine.selection(p.books)))throw new IllegalArgumentException("Cobertura inválida");}
static synchronized void save(Context c,State s){try{if(!prefs(c).edit().putString(KEY,exportState(s)).commit())throw new IllegalStateException("Falha ao salvar plano");}catch(JSONException e){throw new IllegalStateException(e);}}
static String exportState(State s)throws JSONException{JSONObject j=new JSONObject();j.put("format",4);j.put("active",s.active==null?"":s.active);j.put("auto",false);j.put("style",s.style);j.put("abbr",s.abbr);j.put("font",s.font);j.put("refLayout",s.refLayout);JSONArray a=new JSONArray();for(ReadingEngine.Schedule p:s.plans)a.put(pack(p));j.put("plans",a);return j.toString();}
static State parse(String json,boolean legacy)throws JSONException{JSONObject j=new JSONObject(json);if(!legacy&&j.optInt("format")!=4)throw new JSONException("Formato de backup incompatível");State s=new State();s.active=j.optString("active","");s.style=Math.max(0,Math.min(2,j.optInt("style",1)));s.abbr=Math.max(0,Math.min(2,j.optInt("abbr",0)));s.font=Math.max(0,Math.min(3,j.optInt("font",0)));s.refLayout=Math.max(0,Math.min(2,j.optInt("refLayout",2)));s.auto=j.optBoolean("auto");JSONArray a=j.getJSONArray("plans");HashSet<String> ids=new HashSet<>();for(int i=0;i<a.length();i++){ReadingEngine.Schedule p=unpack(a.getJSONObject(i));if(!ids.add(p.id))throw new JSONException("Plano duplicado");if(legacy){p.active=p.id.equals(s.active);p.renew=p.active&&s.auto&&p.annual;}s.plans.add(p);}return s;}
static synchronized void restore(Context c,String json)throws JSONException{State s=parse(json,false);save(c,s);}
static synchronized State load(Context c){SharedPreferences p=prefs(c);State s=new State();String json=p.getString(KEY,null);boolean legacy=json==null;if(legacy)json=p.getString(OLD,null);
if(json==null){int selected=p.getInt("selected_year",0);s.auto=selected<2027||selected>9999;int y=s.auto?year():selected;TreeSet<Integer> years=new TreeSet<>();years.add(y);for(String k:p.getAll().keySet()){if(k.matches("y[0-9]{4}_day_[0-9]+")){int yr=Integer.parseInt(k.substring(1,5));if(yr>=2027&&yr<=9999)years.add(yr);}else if(k.matches("day_[0-9]+"))years.add(2027);}
for(int yr:years){ReadingEngine.Schedule a=annual(yr);int i=0;for(ReadingEngine.Row r:a.rows.values()){r.done=p.getBoolean("y"+yr+"_day_"+i,false)||(yr==2027&&p.getBoolean("day_"+i,false));i++;}a.active=yr==y;a.renew=a.active&&s.auto;s.plans.add(a);if(yr==y)s.active=a.id;}save(c,s);}
else try{s=parse(json,legacy);if(legacy)save(c,s);}catch(JSONException e){throw new IllegalStateException("Não foi possível ler o histórico local",e);}
boolean changed=false;for(ReadingEngine.Schedule old:new ArrayList<>(s.plans)){if(old.active&&old.renew&&old.annual&&old.start.getYear()!=year()){old.active=false;old.renew=false;old.revision++;ReadingEngine.Schedule next=annual(year());next.title=old.title;next.visible=old.visible;next.renew=true;s.plans.add(next);if(old.id.equals(s.active))s.active=next.id;changed=true;}}
if(changed)save(c,s);return s;}
static String percent(ReadingEngine.Schedule p){return String.format(PT,"%.2f%%",100.0*p.completed()/p.total());}
static synchronized boolean mark(Context c,String id,int revision,LocalDate d,boolean done){State s=load(c);ReadingEngine.Schedule p=s.find(id);if(p==null||!p.active||p.revision!=revision)return false;ReadingEngine.Row r=p.rows.get(d);if(r==null||r.n()==0)return false;r.done=done;save(c,s);return true;}
static synchronized boolean replace(Context c,String id,int revision,ReadingEngine.Schedule updated){State s=load(c);ReadingEngine.Schedule p=s.find(id);if(p==null||!p.active||p.revision!=revision||!p.read().equals(updated.read()))return false;s.plans.set(s.plans.indexOf(p),updated);save(c,s);return true;}
static synchronized void activate(Context c,ReadingEngine.Schedule p,boolean auto){State s=load(c);p.active=true;p.renew=auto;s.plans.add(p);s.active=p.id;save(c,s);}
static synchronized void select(Context c,String id){State s=load(c);for(ReadingEngine.Schedule p:s.plans)if(p.id.equals(id)){p.active=true;s.active=id;save(c,s);return;}}
static synchronized void reset(Context c,String id,int revision){State s=load(c);ReadingEngine.Schedule p=s.find(id);if(p==null||!p.active||p.revision!=revision)return;ReadingEngine.Schedule next=ReadingEngine.generate(p.books,p.start,p.end,p.annual,p.groups);ReadingEngine.copyMeta(p,next);next.id=p.id;next.revision=p.revision+1;s.plans.set(s.plans.indexOf(p),next);save(c,s);}
static synchronized void settings(Context c,String id,String title,boolean active,boolean visible){State s=load(c);ReadingEngine.Schedule p=s.find(id);if(p==null)return;p.title=title;p.active=active;p.visible=visible;p.revision++;save(c,s);}
static synchronized void delete(Context c,String id){State s=load(c);ReadingEngine.Schedule p=s.find(id);if(p!=null){s.plans.remove(p);if(id.equals(s.active))s.active=s.plans.isEmpty()?"":s.plans.get(0).id;save(c,s);}}
static synchronized void style(Context c,int style){State s=load(c);s.style=style;save(c,s);}
static synchronized void appearance(Context c,int abbr,int font,int layout){State s=load(c);s.abbr=abbr;s.font=font;s.refLayout=layout;save(c,s);}
static synchronized void move(Context c,String id,int delta){State s=load(c);ReadingEngine.Schedule p=s.find(id);int i=s.plans.indexOf(p),j=i+delta;if(i>=0&&j>=0&&j<s.plans.size()){Collections.swap(s.plans,i,j);save(c,s);}}
}
